package com.seismic.countdown_app.data

import android.graphics.Color
import com.seismic.countdown_app.R

/** The six colour palettes, mirroring the ones on the website. */
enum class ThemeId(val key: String) {
    MIDNIGHT("midnight"),
    AURORA("aurora"),
    SUNSET("sunset"),
    NORD("nord"),
    DAYLIGHT("daylight"),
    SAKURA("sakura");

    companion object {
        fun fromKey(key: String?): ThemeId = entries.firstOrNull { it.key == key } ?: MIDNIGHT
    }
}

data class Palette(
    val bgTop: Int,
    val bgMid: Int,
    val bgBottom: Int,
    val card: Int,
    val stroke: Int,
    val text: Int,
    val muted: Int,
    val accent: Int,
    val accent2: Int,
    val onAccent: Int,
    val isLight: Boolean,
    val widgetBackground: Int,
) {
    companion object {
        private fun rgb(hex: String): Int = Color.parseColor(hex)

        fun of(theme: ThemeId): Palette = when (theme) {
            ThemeId.MIDNIGHT -> Palette(
                bgTop = rgb("#0A0F26"),
                bgMid = rgb("#05060F"),
                bgBottom = rgb("#170F33"),
                card = rgb("#14FFFFFF"),
                stroke = rgb("#26FFFFFF"),
                text = rgb("#EEF2FF"),
                muted = rgb("#93A0C4"),
                accent = rgb("#7DD3FC"),
                accent2 = rgb("#C084FC"),
                onAccent = rgb("#07102A"),
                isLight = false,
                widgetBackground = R.drawable.widget_bg_midnight,
            )
            ThemeId.AURORA -> Palette(
                bgTop = rgb("#06201C"),
                bgMid = rgb("#04120F"),
                bgBottom = rgb("#0B2B24"),
                card = rgb("#14FFFFFF"),
                stroke = rgb("#26FFFFFF"),
                text = rgb("#E7FFF8"),
                muted = rgb("#8FB8AB"),
                accent = rgb("#5EEAD4"),
                accent2 = rgb("#A3E635"),
                onAccent = rgb("#04201A"),
                isLight = false,
                widgetBackground = R.drawable.widget_bg_aurora,
            )
            ThemeId.SUNSET -> Palette(
                bgTop = rgb("#24080F"),
                bgMid = rgb("#14060A"),
                bgBottom = rgb("#331014"),
                card = rgb("#14FFFFFF"),
                stroke = rgb("#26FFFFFF"),
                text = rgb("#FFF0EA"),
                muted = rgb("#C9A196"),
                accent = rgb("#FDBA74"),
                accent2 = rgb("#F472B6"),
                onAccent = rgb("#2A1003"),
                isLight = false,
                widgetBackground = R.drawable.widget_bg_sunset,
            )
            ThemeId.NORD -> Palette(
                bgTop = rgb("#0D1626"),
                bgMid = rgb("#060B14"),
                bgBottom = rgb("#122033"),
                card = rgb("#14FFFFFF"),
                stroke = rgb("#26FFFFFF"),
                text = rgb("#E5EDF9"),
                muted = rgb("#90A3BD"),
                accent = rgb("#93C5FD"),
                accent2 = rgb("#67E8F9"),
                onAccent = rgb("#06162B"),
                isLight = false,
                widgetBackground = R.drawable.widget_bg_nord,
            )
            ThemeId.DAYLIGHT -> Palette(
                bgTop = rgb("#F7F9FF"),
                bgMid = rgb("#EEF2FB"),
                bgBottom = rgb("#E6ECFB"),
                card = rgb("#B3FFFFFF"),
                stroke = rgb("#1F0D1730"),
                text = rgb("#0D1730"),
                muted = rgb("#5A6A8C"),
                accent = rgb("#4F46E5"),
                accent2 = rgb("#0EA5E9"),
                onAccent = rgb("#FFFFFF"),
                isLight = true,
                widgetBackground = R.drawable.widget_bg_daylight,
            )
            ThemeId.SAKURA -> Palette(
                bgTop = rgb("#FFF7FB"),
                bgMid = rgb("#FDF2F8"),
                bgBottom = rgb("#FBE6F2"),
                card = rgb("#B8FFFFFF"),
                stroke = rgb("#1F3B0A24"),
                text = rgb("#3B0A24"),
                muted = rgb("#8A5C74"),
                accent = rgb("#DB2777"),
                accent2 = rgb("#A855F7"),
                onAccent = rgb("#FFFFFF"),
                isLight = true,
                widgetBackground = R.drawable.widget_bg_sakura,
            )
        }
    }
}
