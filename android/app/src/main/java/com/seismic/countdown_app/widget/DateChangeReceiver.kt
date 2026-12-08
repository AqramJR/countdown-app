package com.seismic.countdown_app.widget

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/** A new day (or a clock/timezone change) alters the day count. */
class DateChangeReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        val relevant = action == Intent.ACTION_DATE_CHANGED ||
            action == Intent.ACTION_TIME_CHANGED ||
            action == Intent.ACTION_TIMEZONE_CHANGED
        if (!relevant) return

        WidgetRenderer.renderAll(context)
        WidgetScheduler.requestImmediateRefresh(context)
    }
}
