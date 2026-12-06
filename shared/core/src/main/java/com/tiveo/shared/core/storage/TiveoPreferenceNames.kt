package com.tiveo.shared.core.storage


private const val WIRE_PREFIX = "vueo_"
private const val CURRENT_PREFIX = "tiveo_"

private val preferenceFileSuffixes = setOf(
    "catalog_cache",
    "content_manager",
    "crash_diagnostics",
    "crash_recovery",
    "data_migrations",
    "library",
    "library_episode_index",
    "library_ui",
    "performance_diagnostics",
    "playback",
    "player_frame",
    "player_gestures",
    "player_subtitles",
    "plugin_health",
    "plugin_scrapers",
    "plugins",
    "profiles",
    "provider_diagnostics",
    "settings",
    "smartsubs",
    "smartsubs_sync_signal",
    "sync_options",
    "trakt",
    "trakt_tokens",
    "tv_browse",
    "tv_content_manager",
    "tv_home",
    "tv_home_freshness",
    "tv_library",
    "tv_motion_temporary_v1",
    "tv_motion_v1",
    "tv_playback",
    "tv_search",
    "tv_settings",
    "tv_ui",
    "tv_update_state",
    "tv_watch_next",
    "update_state",
)

/** Sync and imported backups can still refer to the original protocol names. */
internal fun localTiveoPreferenceName(name: String): String {
    val suffix = name.removePrefix(WIRE_PREFIX)
    return if (suffix != name && suffix in preferenceFileSuffixes) CURRENT_PREFIX + suffix else name
}
