package com.seismic.countdown_app.widget

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.seismic.countdown_app.data.ConfigApi
import com.seismic.countdown_app.data.ConfigStore

/** Pulls the latest target date from Firebase Hosting and repaints the widget. */
class RefreshWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val context = applicationContext

        ConfigApi.fetch()?.let { config ->
            ConfigStore.saveRemote(context, config)
        }

        WidgetRenderer.renderAll(context)
        return Result.success()
    }
}
