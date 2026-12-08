package com.seismic.countdown_app.data

/** Settings shared by the app and the home-screen widget. */
data class CountdownConfig(
    val title: String,
    val subtitle: String,
    val targetMillis: Long,
    val startMillis: Long?,
    val updatedAtMillis: Long?,
)

/** Shown only when nothing has been downloaded yet. */
object DefaultConfig {
    val value: CountdownConfig
        get() = CountdownConfig(
            title = "العد التنازلي",
            subtitle = "الوقت المتبقي حتى الموعد",
            targetMillis = System.currentTimeMillis() + 30L * 24 * 60 * 60 * 1000,
            startMillis = null,
            updatedAtMillis = null,
        )
}
