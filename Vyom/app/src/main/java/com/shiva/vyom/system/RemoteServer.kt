package com.shiva.vyom.system

import android.content.Context
import android.os.Build
import java.io.BufferedInputStream
import java.io.InputStream
import java.net.Inet4Address
import java.net.NetworkInterface
import java.net.ServerSocket
import java.net.Socket
import java.security.SecureRandom
import kotlin.concurrent.thread

/**
 * Tiny web server on the TV. The QR code on the TV points the phone's browser at it; the phone page
 * sends touchpad / keyboard events here. Every request needs the one-time code from the QR.
 */
object RemoteServer {
    const val PORT = 8765

    private const val PREFS = "vyom_remote_pairing"
    private const val TOKEN_KEY = "trusted_phone_token"

    @Volatile var token: String = randomToken()
        private set
    @Volatile var lastSeen: Long = 0L
    @Volatile private var appPrefs: android.content.SharedPreferences? = null
    @Volatile var running: Boolean = false
    @Volatile var port: Int = PORT
    private var serverSocket: ServerSocket? = null

    private fun randomToken(): String {
        val alphabet = "abcdefghjkmnpqrstuvwxyz23456789"
        val r = SecureRandom()
        return (1..8).map { alphabet[r.nextInt(alphabet.length)] }.joinToString("")
    }

    /** Load the same pairing secret after process death/reboot so a saved phone shortcut survives. */
    private fun loadOrCreateToken(ctx: Context) {
        val prefs = ctx.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val saved = prefs.getString(TOKEN_KEY, null)
        token = saved?.takeIf { it.length == 8 } ?: randomToken().also {
            prefs.edit().putString(TOKEN_KEY, it).apply()
        }
    }

    /** Revoke previously paired shortcuts and issue a fresh QR credential. */
    fun newToken() {
        val fresh = randomToken()
        token = fresh
        appPrefs?.edit()?.putString(TOKEN_KEY, fresh)?.apply()
        lastSeen = 0L
    }

    fun phoneConnected(): Boolean = System.currentTimeMillis() - lastSeen < 6000L

    fun localIp(): String? = try {
        NetworkInterface.getNetworkInterfaces().toList()
            .flatMap { it.inetAddresses.toList() }
            .firstOrNull { !it.isLoopbackAddress && it is Inet4Address && it.isSiteLocalAddress }
            ?.hostAddress
    } catch (e: Exception) {
        null
    }

    fun url(): String? = localIp()?.let { "http://$it:$port/?k=$token" }

    @Synchronized
    fun start(ctx: Context) {
        InputBridge.appContext = ctx.applicationContext
        appPrefs = ctx.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        loadOrCreateToken(ctx)
        if (running) return
        running = true
        thread(isDaemon = true, name = "vyom-remote") {
            var sock: ServerSocket? = null
            for (p in PORT..PORT + 10) {
                try {
                    sock = ServerSocket(p)
                    port = p
                    break
                } catch (e: Exception) {
                    // port busy, try the next one
                }
            }
            val server = sock
            if (server == null) {
                running = false
                return@thread
            }
            serverSocket = server
            advertise(ctx.applicationContext, port)
            while (running) {
                val client = try {
                    server.accept()
                } catch (e: Exception) {
                    break
                }
                thread(isDaemon = true) { serve(client) }
            }
            running = false
        }
    }

    @Synchronized
    fun stop() {
        running = false
        try {
            serverSocket?.close()
        } catch (e: Exception) {
            // already closed
        }
        serverSocket = null
    }

    private var advertised = false

    /** Lets the paired phone find this TV again after the router gives it a new address. */
    private fun advertise(ctx: Context, port: Int) {
        if (advertised) return
        try {
            val info = android.net.nsd.NsdServiceInfo().apply { serviceName = "Vyom TV"; serviceType = "_vyom._tcp"; setPort(port) }
            ctx.getSystemService(android.net.nsd.NsdManager::class.java).registerService(
                info, android.net.nsd.NsdManager.PROTOCOL_DNS_SD,
                object : android.net.nsd.NsdManager.RegistrationListener {
                    override fun onServiceRegistered(info: android.net.nsd.NsdServiceInfo) {}
                    override fun onRegistrationFailed(info: android.net.nsd.NsdServiceInfo, error: Int) { advertised = false }
                    override fun onServiceUnregistered(info: android.net.nsd.NsdServiceInfo) {}
                    override fun onUnregistrationFailed(info: android.net.nsd.NsdServiceInfo, error: Int) {}
                },
            )
            advertised = true
        } catch (e: Exception) {
            // discovery is a convenience; pairing by QR still works
        }
    }

