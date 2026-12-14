package com.geode.launcher.discord

import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import com.discord.socialsdk.DiscordSocialSdkInit
import java.util.concurrent.Executors
import java.util.concurrent.ScheduledExecutorService
import java.util.concurrent.TimeUnit

/**
 * Built-in Discord Rich Presence for Geometry Dash.
 * Uses the official Discord Social SDK and the installed Discord app; no login,
 * OAuth flow, user token, or Geode mod is involved.
 */
object DiscordRpc {
    private const val TAG = "GeodeDiscordPresence"
    private const val APPLICATION_ID = 1581957529984962632L
    private const val DISCORD_PACKAGE = "com.discord"

    @Volatile private var initialized = false
    private var ticker: ScheduledExecutorService? = null

    private val librariesLoaded: Boolean by lazy {
        runCatching {
            System.loadLibrary("discord_partner_sdk")
            System.loadLibrary("csdiscord")
            true
        }.onFailure { Log.w(TAG, "Discord SDK libraries unavailable", it) }
            .getOrDefault(false)
    }

    fun start(activity: Activity) {
        if (initialized || !isDiscordInstalled(activity) || !librariesLoaded) return
        runCatching {
            DiscordSocialSdkInit.setEngineActivity(activity)
            if (!nativeInit(APPLICATION_ID)) {
                Log.w(TAG, "Discord SDK client initialization failed")
                return
            }
            initialized = true
            val start = System.currentTimeMillis() / 1000L
            if (!nativeUpdate(
                    "Geometry Dash",
                    null,
                    "Playing Geometry Dash",
                    "geometry_dash_icon",
                    "Geometry Dash",
                    null,
                    null,
                    null,
                    start,
                    0L,
                    0,
                    -1,
                    null, null, null, null,
                    null, 0, 0
                )) {
                Log.w(TAG, "Discord presence update could not be submitted")
            }
            ticker = Executors.newSingleThreadScheduledExecutor { task ->
                Thread(task, "DiscordSdkCallbacks").apply { isDaemon = true }
            }.also { executor ->
                executor.scheduleWithFixedDelay(
                    { runCatching { nativeRunCallbacks() } },
                    50, 100, TimeUnit.MILLISECONDS
                )
            }
            Log.i(TAG, "Geometry Dash Rich Presence started")
        }.onFailure { Log.w(TAG, "Could not start Discord Rich Presence", it) }
    }

    fun shutdown() {
        ticker?.shutdownNow()
        ticker = null
        if (initialized) {
            runCatching { nativeShutdown() }
            initialized = false
            Log.i(TAG, "Geometry Dash Rich Presence cleared")
        }
    }

    private fun isDiscordInstalled(context: Context): Boolean = runCatching {
        if (Build.VERSION.SDK_INT >= 33) {
            context.packageManager.getPackageInfo(
                DISCORD_PACKAGE, PackageManager.PackageInfoFlags.of(0)
            )
        } else {
            @Suppress("DEPRECATION")
            context.packageManager.getPackageInfo(DISCORD_PACKAGE, 0)
        }
        true
    }.getOrDefault(false)

    @JvmStatic private external fun nativeInit(applicationId: Long): Boolean
    @JvmStatic private external fun nativeUpdate(
        name: String, details: String?, state: String?,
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
