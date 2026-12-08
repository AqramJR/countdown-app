package com.seismic.countdown_app.util

import android.content.Context
import com.seismic.countdown_app.R
import java.time.Instant
import java.time.ZoneId
import java.util.Locale

enum class Unit {
    YEAR, MONTH, WEEK, DAY, HOUR, MINUTE, SECOND
}

/** The 18 ways the remaining time can be broken down (same list as the website). */
enum class FormatId(val key: String, val units: List<Unit>) {
    YEARS("years", listOf(Unit.YEAR)),
    MONTHS("months", listOf(Unit.MONTH)),
    WEEKS("weeks", listOf(Unit.WEEK)),
    DAYS("days", listOf(Unit.DAY)),
    HOURS("hours", listOf(Unit.HOUR)),
    MINUTES("minutes", listOf(Unit.MINUTE)),
    SECONDS("seconds", listOf(Unit.SECOND)),
    YEARS_MONTHS("years_months", listOf(Unit.YEAR, Unit.MONTH)),
    MONTHS_WEEKS("months_weeks", listOf(Unit.MONTH, Unit.WEEK)),
    WEEKS_DAYS("weeks_days", listOf(Unit.WEEK, Unit.DAY)),
    DAYS_HOURS("days_hours", listOf(Unit.DAY, Unit.HOUR)),
    HOURS_MINUTES("hours_minutes", listOf(Unit.HOUR, Unit.MINUTE)),
    MINUTES_SECONDS("minutes_seconds", listOf(Unit.MINUTE, Unit.SECOND)),
    YEARS_TO_SECONDS(
        "years_to_seconds",
        listOf(Unit.YEAR, Unit.MONTH, Unit.WEEK, Unit.DAY, Unit.HOUR, Unit.MINUTE, Unit.SECOND),
    ),
    MONTHS_TO_SECONDS(
        "months_to_seconds",
        listOf(Unit.MONTH, Unit.WEEK, Unit.DAY, Unit.HOUR, Unit.MINUTE, Unit.SECOND),
    ),
    WEEKS_TO_SECONDS(
        "weeks_to_seconds",
        listOf(Unit.WEEK, Unit.DAY, Unit.HOUR, Unit.MINUTE, Unit.SECOND),
    ),
    DAYS_TO_SECONDS(
        "days_to_seconds",
        listOf(Unit.DAY, Unit.HOUR, Unit.MINUTE, Unit.SECOND),
    ),
    HOURS_TO_SECONDS(
        "hours_to_seconds",
        listOf(Unit.HOUR, Unit.MINUTE, Unit.SECOND),
    );

    companion object {
        fun fromKey(key: String?): FormatId = entries.firstOrNull { it.key == key } ?: DAYS
    }
}

data class Part(val unit: Unit, val value: Long)

object Formats {

    private const val SECOND = 1_000L
    private const val MINUTE = 60 * SECOND
    private const val HOUR = 60 * MINUTE
    private const val DAY = 24 * HOUR
    private const val WEEK = 7 * DAY

    /** Average Gregorian month / year for the single-unit views. */
    private val MONTH = (30.436875 * DAY).toLong()
    private val YEAR = (365.2425 * DAY).toLong()

    private val UNIT_MS = mapOf(
        Unit.YEAR to YEAR,
        Unit.MONTH to MONTH,
        Unit.WEEK to WEEK,
        Unit.DAY to DAY,
        Unit.HOUR to HOUR,
        Unit.MINUTE to MINUTE,
        Unit.SECOND to SECOND,
    )

    private val zone: ZoneId get() = ZoneId.systemDefault()

    private fun plusMonths(fromMillis: Long, months: Long): Long =
        Instant.ofEpochMilli(fromMillis).atZone(zone).plusMonths(months).toInstant().toEpochMilli()

    private fun monthsBetween(fromMillis: Long, toMillis: Long): Long {
        val from = Instant.ofEpochMilli(fromMillis).atZone(zone)
        val to = Instant.ofEpochMilli(toMillis).atZone(zone)
        var months = (to.year - from.year) * 12L + (to.monthValue - from.monthValue)
        if (months > 0 && from.plusMonths(months).toInstant().toEpochMilli() > toMillis) months -= 1
        return months.coerceAtLeast(0)
    }

