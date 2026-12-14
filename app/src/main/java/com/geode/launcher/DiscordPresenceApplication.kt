package com.geode.launcher

import android.app.Activity
import android.app.Application
import android.os.Handler
import android.os.Looper
import android.util.Log

/**
 * Owns Discord Rich Presence for the lifetime of GeometryDashActivity.
 *
 * The Discord Social SDK is optional at compile time so the launcher can still
 * be built before its separately licensed AAR is added under app/libs.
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
                presenceActive = false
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

        // This class is supplied by discord_partner_sdk.aar. Reflection keeps
        // builds possible before the SDK package has been added.
        try {
            val initClass = Class.forName("com.discord.socialsdk.DiscordSocialSdkInit")
            initClass.getMethod("setEngineActivity", Activity::class.java).invoke(null, activity)
        } catch (error: ReflectiveOperationException) {
            Log.w(TAG, "Discord Social SDK is not installed; Rich Presence is unavailable", error)
        }

        try {
            nativeStartDiscordPresence()
            presenceActive = true
            callbackHandler.post(callbackPump)
        } catch (error: UnsatisfiedLinkError) {
            Log.w(TAG, "Discord native bridge is not available in this build", error)
        }
    }

    override fun onActivityDestroyed(activity: Activity) {
        if (activity !is GeometryDashActivity || !presenceActive) return

        presenceActive = false
        callbackHandler.removeCallbacks(callbackPump)
        try {
            nativeStopDiscordPresence()
        } catch (error: UnsatisfiedLinkError) {
            Log.w(TAG, "Could not clear Discord Rich Presence", error)
        }
    }

    override fun onActivityCreated(activity: Activity, savedInstanceState: android.os.Bundle?) = Unit
    override fun onActivityStarted(activity: Activity) = Unit
    override fun onActivityPaused(activity: Activity) = Unit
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
