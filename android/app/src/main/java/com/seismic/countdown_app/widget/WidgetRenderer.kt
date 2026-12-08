package com.seismic.countdown_app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.seismic.countdown_app.MainActivity
import com.seismic.countdown_app.R
import com.seismic.countdown_app.data.ConfigStore
import com.seismic.countdown_app.data.Palette
import com.seismic.countdown_app.data.PrefsStore
import com.seismic.countdown_app.util.Dates
import com.seismic.countdown_app.util.FormatText
import com.seismic.countdown_app.util.Formats
import com.seismic.countdown_app.util.Locales

/** Builds the home-screen widget views from the last known configuration. */
object WidgetRenderer {

    fun renderAll(context: Context) {
        val manager = AppWidgetManager.getInstance(context)
        val ids = manager.getAppWidgetIds(
            ComponentName(context, CountdownWidgetProvider::class.java),
        )
        if (ids.isEmpty()) return

        ids.forEach { id ->
            runCatching { manager.updateAppWidget(id, build(context)) }
        }
    }

    fun build(context: Context): RemoteViews {
        val tag = PrefsStore.locale(context)
        val localized = Locales.wrap(context, tag)
        val palette = Palette.of(PrefsStore.theme(context))

        val layout = if (Locales.isRtl(tag)) {
            R.layout.widget_countdown_rtl
        } else {
            R.layout.widget_countdown
        }
        val views = RemoteViews(context.packageName, layout)

        views.setInt(R.id.widgetRoot, "setBackgroundResource", palette.widgetBackground)
        views.setTextColor(R.id.widgetTitle, palette.muted)
        views.setTextColor(R.id.widgetDays, palette.text)
        views.setTextColor(R.id.widgetTime, palette.accent)
        views.setTextColor(R.id.widgetDate, palette.muted)
        views.setTextViewText(R.id.widgetTitle, localized.getString(R.string.widget_label))

        val config = ConfigStore.load(context)
        if (config == null) {
            views.setTextViewText(R.id.widgetDays, localized.getString(R.string.widget_placeholder))
            views.setTextViewText(R.id.widgetTime, localized.getString(R.string.widget_open_app))
            views.setTextViewText(R.id.widgetDate, localized.getString(R.string.widget_tap_hint))
        } else {
            val now = System.currentTimeMillis()
            val format = PrefsStore.viewFormat(context)

            if (config.targetMillis <= now) {
                views.setTextViewText(R.id.widgetDays, localized.getString(R.string.widget_done))
                views.setTextViewText(R.id.widgetTime, "")
            } else {
                val parts = Formats.trimLeadingZero(Formats.parts(config.targetMillis, now, format))
                views.setTextViewText(R.id.widgetDays, FormatText.describe(localized, parts))
                views.setTextViewText(
                    R.id.widgetTime,
                    FormatText.clock(localized, config.targetMillis, now),
                )
            }

            views.setTextViewText(R.id.widgetDate, Dates.full(config.targetMillis, tag))
        }

        views.setOnClickPendingIntent(R.id.widgetRoot, openAppIntent(context))
        return views
    }

    private fun openAppIntent(context: Context): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }
}
