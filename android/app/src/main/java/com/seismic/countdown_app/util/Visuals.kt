package com.seismic.countdown_app.util

/** Background visuals that fill the screen as the countdown reaches zero. */
enum class VisualId(val key: String) {
    OFF("off"),
    DOTS("dots"),
    BARS("bars"),
    RING("ring"),
    SPARKLE("sparkle"),
    WATER("water");

    companion object {
        fun fromKey(key: String?): VisualId = entries.firstOrNull { it.key == key } ?: DOTS
    }
}

/** How often a new mark appears. */
enum class StepId(val key: String) {
    SECOND("second"),
    MINUTE("minute"),
    HOUR("hour"),
    DAY("day");

    companion object {
        fun fromKey(key: String?): StepId = entries.firstOrNull { it.key == key } ?: DAY
    }
}

/** One mark per unit — marks are counted exactly, never scaled. */
data class Fill(
    val filled: Long,
    val total: Long,
    val ratio: Float,
)

object Visuals {

    private const val SECOND = 1_000L
    private const val MINUTE = 60 * SECOND
    private const val HOUR = 60 * MINUTE
    private const val DAY = 24 * HOUR

    /** The last year is used when the config has no start date. */
    private const val DEFAULT_SPAN_MS = 365 * DAY

    fun unit(step: StepId): Unit = when (step) {
        StepId.SECOND -> Unit.SECOND
        StepId.MINUTE -> Unit.MINUTE
        StepId.HOUR -> Unit.HOUR
        StepId.DAY -> Unit.DAY
    }

    private fun stepMs(step: StepId): Long = when (step) {
        StepId.SECOND -> SECOND
        StepId.MINUTE -> MINUTE
        StepId.HOUR -> HOUR
        StepId.DAY -> DAY
    }

    /**
     * Counts the marks exactly: a year of seconds is 31,536,000 marks. The
     * renderer decides how to draw that many, the maths never divides them.
     */
    fun fill(
        startMillis: Long?,
        targetMillis: Long,
        now: Long,
        step: StepId,
    ): Fill {
        val span = if (startMillis != null && targetMillis > startMillis) {
            targetMillis - startMillis
        } else {
            DEFAULT_SPAN_MS
        }
        val began = startMillis ?: (targetMillis - span)
        val elapsed = (now - began).coerceIn(0, span)
        val ratio = if (span > 0) elapsed.toFloat() / span else 0f

        val unit = stepMs(step)
        val total = (span / unit).coerceAtLeast(1)
        val filled = (elapsed / unit).coerceAtMost(total)

        return Fill(filled, total, ratio)
    }
}
