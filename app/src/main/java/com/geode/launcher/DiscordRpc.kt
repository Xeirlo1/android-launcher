package com.geode.launcher

import android.app.Activity
import android.util.Log
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

/** Arclight-derived Discord Android Rich Presence client for Geometry Dash. */
object DiscordRpc {
    private const val TAG = "GeodeDiscord"
    private const val APPLICATION_ID = 1581957529984962632L
    @Volatile private var initialized = false
    private var callbackWorker = newWorker()

    private fun newWorker() = Executors.newSingleThreadScheduledExecutor { r ->
        Thread(r, "DiscordPresenceCallbacks").apply { isDaemon = true }
    }

    @Synchronized
    fun start(activity: Activity) {
        if (initialized) return
        try {
            System.loadLibrary("discord_partner_sdk")
            System.loadLibrary("launcherfix")
            com.discord.socialsdk.DiscordSocialSdkInit.setEngineActivity(activity)
            initialized = nativeInit(APPLICATION_ID)
            if (!initialized) {
                Log.w(TAG, "Discord SDK initialization was not accepted")
                return
            }
            nativeUpdate(
                "Geometry Dash", "Playing Geometry Dash", "In-game",
                "geometry_dash_icon", "Geometry Dash", null, null, null,
                System.currentTimeMillis() / 1000L, 0L, 0, 0,
                null, null, null, null, null, 0, 0
            )
            callbackWorker.shutdownNow()
            callbackWorker = newWorker()
            callbackWorker.scheduleWithFixedDelay(
                { runCatching { nativeRunCallbacks() } }, 50, 100, TimeUnit.MILLISECONDS
            )
            Log.i(TAG, "Geometry Dash Rich Presence started")
        } catch (error: Throwable) {
            initialized = false
            Log.w(TAG, "Discord Rich Presence could not start", error)
        }
    }

    @Synchronized
    fun shutdown() {
        callbackWorker.shutdownNow()
        if (!initialized) return
        runCatching { nativeShutdown() }
            .onFailure { Log.w(TAG, "Could not clear Discord Rich Presence", it) }
        initialized = false
    }

    @JvmStatic private external fun nativeInit(applicationId: Long): Boolean
    @JvmStatic private external fun nativeUpdate(
        name: String, details: String, state: String,
        largeImage: String?, largeText: String?, largeUrl: String?,
        smallImage: String?, smallText: String?,
        startEpochSec: Long, endEpochSec: Long,
        activityType: Int, statusDisplayType: Int,
        button1Label: String?, button1Url: String?,
        button2Label: String?, button2Url: String?,
        partyId: String?, partySize: Int, partyMax: Int
    ): Boolean
    @JvmStatic private external fun nativeRunCallbacks()
    @JvmStatic private external fun nativeLastResult(): String
    @JvmStatic private external fun nativeShutdown()
}
