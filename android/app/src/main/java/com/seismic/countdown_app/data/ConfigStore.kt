package com.seismic.countdown_app.data

import android.content.Context

/**
 * Persists the settings downloaded from Firebase Hosting, plus an optional
 * per-device override chosen from the in-app settings screen.
 */
object ConfigStore {

    private const val PREFS = "countdown_config"

    private const val KEY_BASE_TITLE = "base_title"
    private const val KEY_BASE_SUBTITLE = "base_subtitle"
    private const val KEY_BASE_TARGET = "base_target_millis"
    private const val KEY_BASE_START = "base_start_millis"
    private const val KEY_BASE_UPDATED = "base_updated_millis"

    private const val KEY_OVERRIDE_TARGET = "override_target_millis"

    /** Saves the values published on the website (does not touch the override). */
    fun saveRemote(context: Context, config: CountdownConfig) {
        prefs(context)
            .edit()
            .putString(KEY_BASE_TITLE, config.title)
            .putString(KEY_BASE_SUBTITLE, config.subtitle)
            .putLong(KEY_BASE_TARGET, config.targetMillis)
            .putLong(KEY_BASE_START, config.startMillis ?: -1L)
            .putLong(KEY_BASE_UPDATED, config.updatedAtMillis ?: -1L)
            .apply()
    }

    fun loadBase(context: Context): CountdownConfig? {
        val store = prefs(context)
        val target = store.getLong(KEY_BASE_TARGET, -1L)
        if (target <= 0L) return null

        val start = store.getLong(KEY_BASE_START, -1L)
        val updated = store.getLong(KEY_BASE_UPDATED, -1L)

        return CountdownConfig(
            title = store.getString(KEY_BASE_TITLE, null) ?: DefaultConfig.value.title,
            subtitle = store.getString(KEY_BASE_SUBTITLE, null).orEmpty(),
            targetMillis = target,
            startMillis = start.takeIf { it > 0L },
            updatedAtMillis = updated.takeIf { it > 0L },
        )
    }

    /** The effective settings: the published date, unless this device overrides it. */
    fun load(context: Context): CountdownConfig? {
        val base = loadBase(context) ?: return null
        val override = prefs(context).getLong(KEY_OVERRIDE_TARGET, -1L)
        return if (override > 0L) base.copy(targetMillis = override) else base
    }

    fun setOverride(context: Context, targetMillis: Long) {
        prefs(context).edit().putLong(KEY_OVERRIDE_TARGET, targetMillis).apply()
    }

    fun clearOverride(context: Context) {
        prefs(context).edit().remove(KEY_OVERRIDE_TARGET).apply()
    }

    fun hasOverride(context: Context): Boolean =
        prefs(context).getLong(KEY_OVERRIDE_TARGET, -1L) > 0L

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}
