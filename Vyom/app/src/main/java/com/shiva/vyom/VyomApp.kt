package com.shiva.vyom

import android.app.Application
import com.shiva.vyom.data.Prefs

/**
 * Crash guard. If the app crashes twice within two minutes, the next start runs in safe mode
 * (animations and splash off) so a home screen can never get stuck in a crash loop.
 */
class VyomApp : Application() {
    override fun onCreate() {
        super.onCreate()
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
