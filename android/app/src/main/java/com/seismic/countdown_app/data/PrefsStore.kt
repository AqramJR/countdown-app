package com.seismic.countdown_app.data

import android.content.Context
import com.seismic.countdown_app.util.FormatId
import com.seismic.countdown_app.util.StepId
import com.seismic.countdown_app.util.VisualId
import java.util.Locale

/**
 * Per-device preferences: language, theme, the format used on screen and the
 * format used when copying, plus the background visual and its step.
 * All of them are local to the device.
 */
object PrefsStore {

    private const val FILE = "countdown_prefs"
    private const val KEY_LOCALE = "locale"
    private const val KEY_THEME = "theme"
    private const val KEY_VIEW = "view_format"
    private const val KEY_COPY = "copy_format"
    private const val KEY_VISUAL = "visual"
    private const val KEY_STEP = "visual_step"

    val SUPPORTED_LOCALES = listOf("en", "ar", "es", "de", "ja", "zh")

    private fun prefs(context: Context) = context.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    /** The saved language, or the system language when we support it, otherwise English. */
    fun locale(context: Context): String {
        val saved = prefs(context).getString(KEY_LOCALE, null)
        if (saved != null && saved in SUPPORTED_LOCALES) return saved
        val system = Locale.getDefault().language
        return if (system in SUPPORTED_LOCALES) system else "en"
    }

    fun setLocale(context: Context, tag: String) {
        if (tag !in SUPPORTED_LOCALES) return
        prefs(context).edit().putString(KEY_LOCALE, tag).apply()
    }

    fun theme(context: Context): ThemeId {
        val saved = prefs(context).getString(KEY_THEME, null)
        return ThemeId.fromKey(saved)
    }

    fun setTheme(context: Context, theme: ThemeId) {
        prefs(context).edit().putString(KEY_THEME, theme.key).apply()
    }

    fun viewFormat(context: Context): FormatId {
        val saved = prefs(context).getString(KEY_VIEW, null)
        return FormatId.fromKey(saved)
    }

    fun setViewFormat(context: Context, format: FormatId) {
        prefs(context).edit().putString(KEY_VIEW, format.key).apply()
    }

    fun copyFormat(context: Context): FormatId {
        val saved = prefs(context).getString(KEY_COPY, null)
        return FormatId.fromKey(saved)
    }

    fun setCopyFormat(context: Context, format: FormatId) {
        prefs(context).edit().putString(KEY_COPY, format.key).apply()
    }

    fun visual(context: Context): VisualId {
        val saved = prefs(context).getString(KEY_VISUAL, null)
        return VisualId.fromKey(saved)
    }

    fun setVisual(context: Context, visual: VisualId) {
        prefs(context).edit().putString(KEY_VISUAL, visual.key).apply()
    }

    fun step(context: Context): StepId {
        val saved = prefs(context).getString(KEY_STEP, null)
        return StepId.fromKey(saved)
    }

    fun setStep(context: Context, step: StepId) {
        prefs(context).edit().putString(KEY_STEP, step.key).apply()
    }
}