    /** Shows a phone that this is its TV, without the code being sent. Deliberately slow to guess from. */
    private fun proof(nonce: String): String {
        val spec = javax.crypto.spec.PBEKeySpec(token.toCharArray(), nonce.toByteArray(), 60_000, 256)
        return javax.crypto.SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded.joinToString("") { "%02x".format(it) }
    }

    private fun readLine(input: InputStream): String? {
        val sb = StringBuilder()
        while (true) {
            val b = input.read()
            if (b < 0) return if (sb.isEmpty()) null else sb.toString()
            if (b == '\n'.code) break
            if (b != '\r'.code) sb.append(b.toChar())
        }
        return sb.toString()
    }

    private fun respond(out: java.io.OutputStream, code: Int, type: String, body: String) {
        val bytes = body.toByteArray(Charsets.UTF_8)
        val head = "HTTP/1.1 $code OK\r\n" +
            "Content-Type: $type\r\n" +
            "Content-Length: ${bytes.size}\r\n" +
            "Cache-Control: no-store\r\n" +
            "Connection: keep-alive\r\n\r\n"
        out.write(head.toByteArray(Charsets.US_ASCII))
        out.write(bytes)
        out.flush()
    }

    private fun serve(c: Socket) {
        try {
            c.soTimeout = 30_000
            c.tcpNoDelay = true
            val input = BufferedInputStream(c.getInputStream())
            val out = c.getOutputStream()
            while (true) {
                val requestLine = readLine(input) ?: break
                if (requestLine.isEmpty()) continue
                val parts = requestLine.split(" ")
                if (parts.size < 2) break
                val method = parts[0]
                val target = parts[1]
                var length = 0
                var key: String? = null
                while (true) {
                    val h = readLine(input) ?: break
                    if (h.isEmpty()) break
                    val i = h.indexOf(':')
                    if (i > 0) {
                        val name = h.substring(0, i).trim().lowercase()
                        val value = h.substring(i + 1).trim()
                        if (name == "content-length") length = value.toIntOrNull() ?: 0
                        if (name == "x-vyom-key") key = value
                    }
                }
                var body = ""
                if (length > 0) {
                    val buf = ByteArray(length)
                    var off = 0
                    while (off < length) {
                        val r = input.read(buf, off, length - off)
                        if (r < 0) break
                        off += r
                    }
                    body = String(buf, 0, off, Charsets.UTF_8)
                }
                val path = target.substringBefore('?')
                val query = target.substringAfter('?', "")
                val queryKey = query.split('&').firstOrNull { it.startsWith("k=") }?.substring(2)
                val authed = key != null && key == token
                when {
                    method == "GET" && path == "/hello" && query.startsWith("n=") && query.length in 10..66 ->
                        respond(out, 200, "text/plain; charset=utf-8", proof(query.substring(2)))
                    method == "GET" && path == "/" ->
                        if (queryKey == token) respond(out, 200, "text/html; charset=utf-8", RemotePage.HTML)
                        else respond(out, 403, "text/plain; charset=utf-8", "Invalid or expired code. Scan the QR code on the TV again.")
                    method == "GET" && path == "/s" && authed -> {
                        lastSeen = System.currentTimeMillis()
                        respond(out, 200, "application/json", InputBridge.status())
                    }
                    method == "POST" && path == "/e" && authed -> {
                        lastSeen = System.currentTimeMillis()
                        respond(out, 200, "application/json", InputBridge.handle(body))
                    }
                    else -> respond(out, 404, "text/plain; charset=utf-8", "Not found")
                }
            }
        } catch (e: Exception) {
            // client went away or timed out
        } finally {
            try {
                c.close()
            } catch (e: Exception) {
                // ignore
            }
        }
    }

    fun apiLevel(): Int = Build.VERSION.SDK_INT
}
