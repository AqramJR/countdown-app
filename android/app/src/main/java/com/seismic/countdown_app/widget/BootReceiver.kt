package com.seismic.countdown_app.widget

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/** Restores the widget schedule after a reboot or an app update. */
class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        if (action != Intent.ACTION_BOOT_COMPLETED && action != Intent.ACTION_MY_PACKAGE_REPLACED) {
            return
        }

        WidgetScheduler.ensurePeriodic(context)
        WidgetScheduler.requestImmediateRefresh(context)
        WidgetRenderer.renderAll(context)
    }
}
