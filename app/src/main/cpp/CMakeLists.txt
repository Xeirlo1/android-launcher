cmake_minimum_required(VERSION 3.21)

project(launcherfix)

add_library(launcherfix SHARED
    launcher-fix.cpp
    patcher.cpp
)

target_compile_features(launcherfix PUBLIC cxx_std_20)
set_target_properties(launcherfix PROPERTIES CXX_EXTENSIONS OFF)

set_target_properties(launcherfix PROPERTIES
    INTERPROCEDURAL_OPTIMIZATION ON
    UNITY_BUILD ON
    C_VISIBILITY_PRESET hidden
    CXX_VISIBILITY_PRESET hidden
)

target_link_libraries(launcherfix PRIVATE log)

# The Discord Social SDK is supplied by app/libs/discord_partner_sdk.aar.
# Link its Prefab target to the JNI bridge so cdiscord.h and the SDK runtime
# are both available to the native compiler/linker.
find_package(discord_partner_sdk REQUIRED CONFIG)

add_library(csdiscord SHARED csdiscord.c)
target_compile_features(csdiscord PRIVATE c_std_11)
target_link_libraries(csdiscord PRIVATE
    discord_partner_sdk::discord_partner_sdk
    android
    log
    dl
)
