cmake_minimum_required(VERSION 3.21)

project(launcherfix)

add_library(launcherfix SHARED
    launcher-fix.cpp
    patcher.cpp
    discord-presence.cpp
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

if(ARCLIGHT_DISCORD_SDK)
    find_package(discord_partner_sdk REQUIRED CONFIG)
    target_compile_definitions(launcherfix PRIVATE ARCLIGHT_DISCORD_SDK_AVAILABLE=1)
    target_link_libraries(launcherfix PRIVATE discord_partner_sdk::discord_partner_sdk)
else()
    message(WARNING "Discord Social SDK AAR not found; Rich Presence is disabled in this build.")
endif()


# Discord Social SDK Rich Presence bridge (the SDK AAR is packaged by Gradle).
add_library(csdiscord SHARED csdiscord.c)
target_include_directories(csdiscord PRIVATE ${CMAKE_CURRENT_SOURCE_DIR})
target_link_libraries(csdiscord PRIVATE android log dl)
