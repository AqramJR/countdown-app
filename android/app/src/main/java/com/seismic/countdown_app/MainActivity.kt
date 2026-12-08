package com.seismic.countdown_app

import android.app.DatePickerDialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.seismic.countdown_app.data.ConfigApi
import com.seismic.countdown_app.data.ConfigStore
import com.seismic.countdown_app.data.CountdownConfig
import com.seismic.countdown_app.data.DefaultConfig
import com.seismic.countdown_app.data.Palette
import com.seismic.countdown_app.data.PrefsStore
import com.seismic.countdown_app.data.ThemeId
import com.seismic.countdown_app.util.Dates
import com.seismic.countdown_app.util.FormatId
import com.seismic.countdown_app.util.FormatText
import com.seismic.countdown_app.util.Formats
import com.seismic.countdown_app.util.Locales
import com.seismic.countdown_app.util.StepId
import com.seismic.countdown_app.util.ThemeApplier
import com.seismic.countdown_app.util.VisualId
import com.seismic.countdown_app.util.Visuals
import com.seismic.countdown_app.widget.WidgetRenderer
import com.seismic.countdown_app.widget.WidgetScheduler
import kotlinx.coroutines.launch
import java.util.Calendar

class MainActivity : AppCompatActivity() {

    private lateinit var tvStatus: TextView
    private lateinit var tvTitle: TextView
    private lateinit var tvSubtitle: TextView
    private lateinit var tvRemaining: TextView
    private lateinit var tvFillCaption: TextView
    private lateinit var tvTargetDate: TextView
    private lateinit var tvCustomBadge: TextView
    private lateinit var tvHint: TextView
    private lateinit var btnCopy: TextView
    private lateinit var displayRow: LinearLayout
    private lateinit var visualView: VisualView
    private lateinit var displayCard: FrostedCard

    private val numberViews = ArrayList<TextView>()
    private val labelViews = ArrayList<TextView>()
    private var renderedKey: String? = null

    private var config: CountdownConfig = DefaultConfig.value
    private var isFetching = false

    private val handler = Handler(Looper.getMainLooper())
    private val frostRefresh = Runnable {
        if (::displayCard.isInitialized) displayCard.invalidateFrost()
    }
    private val ticker = object : Runnable {
        override fun run() {
            renderCounter()
            handler.postDelayed(this, 1_000L - System.currentTimeMillis() % 1_000L)
        }
    }

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(Locales.wrap(newBase, PrefsStore.locale(newBase)))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvStatus = findViewById(R.id.tvStatus)
        tvTitle = findViewById(R.id.tvTitle)
        tvSubtitle = findViewById(R.id.tvSubtitle)
        tvRemaining = findViewById(R.id.tvRemaining)
        tvFillCaption = findViewById(R.id.tvFillCaption)
        tvTargetDate = findViewById(R.id.tvTargetDate)
        tvCustomBadge = findViewById(R.id.tvCustomBadge)
        tvHint = findViewById(R.id.tvHint)
        btnCopy = findViewById(R.id.btnCopy)
        displayRow = findViewById(R.id.displayRow)
        visualView = findViewById(R.id.visualLayer)
        displayCard = findViewById(R.id.displayCard)
        displayCard.source = visualView
        findViewById<ScrollView>(R.id.scroll).setOnScrollChangeListener { _, _, _, _, _ ->
            // Debounced: a blur pass per scroll frame would be wasted work.
            handler.removeCallbacks(frostRefresh)
            handler.postDelayed(frostRefresh, 90L)
        }

        findViewById<ImageButton>(R.id.btnRefresh).setOnClickListener { loadConfig(force = true) }
        findViewById<ImageButton>(R.id.btnSettings).setOnClickListener { showSettings() }
        btnCopy.setOnClickListener { copyCountdown() }

