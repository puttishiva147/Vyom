package com.shiva.vyom

import android.app.Application
import com.shiva.vyom.data.Prefs
import com.shiva.vyom.system.InputBridge
import com.shiva.vyom.system.RemoteServer
import android.app.Activity
import android.os.Bundle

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
        // The phone can connect as soon as Vyom runs, with or without the accessibility permission.
        RemoteServer.start(this)
        // Vyom can press keys in its own screens without any permission.
        registerActivityLifecycleCallbacks(object : ActivityLifecycleCallbacks {
            override fun onActivityResumed(activity: Activity) { InputBridge.front = activity }
            override fun onActivityPaused(activity: Activity) { if (InputBridge.front === activity) InputBridge.front = null }
            override fun onActivityCreated(activity: Activity, state: Bundle?) {}
            override fun onActivityStarted(activity: Activity) {}
            override fun onActivityStopped(activity: Activity) {}
            override fun onActivitySaveInstanceState(activity: Activity, state: Bundle) {}
            override fun onActivityDestroyed(activity: Activity) {}
        })
    }
}
