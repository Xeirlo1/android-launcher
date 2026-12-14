# Discord Social SDK dependency

This folder expects the official **Discord Social SDK for Android**, version **1.10 or newer**. Android Rich Presence over RPC was added in 1.10 and does not require OAuth/account linking.

## Enable and obtain the SDK

1. Open the [Discord Developer Portal](https://discord.com/developers/applications) and select application `1581957529984962632`.
2. In the left sidebar, open **Discord Social SDK → Getting Started**.
3. Complete and submit the SDK enablement form for your game. The **Downloads** section becomes available after Discord enables the SDK for the application.
4. Download the Android SDK package and locate the supplied `discord_partner_sdk.aar`.
5. Place that file here as:

   `app/libs/discord_partner_sdk.aar`

The AAR is not included in this repository. Do not add Discord account tokens, OAuth secrets, or other private credentials to source control.

## Build behavior

Gradle enables the Discord Prefab/CMake dependency only when the AAR is present. Without it, the launcher can still build, but Rich Presence is deliberately disabled. A successful build without the AAR is **not** a working Rich Presence build.

The native integration uses the no-auth RPC flow: it sets the application ID, publishes the Geometry Dash activity and uploaded `geometry_dash_icon` asset, pumps SDK callbacks, and clears the activity when the game activity is destroyed. The Discord Android app must be installed and signed in for the presence to appear.
