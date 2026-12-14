package com.geode.launcher

import android.app.Activity
import android.app.Application

/** Starts and stops Discord Rich Presence with Geometry Dash's foreground lifecycle. */
class DiscordPresenceApplication : Application(), Application.ActivityLifecycleCallbacks {
    override fun onCreate() {
        super.onCreate()
        registerActivityLifecycleCallbacks(this)
    }

    override fun onActivityResumed(activity: Activity) {
        if (activity is GeometryDashActivity) DiscordRpc.start(activity)
    }

    override fun onActivityPaused(activity: Activity) {
        if (activity is GeometryDashActivity) DiscordRpc.shutdown()
    }

    override fun onActivityDestroyed(activity: Activity) {
        if (activity is GeometryDashActivity) DiscordRpc.shutdown()
    }

    override fun onActivityCreated(activity: Activity, savedInstanceState: android.os.Bundle?) = Unit
    override fun onActivityStarted(activity: Activity) = Unit
    override fun onActivityStopped(activity: Activity) = Unit
    override fun onActivitySaveInstanceState(activity: Activity, outState: android.os.Bundle) = Unit
}
