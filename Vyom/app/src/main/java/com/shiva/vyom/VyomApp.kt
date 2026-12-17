package com.shiva.vyom

import android.app.Application
import com.shiva.vyom.data.Prefs
import com.shiva.vyom.system.RemoteServer

/**
 * Crash guard. If the app crashes twice within two minutes, the next start runs in safe mode
 * (animations and splash off) so a home screen can never get stuck in a crash loop.
 */
class VyomApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Keep the local remote endpoint available after the first pairing, even when
        // the pairing dialog is closed or the launcher is relaunched.
        RemoteServer.start(this)
        val prefs = Prefs(this)
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, error ->
            try {
                prefs.noteCrash(error)
            } catch (e: Throwable) {
                // never let the guard itself crash
            }
            previous?.uncaughtException(thread, error)
        }
    }
}
