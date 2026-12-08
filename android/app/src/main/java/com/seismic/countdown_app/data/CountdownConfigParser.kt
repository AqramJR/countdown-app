package com.seismic.countdown_app.data

import org.json.JSONObject

/**
 * Reads the `config.json` file published on Firebase Hosting. Dates may be
 * ISO-8601 strings ("2027-01-01T00:00:00+02:00") or milliseconds.
 */
object CountdownConfigParser {

    fun fromJson(raw: String): CountdownConfig? {
        val json = runCatching { JSONObject(raw) }.getOrNull() ?: return null
        val target = toMillis(json.opt("targetDate")) ?: toMillis(json.opt("target")) ?: return null

        val title = json.optString("title").trim()
        val subtitle = json.optString("subtitle").trim()

        return CountdownConfig(
            title = title.ifEmpty { DefaultConfig.value.title },
            subtitle = subtitle,
            targetMillis = target,
            startMillis = toMillis(json.opt("startDate")),
            updatedAtMillis = toMillis(json.opt("updatedAt")),
        )
    }

    private fun toMillis(value: Any?): Long? = when (value) {
        null, JSONObject.NULL -> null
        is Number -> value.toLong()
        is String -> parseIso8601(value.trim())
        else -> null
    }

    private fun parseIso8601(raw: String): Long? {
        if (raw.isEmpty()) return null
        runCatching { return java.time.Instant.parse(raw).toEpochMilli() }
        runCatching { return java.time.OffsetDateTime.parse(raw).toInstant().toEpochMilli() }
        runCatching {
            return java.time.LocalDateTime.parse(raw)
                .atZone(java.time.ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli()
        }
        return null
    }
}
