#include <jni.h>
#include <android/log.h>

#include <ctime>
#include <memory>

#if defined(ARCLIGHT_DISCORD_SDK_AVAILABLE)
#define DISCORDPP_IMPLEMENTATION
#include "discordpp.h"
#endif

namespace {
constexpr char kLogTag[] = "ArclightDiscordPresence";
constexpr uint64_t kDiscordApplicationId = 1581957529984962632ULL;

#if defined(ARCLIGHT_DISCORD_SDK_AVAILABLE)
std::shared_ptr<discordpp::Client> g_client;
bool g_presenceStarted = false;
#endif
} // namespace

extern "C" JNIEXPORT void JNICALL
Java_com_geode_launcher_DiscordPresenceApplication_nativeStartDiscordPresence(
    JNIEnv*, jobject) {
#if defined(ARCLIGHT_DISCORD_SDK_AVAILABLE)
    if (g_presenceStarted) return;

    g_client = std::make_shared<discordpp::Client>();
    g_client->SetApplicationId(kDiscordApplicationId);

    discordpp::Activity activity;
    activity.SetType(discordpp::ActivityTypes::Playing);
    activity.SetDetails("Playing Geometry Dash");
    activity.SetState("In-game");
    activity.SetSupportedPlatforms(discordpp::ActivityGamePlatforms::Android);

    discordpp::ActivityTimestamps timestamps;
    timestamps.SetStart(std::time(nullptr));
    activity.SetTimestamps(timestamps);

    // Upload the square Geometry Dash game icon in Developer Portal >
    // Rich Presence > Art Assets using the key "geometry_dash_icon".
    discordpp::ActivityAssets assets;
    assets.SetLargeImage("geometry_dash_icon");
    assets.SetLargeText("Geometry Dash");
    activity.SetAssets(assets);

    g_presenceStarted = true;
    g_client->UpdateRichPresence(activity, [](const discordpp::ClientResult& result) {
        if (!result.Successful()) {
            __android_log_print(ANDROID_LOG_WARN, kLogTag,
                                "Discord Rich Presence update failed");
        } else {
            __android_log_print(ANDROID_LOG_INFO, kLogTag,
                                "Discord Rich Presence updated");
        }
    });
#else
    __android_log_print(ANDROID_LOG_WARN, kLogTag,
                        "Discord Social SDK AAR missing; presence is disabled");
#endif
}

extern "C" JNIEXPORT void JNICALL
Java_com_geode_launcher_DiscordPresenceApplication_nativeRunDiscordCallbacks(
    JNIEnv*, jobject) {
#if defined(ARCLIGHT_DISCORD_SDK_AVAILABLE)
    if (g_client) {
        discordpp::RunCallbacks();
    }
#endif
}

extern "C" JNIEXPORT void JNICALL
Java_com_geode_launcher_DiscordPresenceApplication_nativeStopDiscordPresence(
    JNIEnv*, jobject) {
#if defined(ARCLIGHT_DISCORD_SDK_AVAILABLE)
    if (g_client && g_presenceStarted) {
        g_client->ClearRichPresence();
        discordpp::RunCallbacks();
    }
    g_presenceStarted = false;
    g_client.reset();
#endif
}
