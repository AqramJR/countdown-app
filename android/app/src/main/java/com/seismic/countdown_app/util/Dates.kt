package com.seismic.countdown_app.util

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.DecimalStyle
import java.time.format.FormatStyle
import java.util.Locale

/** Localised dates with Western digits, matching the website. */
object Dates {

    fun full(millis: Long): String = full(millis, Locale.getDefault().language)

    fun full(millis: Long, languageTag: String): String =
        DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL)
            .withLocale(Locale.forLanguageTag(languageTag))
            .withDecimalStyle(DecimalStyle.STANDARD)
            .withZone(ZoneId.systemDefault())
            .format(Instant.ofEpochMilli(millis))
}
