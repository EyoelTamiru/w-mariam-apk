package com.wudase.mariam.data

import android.content.Context

data class ReminderConfig(
    val enabled: Boolean = false,
    val hour: Int = 6,
    val minute: Int = 0,
    val days: Set<Int> = setOf(0, 1, 2, 3, 4, 5, 6), // 0=Sunday..6=Saturday
    val partMode: String = "today",              // "today" (weekday prayer) or "daily" (zeweter)
    val lang: String = "am",
)

object ReminderPrefs {
    private const val NAME = "reminder_prefs"
    private fun ctx(c: Context) = c.getSharedPreferences(NAME, Context.MODE_PRIVATE)

    fun load(c: Context): ReminderConfig = ctx(c).run {
        ReminderConfig(
            enabled = getBoolean("enabled", false),
            hour = getInt("hour", 6),
            minute = getInt("minute", 0),
            days = getStringSet("days", null)?.mapNotNull { it.toIntOrNull() }?.toSet()
                ?: setOf(0, 1, 2, 3, 4, 5, 6),
            partMode = getString("partMode", "today") ?: "today",
            lang = getString("lang", "am") ?: "am",
        )
    }

    fun save(c: Context, cfg: ReminderConfig) = ctx(c).edit().apply {
        putBoolean("enabled", cfg.enabled)
        putInt("hour", cfg.hour)
        putInt("minute", cfg.minute)
        putStringSet("days", cfg.days.map { it.toString() }.toSet())
        putString("partMode", cfg.partMode)
        putString("lang", cfg.lang)
    }.apply()

    fun setLang(c: Context, lang: String) = ctx(c).edit().putString("lang", lang).apply()
}
