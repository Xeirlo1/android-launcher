# Discord Social SDK dependency

This folder expects the official **Discord Social SDK for Android**, version **1.10 or newer**.

1. Open the Discord Developer Portal and select application `1581957529984962632`.
2. Open **Discord Social SDK → Downloads** and download the Android SDK package.
3. Copy the supplied `discord_partner_sdk.aar` into this folder as:

   `app/libs/discord_partner_sdk.aar`

Do not commit Discord account tokens, OAuth secrets, or private credentials. The AAR is a separately distributed SDK dependency; it is intentionally not included in this source repository.

The launcher has a no-SDK fallback so ordinary builds can still compile, but Rich Presence is disabled until this AAR is present. The native CMake target then links the SDK through its Prefab package.
