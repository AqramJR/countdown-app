package com.seismic.countdown_app.util

import android.content.Context
import android.content.res.Configuration
import java.util.Locale

/** Applies the chosen language to a context (activity or widget). */
object Locales {

    private val RTL_LANGUAGES = setOf("ar", "he", "fa", "ur")

    fun wrap(base: Context, tag: String): Context {
        val locale = Locale.forLanguageTag(tag)
        Locale.setDefault(locale)
        val configuration = Configuration(base.resources.configuration)
        configuration.setLocale(locale)
        configuration.setLayoutDirection(locale)
        return base.createConfigurationContext(configuration)
    }

    fun isRtl(tag: String): Boolean = tag.substringBefore('-') in RTL_LANGUAGES

    /** The language tag the app should render with. */
    fun current(context: Context): String = context.resources.configuration.locales[0].language
}
