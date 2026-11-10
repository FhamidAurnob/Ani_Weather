package com.example.wuwaweather.prayer

/**
 * When the mosque calls the Adhan, relative to the start of the prayer time (waqt).
 * Either "N minutes after waqt starts" or a fixed clock time (many mosques use a fixed Dhuhr time).
 */
data class AdhanRule(val fixed: Boolean, val minutes: Int) {
    fun encode() = (if (fixed) "f" else "o") + minutes

    companion object {
        fun decode(s: String): AdhanRule? = when {
            s.startsWith("f") -> s.drop(1).toIntOrNull()?.let { AdhanRule(true, it) }
            s.startsWith("o") -> s.drop(1).toIntOrNull()?.let { AdhanRule(false, it) }
            else -> null
        }
    }
}

object AdhanTimes {
    /** Typical Dhaka mosque timings; the user adjusts these to match their own mosque. */
    val DEFAULTS: Map<Prayer, AdhanRule> = mapOf(
        Prayer.FAJR to AdhanRule(false, 15),
        Prayer.DHUHR to AdhanRule(true, 13 * 60),      // 1:00 PM
        Prayer.ASR to AdhanRule(false, 15),
        Prayer.MAGHRIB to AdhanRule(false, 0),
        Prayer.ISHA to AdhanRule(false, 30),
    )

    fun encode(rules: Map<Prayer, AdhanRule>) = rules.entries.joinToString(",") { "${it.key.name}:${it.value.encode()}" }

    fun decode(s: String?): Map<Prayer, AdhanRule> {
        if (s.isNullOrBlank()) return DEFAULTS
        val parsed = s.split(',').mapNotNull { part ->
            val (k, v) = part.split(':').takeIf { it.size == 2 } ?: return@mapNotNull null
            val p = runCatching { Prayer.valueOf(k) }.getOrNull() ?: return@mapNotNull null
            AdhanRule.decode(v)?.let { p to it }
        }.toMap()
        return DEFAULTS + parsed
    }

    /**
     * Mosque Adhan time for [p] on [day] (epoch millis). Never earlier than the waqt start.
     * Sunrise isn't a prayer, so it's returned unchanged.
     */
    fun adhanTime(day: PrayerDay, p: Prayer, rules: Map<Prayer, AdhanRule>, tzOffsetSeconds: Int): Long {
        val start = day[p]
        val rule = rules[p] ?: return start
        if (p == Prayer.SUNRISE) return start
        val t = if (rule.fixed) {
            val midnight = day.date.toEpochDay() * 86_400_000L - tzOffsetSeconds * 1000L
            midnight + rule.minutes * 60_000L
        } else {
            start + rule.minutes * 60_000L
        }
        return maxOf(t, start)
    }

    /** Time to show/alert for [p], following the user's "Waqt start / Mosque Adhan" choice. */
    fun displayTime(day: PrayerDay, p: Prayer, useAdhan: Boolean, rules: Map<Prayer, AdhanRule>, tzOffsetSeconds: Int): Long =
        if (useAdhan) adhanTime(day, p, rules, tzOffsetSeconds) else day[p]
}