    fun parts(targetMillis: Long, now: Long, format: FormatId): List<Part> {
        val units = format.units
        val diff = (targetMillis - now).coerceAtLeast(0)
        if (diff <= 0) return units.map { Part(it, 0) }
        if (units.size == 1) return listOf(Part(units[0], diff / UNIT_MS.getValue(units[0])))
        return cascade(units, now, targetMillis)
    }

    /**
     * Walks the units in order: calendar months for years/months, then the rest
     * of the time in weeks / days / hours / minutes / seconds.
     */
    private fun cascade(units: List<Unit>, fromMs: Long, toMs: Long): List<Part> {
        val parts = mutableListOf<Part>()
        var cursor = fromMs
        var index = 0

        if (units[0] == Unit.YEAR || units[0] == Unit.MONTH) {
            val months = monthsBetween(fromMs, toMs)
            if (units[0] == Unit.YEAR) {
                parts += Part(Unit.YEAR, months / 12)
                index = 1
                if (units.size > 1 && units[1] == Unit.MONTH) {
                    parts += Part(Unit.MONTH, months % 12)
                    index = 2
                }
            } else {
                parts += Part(Unit.MONTH, months)
                index = 1
            }
            cursor = plusMonths(fromMs, months)
        }

        var rest = (toMs - cursor).coerceAtLeast(0)
        for (i in index until units.size) {
            val size = UNIT_MS.getValue(units[i])
            val value = rest / size
            parts += Part(units[i], value)
            rest -= value * size
        }
        return parts
    }

    /** "0 years 9 months" becomes "9 months". */
    fun trimLeadingZero(parts: List<Part>): List<Part> {
        var start = 0
        while (start < parts.size - 1 && parts[start].value == 0L) start += 1
        return if (start == 0) parts else parts.drop(start)
    }
}

/** Turns parts into text using the plural rules of the active language. */
object FormatText {

    private fun pluralRes(unit: Unit): Int = when (unit) {
        Unit.YEAR -> R.plurals.unit_year
        Unit.MONTH -> R.plurals.unit_month
        Unit.WEEK -> R.plurals.unit_week
        Unit.DAY -> R.plurals.unit_day
        Unit.HOUR -> R.plurals.unit_hour
        Unit.MINUTE -> R.plurals.unit_minute
        Unit.SECOND -> R.plurals.unit_second
    }

    fun number(value: Long): String = String.format(Locale.US, "%,d", value)

    fun unitLabel(context: Context, unit: Unit, value: Long): String =
        context.resources.getQuantityString(pluralRes(unit), value.toInt())

    private fun compact(language: String): Boolean = language == "ja" || language == "zh"

    /** "1 year and 3 months" / "1 year, 3 months and 2 weeks" / "1年3ヶ月". */
    fun describe(context: Context, parts: List<Part>): String {
        val language = context.resources.configuration.locales[0].language
        val tight = compact(language)
        val join = if (tight) "" else context.getString(R.string.join_pair)
        val list = if (tight) "" else context.getString(R.string.join_list)
        val space = if (tight) "" else " "
        val render = { part: Part ->
            number(part.value) + space + unitLabel(context, part.unit, part.value)
        }

        if (parts.size <= 1) return parts.joinToString("") { render(it) }
        val head = parts.dropLast(1).joinToString(list) { render(it) }
        return head + join + render(parts.last())
    }

    /** Compact "06:23:11" breakdown shown under the main value. */
    fun clock(context: Context, targetMillis: Long, now: Long): String {
        var rest = ((targetMillis - now).coerceAtLeast(0)) / 1000
        val days = rest / 86_400
        rest -= days * 86_400
        val hours = rest / 3_600
        rest -= hours * 3_600
        val minutes = rest / 60
        val seconds = rest - minutes * 60
        return String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
    }
}
