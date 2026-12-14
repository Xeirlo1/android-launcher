package com.geode.launcher

import android.app.Activity
import android.app.Application
import android.os.Handler
import android.os.Looper
import android.util.Log

/**
 * Owns Discord Rich Presence for the lifetime of GeometryDashActivity.
 * The official Discord Social SDK AAR is loaded by the app build.
 */
class DiscordPresenceApplication : Application(), Application.ActivityLifecycleCallbacks {
    private val callbackHandler = Handler(Looper.getMainLooper())
    private var presenceActive = false

    private val callbackPump = object : Runnable {
        override fun run() {
            if (!presenceActive) return
            try {
                nativeRunDiscordCallbacks()
            } catch (error: UnsatisfiedLinkError) {
                Log.w(TAG, "Discord native bridge is unavailable", error)
                stopPresence()
                return
            }
            callbackHandler.postDelayed(this, CALLBACK_INTERVAL_MS)
        }
    }

    override fun onCreate() {
        super.onCreate()
        registerActivityLifecycleCallbacks(this)
    }

    override fun onActivityResumed(activity: Activity) {
        if (activity !is GeometryDashActivity || presenceActive) return

        try {
            val initClass = Class.forName("com.discord.socialsdk.DiscordSocialSdkInit")
            initClass.getMethod("setEngineActivity", Activity::class.java).invoke(null, activity)
        } catch (error: ReflectiveOperationException) {
            Log.w(TAG, "Discord Social SDK could not attach to the game activity", error)
            return
        }

        try {
            nativeStartDiscordPresence()
            presenceActive = true
            callbackHandler.removeCallbacks(callbackPump)
            callbackHandler.post(callbackPump)
            Log.i(TAG, "Geometry Dash Rich Presence started")
        } catch (error: UnsatisfiedLinkError) {
            Log.w(TAG, "Discord native bridge is not available in this build", error)
        }
    }

    override fun onActivityPaused(activity: Activity) {
        if (activity is GeometryDashActivity) stopPresence()
    }

    override fun onActivityDestroyed(activity: Activity) {
        if (activity is GeometryDashActivity) stopPresence()
    }

    private fun stopPresence() {
        if (!presenceActive) return
        presenceActive = false
        callbackHandler.removeCallbacks(callbackPump)
        try {
            nativeStopDiscordPresence()
            Log.i(TAG, "Geometry Dash Rich Presence cleared")
        } catch (error: UnsatisfiedLinkError) {
            Log.w(TAG, "Could not clear Discord Rich Presence", error)
        }
    }

    override fun onActivityCreated(activity: Activity, savedInstanceState: android.os.Bundle?) = Unit
    override fun onActivityStarted(activity: Activity) = Unit
    override fun onActivityStopped(activity: Activity) = Unit
    override fun onActivitySaveInstanceState(activity: Activity, outState: android.os.Bundle) = Unit

    private external fun nativeStartDiscordPresence()
    private external fun nativeRunDiscordCallbacks()
    private external fun nativeStopDiscordPresence()

    companion object {
        private const val TAG = "ArclightDiscordPresence"
        private const val CALLBACK_INTERVAL_MS = 16L
    }
}
