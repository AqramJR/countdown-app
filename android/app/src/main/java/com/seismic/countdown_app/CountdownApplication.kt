package com.seismic.countdown_app

import android.app.Application
import com.seismic.countdown_app.widget.WidgetScheduler

class CountdownApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        WidgetScheduler.ensurePeriodic(this)
    }
}
