package com.seismic.countdown_app.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

/** Downloads the shared settings file from Firebase Hosting. */
object ConfigApi {

    const val URL = "https://countdownapp-d6db8.web.app/config.json"

    suspend fun fetch(url: String = URL): CountdownConfig? = withContext(Dispatchers.IO) {
        val connection = runCatching {
            (URL("$url?t=${System.currentTimeMillis()}").openConnection() as HttpURLConnection).apply {
                connectTimeout = 10_000
                readTimeout = 10_000
                requestMethod = "GET"
                useCaches = false
                setRequestProperty("Cache-Control", "no-cache")
            }
        }.getOrNull() ?: return@withContext null

        try {
            if (connection.responseCode !in 200..299) return@withContext null
            val body = connection.inputStream.bufferedReader().use { it.readText() }
            CountdownConfigParser.fromJson(body)
        } catch (_: Exception) {
            null
        } finally {
            connection.disconnect()
        }
    }
}
