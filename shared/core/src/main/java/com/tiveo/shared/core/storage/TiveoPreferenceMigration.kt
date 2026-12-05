package com.tiveo.shared.core.storage

import android.content.Context
import android.util.Log

private const val LEGACY_PREFIX = "vueo_"
private const val CURRENT_PREFIX = "tiveo_"
private const val MIGRATION_PREFS = "tiveo_preference_migrations"
private const val MIGRATION_COMPLETE = "legacy_brand_preferences_v1"

private val migratedPreferenceFiles = setOf(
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
    val suffix = name.removePrefix(LEGACY_PREFIX)
    return if (suffix != name && suffix in migratedPreferenceFiles) CURRENT_PREFIX + suffix else name
}

internal fun migrateTiveoPreferenceNames(context: Context) {
    val state = context.getSharedPreferences(MIGRATION_PREFS, Context.MODE_PRIVATE)
    if (state.getBoolean(MIGRATION_COMPLETE, false)) return

    var complete = true
    for (suffix in migratedPreferenceFiles) {
        val previous = context.getSharedPreferences(LEGACY_PREFIX + suffix, Context.MODE_PRIVATE).all
        if (previous.isEmpty()) continue
        val current = context.getSharedPreferences(CURRENT_PREFIX + suffix, Context.MODE_PRIVATE)
        val present = current.all
        val editor = current.edit()
        for ((key, value) in previous) {
            if (key in present) continue
            when (value) {
                is Boolean -> editor.putBoolean(key, value)
                is Float -> editor.putFloat(key, value)
                is Int -> editor.putInt(key, value)
                is Long -> editor.putLong(key, value)
                is String -> editor.putString(key, value)
                is Set<*> -> editor.putStringSet(key, value.filterIsInstance<String>().toSet())
            }
        }
        if (!editor.commit()) {
            complete = false
            Log.w("TiveoMigration", "Could not migrate preference file: " + CURRENT_PREFIX + suffix)
        }
    }
    if (complete) state.edit().putBoolean(MIGRATION_COMPLETE, true).commit()
}