        ConfigStore.load(this)?.let { config = it }
        applyTheme()
        applyHeader()
        renderCounter()
    }

    override fun onStart() {
        super.onStart()
        loadConfig(force = true)
    }

    override fun onResume() {
        super.onResume()
        handler.removeCallbacks(ticker)
        handler.post(ticker)
        WidgetScheduler.requestImmediateRefresh(this)
    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacks(ticker)
    }

    // ---------------------------------------------------------------- display

    private fun applyTheme() {
        val palette = Palette.of(PrefsStore.theme(this))
        ThemeApplier.apply(this, palette)
        renderedKey = null
    }

    private fun applyHeader() {
        tvTitle.text = getString(R.string.app_name)
        tvSubtitle.text = getString(R.string.app_subtitle)
        tvTargetDate.text = getString(R.string.target_date, Dates.full(config.targetMillis))
        tvHint.text = getString(R.string.hint_widget)
        tvCustomBadge.visibility = if (ConfigStore.hasOverride(this)) View.VISIBLE else View.GONE
    }

    private fun renderCounter() {
        val now = System.currentTimeMillis()
        val palette = Palette.of(PrefsStore.theme(this))
        val finished = config.targetMillis <= now
        val format = PrefsStore.viewFormat(this)
        val parts = if (finished) {
            emptyList()
        } else {
            Formats.trimLeadingZero(Formats.parts(config.targetMillis, now, format))
        }

        val key = listOf(format.key, parts.size, palette.text, finished).joinToString("|")
        if (key != renderedKey) {
            renderedKey = key
            numberViews.clear()
            labelViews.clear()
            displayRow.removeAllViews()

            if (finished) {
                val row = newRow(0)
                val block = buildBlock(row, palette, 40f)
                block.first.text = "🎉"
                block.second.text = getString(R.string.finished_message)
            } else {
                val longest = parts.maxOfOrNull { FormatText.number(it.value).length } ?: 0
                val size = when {
                    parts.size > 2 -> if (longest > 5) 20f else 26f
                    parts.size > 1 -> if (longest > 7) 22f else 30f
                    longest > 7 -> 30f
                    else -> 58f
                }
                val perRow = when {
                    parts.size <= 2 -> parts.size.coerceAtLeast(1)
                    parts.size <= 4 -> 2
                    else -> 3
                }
                parts.chunked(perRow).forEachIndexed { rowIndex, rowParts ->
                    val row = newRow(rowIndex)
                    rowParts.forEachIndexed { index, _ ->
                        if (index > 0) row.addView(separator(if (parts.size > 2) 14 else 26))
                        val block = buildBlock(row, palette, size)
                        numberViews.add(block.first)
                        labelViews.add(block.second)
                    }
                }
            }

            tvRemaining.text =
                if (finished) Dates.full(config.targetMillis) else getString(R.string.remaining_until)
        }

        if (!finished) {
            parts.forEachIndexed { index, part ->
                numberViews[index].text = FormatText.number(part.value)
                labelViews[index].text = FormatText.unitLabel(this, part.unit, part.value)
            }
        }

        val visual = PrefsStore.visual(this)
        val step = PrefsStore.step(this)
        val fill = Visuals.fill(config.startMillis, config.targetMillis, now, step)
        visualView.update(visual, fill, palette)
        displayCard.invalidateFrost()

        tvFillCaption.visibility =
            if (visual == VisualId.OFF || finished) View.GONE else View.VISIBLE
        if (visual != VisualId.OFF && !finished) {
            tvFillCaption.text = if (visual == VisualId.RING || visual == VisualId.WATER) {
                getString(R.string.fill_percent, Math.round(fill.ratio * 100))
            } else {
                getString(
                    R.string.fill_counts,
                    FormatText.number(fill.filled),
                    FormatText.number(fill.total),
                    FormatText.unitLabel(this, Visuals.unit(step), fill.total),
                )
            }
        }
    }

    private fun newRow(index: Int): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT,
        ).apply { if (index > 0) topMargin = dp(8) }
        displayRow.addView(this)
    }

    private fun buildBlock(parent: LinearLayout, palette: Palette, sizeSp: Float): Pair<TextView, TextView> {
        val block = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
        }

        val number = TextView(this).apply {
            setTextColor(palette.text)
            typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD)
            includeFontPadding = false
            gravity = Gravity.CENTER
            textSize = sizeSp
        }

        val label = TextView(this).apply {
            setTextColor(palette.accent)
            textSize = if (sizeSp < 25f) 11f else 13f
            gravity = Gravity.CENTER
            letterSpacing = 0.06f
            setPadding(0, dp(3), 0, 0)
        }

        block.addView(number)
        block.addView(label)
        parent.addView(block)
        return number to label
    }

    private fun separator(widthDp: Int): View = View(this).apply {
        layoutParams = LinearLayout.LayoutParams(dp(widthDp), 1)
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    // ------------------------------------------------------------------ copy

    private fun copyCountdown() {
        val parts = Formats.trimLeadingZero(
            Formats.parts(
                config.targetMillis,
                System.currentTimeMillis(),
                PrefsStore.copyFormat(this),
            ),
        )
        val text = FormatText.describe(this, parts)
        val clipboard = getSystemService(ClipboardManager::class.java)
        clipboard?.setPrimaryClip(ClipData.newPlainText(getString(R.string.app_name), text))
        Toast.makeText(this, R.string.copied, Toast.LENGTH_SHORT).show()
    }

    // ---------------------------------------------------------------- settings

    private fun showSettings() {
        val viewFormat = PrefsStore.viewFormat(this)
        val copyFormat = PrefsStore.copyFormat(this)
        val locale = PrefsStore.locale(this)
        val theme = PrefsStore.theme(this)
        val visual = PrefsStore.visual(this)
        val step = PrefsStore.step(this)

        val rows = mutableListOf(
            PanelDialog.Row(getString(R.string.settings_change_date)) { showDatePicker() },
            PanelDialog.Row(
                "${getString(R.string.settings_view_format)} · ${getString(formatRes(viewFormat))}",
            ) { showFormatPicker(forView = true) },
            PanelDialog.Row(
                "${getString(R.string.settings_copy_format)} · ${getString(formatRes(copyFormat))}",
            ) { showFormatPicker(forView = false) },
            PanelDialog.Row(
                "${getString(R.string.settings_language)} · ${getString(languageRes(locale))}",
            ) { showLanguagePicker() },
            PanelDialog.Row(
                "${getString(R.string.settings_theme)} · ${getString(themeRes(theme))}",
            ) { showThemePicker() },
            PanelDialog.Row(
                "${getString(R.string.settings_background)} · ${getString(visualRes(visual))}",
            ) { showVisualPicker() },
            PanelDialog.Row(
                "${getString(R.string.settings_step)} · ${getString(stepRes(step))}",
            ) { showStepPicker() },
        )
        if (ConfigStore.hasOverride(this)) {
            rows.add(
                PanelDialog.Row(getString(R.string.settings_reset_date), accent = true) {
                    confirmReset()
                },
            )
        }

        PanelDialog.show(
            this,
            Palette.of(PrefsStore.theme(this)),
            getString(R.string.settings_title),
            getString(R.string.settings_note),
            rows,
            getString(R.string.cancel),
        )
    }

    private fun showChooser(title: String, rows: List<PanelDialog.Row>) {
        PanelDialog.show(
            this,
            Palette.of(PrefsStore.theme(this)),
            title,
            null,
            rows,
            getString(R.string.cancel),
        )
    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance().apply { timeInMillis = config.targetMillis }
        val palette = Palette.of(PrefsStore.theme(this))
        val style = if (palette.isLight) {
            R.style.Theme_Countdown_DatePickerLight
        } else {
            R.style.Theme_Countdown_DatePickerDark
        }
        val picker = DatePickerDialog(
            this,
            style,
            { _, year, month, dayOfMonth ->
                val picked = Calendar.getInstance().apply {
                    clear()
                    set(year, month, dayOfMonth, 0, 0, 0)
                }
                ConfigStore.setOverride(this, picked.timeInMillis)
                reloadFromStore()
                Toast.makeText(this, R.string.settings_saved, Toast.LENGTH_SHORT).show()
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH),
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            picker.setOnShowListener {
                runCatching { picker.window?.setBackgroundBlurRadius(dp(22)) }
            }
        }
        picker.show()
    }

    private fun showFormatPicker(forView: Boolean) {
        val formats = FormatId.entries
        val current = if (forView) PrefsStore.viewFormat(this) else PrefsStore.copyFormat(this)
        val rows = formats.map { format ->
            PanelDialog.Row(getString(formatRes(format)), checked = format == current) {
                if (forView) PrefsStore.setViewFormat(this, format)
                else PrefsStore.setCopyFormat(this, format)
                renderedKey = null
                renderCounter()
                WidgetRenderer.renderAll(this)
            }
        }
        showChooser(
            getString(if (forView) R.string.settings_view_format else R.string.settings_copy_format),
            rows,
        )
    }

    private fun showLanguagePicker() {
        val locales = PrefsStore.SUPPORTED_LOCALES
        val current = PrefsStore.locale(this)
        val rows = locales.map { tag ->
            PanelDialog.Row(getString(languageRes(tag)), checked = tag == current) {
                if (tag != current) {
                    PrefsStore.setLocale(this, tag)
                    WidgetRenderer.renderAll(this)
                    recreate()
                }
            }
        }
        showChooser(getString(R.string.settings_language), rows)
    }

    private fun showThemePicker() {
        val themes = ThemeId.entries
        val current = PrefsStore.theme(this)
        val rows = themes.map { theme ->
            PanelDialog.Row(getString(themeRes(theme)), checked = theme == current) {
                PrefsStore.setTheme(this, theme)
                applyTheme()
                renderCounter()
                WidgetRenderer.renderAll(this)
            }
        }
        showChooser(getString(R.string.settings_theme), rows)
    }

    private fun showVisualPicker() {
        val visuals = VisualId.entries
        val current = PrefsStore.visual(this)
        val rows = visuals.map { visual ->
            PanelDialog.Row(getString(visualRes(visual)), checked = visual == current) {
                PrefsStore.setVisual(this, visual)
                renderCounter()
            }
        }
        showChooser(getString(R.string.settings_background), rows)
    }

    private fun showStepPicker() {
        val steps = StepId.entries
        val current = PrefsStore.step(this)
        val rows = steps.map { step ->
            PanelDialog.Row(getString(stepRes(step)), checked = step == current) {
                PrefsStore.setStep(this, step)
                renderCounter()
            }
        }
        showChooser(getString(R.string.settings_step), rows)
    }

    private fun confirmReset() {
        val rows = listOf(
            PanelDialog.Row(getString(R.string.settings_reset_date), accent = true) {
                ConfigStore.clearOverride(this)
                reloadFromStore()
                Toast.makeText(this, R.string.settings_reset_done, Toast.LENGTH_SHORT).show()
            },
        )
        PanelDialog.show(
            this,
            Palette.of(PrefsStore.theme(this)),
            getString(R.string.settings_reset_title),
            getString(R.string.settings_reset_message),
            rows,
            getString(R.string.cancel),
        )
    }

    private fun reloadFromStore() {
        config = ConfigStore.load(this) ?: config
        applyHeader()
        renderedKey = null
        renderCounter()
        WidgetRenderer.renderAll(this)
    }

    private fun formatRes(format: FormatId): Int = when (format) {
        FormatId.YEARS -> R.string.format_years
        FormatId.MONTHS -> R.string.format_months
        FormatId.WEEKS -> R.string.format_weeks
        FormatId.DAYS -> R.string.format_days
        FormatId.HOURS -> R.string.format_hours
        FormatId.MINUTES -> R.string.format_minutes
        FormatId.SECONDS -> R.string.format_seconds
        FormatId.YEARS_MONTHS -> R.string.format_years_months
        FormatId.MONTHS_WEEKS -> R.string.format_months_weeks
        FormatId.WEEKS_DAYS -> R.string.format_weeks_days
        FormatId.DAYS_HOURS -> R.string.format_days_hours
        FormatId.HOURS_MINUTES -> R.string.format_hours_minutes
        FormatId.MINUTES_SECONDS -> R.string.format_minutes_seconds
        FormatId.YEARS_TO_SECONDS -> R.string.format_years_to_seconds
        FormatId.MONTHS_TO_SECONDS -> R.string.format_months_to_seconds
        FormatId.WEEKS_TO_SECONDS -> R.string.format_weeks_to_seconds
        FormatId.DAYS_TO_SECONDS -> R.string.format_days_to_seconds
        FormatId.HOURS_TO_SECONDS -> R.string.format_hours_to_seconds
    }

    private fun languageRes(tag: String): Int = when (tag) {
        "ar" -> R.string.lang_ar
        "es" -> R.string.lang_es
        "de" -> R.string.lang_de
        "ja" -> R.string.lang_ja
        "zh" -> R.string.lang_zh
        else -> R.string.lang_en
    }

    private fun themeRes(theme: ThemeId): Int = when (theme) {
        ThemeId.MIDNIGHT -> R.string.theme_midnight
        ThemeId.AURORA -> R.string.theme_aurora
        ThemeId.SUNSET -> R.string.theme_sunset
        ThemeId.NORD -> R.string.theme_nord
        ThemeId.DAYLIGHT -> R.string.theme_daylight
        ThemeId.SAKURA -> R.string.theme_sakura
    }

    private fun visualRes(visual: VisualId): Int = when (visual) {
        VisualId.OFF -> R.string.visual_off
        VisualId.DOTS -> R.string.visual_dots
        VisualId.BARS -> R.string.visual_bars
        VisualId.RING -> R.string.visual_ring
        VisualId.SPARKLE -> R.string.visual_sparkle
        VisualId.WATER -> R.string.visual_water
    }

    private fun stepRes(step: StepId): Int = when (step) {
        StepId.SECOND -> R.string.step_second
        StepId.MINUTE -> R.string.step_minute
        StepId.HOUR -> R.string.step_hour
        StepId.DAY -> R.string.step_day
    }

    // -------------------------------------------------------------------- sync

    private fun loadConfig(force: Boolean = false) {
        if (isFetching && !force) return
        isFetching = true
        setStatus(getString(R.string.status_connecting))

        lifecycleScope.launch {
            val fetched = ConfigApi.fetch()
            isFetching = false

            if (fetched != null) {
                ConfigStore.saveRemote(this@MainActivity, fetched)
                reloadFromStore()
                setStatus(getString(R.string.status_live))
            } else {
                val cached = ConfigStore.load(this@MainActivity)
                setStatus(getString(if (cached != null) R.string.status_offline else R.string.status_empty))
            }
        }
    }

    private fun setStatus(text: String) {
        tvStatus.text = text
    }
}
