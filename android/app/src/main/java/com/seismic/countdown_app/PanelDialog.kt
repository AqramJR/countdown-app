package com.seismic.countdown_app

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import com.seismic.countdown_app.data.Palette

/**
 * A colour-controlled dialog. Platform dialogs take the text colour from the
 * activity theme (a light Material theme), which made the settings rows
 * invisible on dark themes — here every colour comes from the active palette.
 */
object PanelDialog {

    data class Row(
        val label: String,
        val checked: Boolean = false,
        val accent: Boolean = false,
        val onClick: (() -> Unit)? = null,
    )

    fun show(
        context: Context,
        palette: Palette,
        title: String,
        message: String?,
        rows: List<Row>,
        cancelLabel: String,
    ): Dialog {
        val density = context.resources.displayMetrics.density
        fun dp(value: Int) = (value * density).toInt()

        val surface = if (palette.isLight) Color.WHITE else mix(palette.bgTop, palette.bgMid, 0.55f)
        val rowFill = mix(surface, palette.text, if (palette.isLight) 0.05f else 0.09f)

        val dialog = Dialog(context)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        val panel = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            background = rounded(surface, palette.stroke, dp(22).toFloat())
            setPadding(dp(16), dp(18), dp(16), dp(16))
        }

        panel.addView(
            TextView(context).apply {
                text = title
                textSize = 19f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                setTextColor(palette.text)
                gravity = Gravity.START
            },
        )

        if (message.isNullOrBlank()) {
            panel.addView(spacer(context, dp(10)))
        } else {
            panel.addView(
                TextView(context).apply {
                    text = message
                    textSize = 12f
                    setTextColor(palette.muted)
                    setPadding(0, dp(6), 0, dp(12))
                },
            )
        }

        rows.forEach { row ->
            val label = TextView(context).apply {
                text = if (row.checked) "✓  ${row.label}" else row.label
                textSize = 15f
                setTextColor(if (row.checked || row.accent) palette.accent else palette.text)
                gravity = Gravity.START
                setPadding(dp(14), dp(13), dp(14), dp(13))
                background = rounded(rowFill, palette.stroke, dp(14).toFloat())
                isClickable = true
                isFocusable = true
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                ).apply { bottomMargin = dp(8) }
                setOnClickListener {
                    dialog.dismiss()
                    row.onClick?.invoke()
                }
            }
            panel.addView(label)
        }

        panel.addView(
            TextView(context).apply {
                text = cancelLabel
                textSize = 14f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                setTextColor(palette.text)
                gravity = Gravity.CENTER
                setPadding(dp(18), dp(12), dp(18), dp(12))
                background = rounded(rowFill, palette.accent, dp(99).toFloat())
                isClickable = true
                isFocusable = true
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                ).apply { topMargin = dp(6) }
                setOnClickListener { dialog.dismiss() }
            },
        )

        val scroll = object : ScrollView(context) {
            override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
                val cap = (resources.displayMetrics.heightPixels * 0.82f).toInt()
                super.onMeasure(
                    widthMeasureSpec,
                    MeasureSpec.makeMeasureSpec(cap, MeasureSpec.AT_MOST),
                )
            }
        }
        scroll.isFillViewport = false
        scroll.addView(panel, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        dialog.setContentView(
            scroll,
            ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
            ),
        )

        dialog.window?.let { window ->
            window.setLayout(
                (context.resources.displayMetrics.widthPixels * 0.94f).toInt(),
                ViewGroup.LayoutParams.WRAP_CONTENT,
            )
            window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
            val attributes = window.attributes
            attributes.dimAmount = 0.55f
            window.attributes = attributes
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                runCatching { window.setBackgroundBlurRadius(dp(22)) }
            }
        }

        dialog.show()
        return dialog
    }

    private fun spacer(context: Context, height: Int): View =
        View(context).apply {
            layoutParams = LinearLayout.LayoutParams(1, height)
        }

    private fun rounded(fill: Int, stroke: Int, radius: Float): GradientDrawable =
        GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = radius
            setColor(fill)
            setStroke(1, stroke)
        }

    /** Blends [over] into [base] by [amount] (0…1). */
    private fun mix(base: Int, over: Int, amount: Float): Int {
        val t = amount.coerceIn(0f, 1f)
        fun channel(from: Int, to: Int): Int =
            (from + (to - from) * t).toInt().coerceIn(0, 255)
        return Color.argb(
            255,
            channel(Color.red(base), Color.red(over)),
            channel(Color.green(base), Color.green(over)),
            channel(Color.blue(base), Color.blue(over)),
        )
    }
}
