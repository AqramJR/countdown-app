package com.seismic.countdown_app.util

import android.app.Activity
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.View
import android.widget.ImageButton
import android.widget.TextView
import androidx.core.view.WindowCompat
import com.seismic.countdown_app.FrostedCard
import com.seismic.countdown_app.R
import com.seismic.countdown_app.data.Palette

/** Paints the activity with the selected palette (runtime theming, no XML variants). */
object ThemeApplier {

    fun apply(activity: Activity, palette: Palette) {
        val root = activity.findViewById<View>(R.id.root)
        root.background = GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(palette.bgTop, palette.bgMid, palette.bgBottom),
        )

        val controller = WindowCompat.getInsetsController(activity.window, root)
        controller.isAppearanceLightStatusBars = palette.isLight
        controller.isAppearanceLightNavigationBars = palette.isLight

        val card = activity.findViewById<FrostedCard>(R.id.displayCard)
        card.source = activity.findViewById(R.id.visualLayer)
        card.baseColor = palette.bgMid
        card.tint = Color.argb(
            if (palette.isLight) 168 else 172,
            Color.red(palette.bgMid),
            Color.green(palette.bgMid),
            Color.blue(palette.bgMid),
        )
        card.strokeColor = palette.stroke
        card.cornerRadiusPx = 28f * activity.resources.displayMetrics.density
        card.invalidateFrost()

        // Solid enough to stay legible above the animated background.
        val pill = Color.argb(
            if (palette.isLight) 224 else 209,
            Color.red(palette.bgMid),
            Color.green(palette.bgMid),
            Color.blue(palette.bgMid),
        )

        shape(activity.findViewById(R.id.tvStatus), pill, palette.stroke, 99f)
        shape(activity.findViewById(R.id.btnSettings), pill, palette.stroke, 99f)
        shape(activity.findViewById(R.id.btnRefresh), pill, palette.stroke, 99f)
        shape(activity.findViewById(R.id.tvTargetDate), pill, palette.stroke, 99f)
        shape(activity.findViewById(R.id.tvFillCaption), pill, palette.stroke, 99f)
        shape(activity.findViewById(R.id.tvCustomBadge), pill, palette.accent, 99f)
        shape(activity.findViewById(R.id.btnCopy), pill, palette.accent, 99f)

        activity.findViewById<TextView>(R.id.tvTitle).setTextColor(palette.text)
        activity.findViewById<TextView>(R.id.tvSubtitle).setTextColor(palette.muted)
        activity.findViewById<TextView>(R.id.tvStatus).setTextColor(palette.muted)
        activity.findViewById<TextView>(R.id.tvRemaining).setTextColor(palette.muted)
        activity.findViewById<TextView>(R.id.tvFillCaption).setTextColor(palette.accent)
        activity.findViewById<TextView>(R.id.tvHint).setTextColor(palette.muted)
        activity.findViewById<TextView>(R.id.tvTargetDate).setTextColor(palette.text)
        activity.findViewById<TextView>(R.id.tvCustomBadge).setTextColor(palette.accent)
        activity.findViewById<TextView>(R.id.btnCopy).setTextColor(palette.text)

        tint(activity.findViewById(R.id.btnSettings), palette.muted)
        tint(activity.findViewById(R.id.btnRefresh), palette.muted)
    }

    fun shape(view: View, fill: Int, stroke: Int, radiusDp: Float) {
        val density = view.resources.displayMetrics.density
        val drawable = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = radiusDp * density
            setColor(fill)
            setStroke((1f * density).toInt().coerceAtLeast(1), stroke)
        }
        view.background = drawable
    }

    private fun tint(view: ImageButton, color: Int) {
        view.imageTintList = ColorStateList.valueOf(color)
    }
}
