package com.geode.launcher

import android.app.Activity
import android.app.Application

/**
 * Starts Discord Rich Presence when Geometry Dash opens and keeps it alive while
 * the game process remains alive, including while the app is backgrounded.
 */
class DiscordPresenceApplication : Application(), Application.ActivityLifecycleCallbacks {
    override fun onCreate() {
        super.onCreate()
        registerActivityLifecycleCallbacks(this)
    }

    override fun onActivityResumed(activity: Activity) {
        if (activity is GeometryDashActivity) DiscordRpc.start(activity)
    }

    // Do not clear presence on pause/stop: Discord should continue showing the
    // activity while the player switches apps or leaves Geometry Dash in background.
    override fun onActivityPaused(activity: Activity) = Unit
    override fun onActivityDestroyed(activity: Activity) = Unit

    override fun onActivityCreated(activity: Activity, savedInstanceState: android.os.Bundle?) = Unit
    override fun onActivityStarted(activity: Activity) = Unit
    override fun onActivityStopped(activity: Activity) = Unit
    override fun onActivitySaveInstanceState(activity: Activity, outState: android.os.Bundle) = Unit
}
