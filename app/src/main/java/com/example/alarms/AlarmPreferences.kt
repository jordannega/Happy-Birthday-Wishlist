package com.example.alarms

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class CachedAlarmRecord(
    val birthdayId: String,
    val personName: String,
    val month: Int,
    val day: Int,
    val daysBefore: Int,
    val hour: Int,
    val minute: Int,
    val soundEnabled: Boolean,
)

data class DefaultAlarmSettings(
    val hour: Int = 9,
    val minute: Int = 0,
    val offsets: List<Long> = listOf(0L, 1L, 7L),
    val soundEnabled: Boolean = true,
)

object AlarmPreferences {
    private const val PREFS_NAME = "wishbook_alarm_prefs"
    private const val KEY_RECORDS = "scheduled_alarm_records"
    private const val KEY_DEFAULT_HOUR = "default_hour"
    private const val KEY_DEFAULT_MINUTE = "default_minute"
    private const val KEY_DEFAULT_OFFSETS = "default_offsets"
    private const val KEY_DEFAULT_SOUND = "default_sound"
    private const val KEY_THEME_STYLE = "theme_style"

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun saveRecords(context: Context, records: List<CachedAlarmRecord>) {
        val array = JSONArray()
        records.forEach { record ->
            array.put(
                JSONObject().apply {
                    put("birthdayId", record.birthdayId)
                    put("personName", record.personName)
                    put("month", record.month)
                    put("day", record.day)
                    put("daysBefore", record.daysBefore)
                    put("hour", record.hour)
                    put("minute", record.minute)
                    put("soundEnabled", record.soundEnabled)
                }
            )
        }
        prefs(context).edit().putString(KEY_RECORDS, array.toString()).apply()
    }

    fun loadRecords(context: Context): List<CachedAlarmRecord> {
        val raw = prefs(context).getString(KEY_RECORDS, null) ?: return emptyList()
        return try {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    add(
                        CachedAlarmRecord(
                            birthdayId = obj.optString("birthdayId"),
                            personName = obj.optString("personName"),
                            month = obj.optInt("month", 1),
                            day = obj.optInt("day", 1),
                            daysBefore = obj.optInt("daysBefore", 0),
                            hour = obj.optInt("hour", 9),
                            minute = obj.optInt("minute", 0),
                            soundEnabled = obj.optBoolean("soundEnabled", true),
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun clearRecords(context: Context) {
        prefs(context).edit().remove(KEY_RECORDS).apply()
    }

    fun saveDefaults(context: Context, settings: DefaultAlarmSettings) {
        prefs(context).edit()
            .putInt(KEY_DEFAULT_HOUR, settings.hour.coerceIn(0, 23))
            .putInt(KEY_DEFAULT_MINUTE, settings.minute.coerceIn(0, 59))
            .putString(KEY_DEFAULT_OFFSETS, settings.offsets.joinToString(","))
            .putBoolean(KEY_DEFAULT_SOUND, settings.soundEnabled)
            .apply()
    }

    fun loadDefaults(context: Context): DefaultAlarmSettings {
        val p = prefs(context)
        val rawOffsets = p.getString(KEY_DEFAULT_OFFSETS, "0,1,7").orEmpty()
        val parsed = rawOffsets.split(",")
            .mapNotNull { it.trim().toLongOrNull() }
            .ifEmpty { listOf(0L, 1L, 7L) }
        return DefaultAlarmSettings(
            hour = p.getInt(KEY_DEFAULT_HOUR, 9),
            minute = p.getInt(KEY_DEFAULT_MINUTE, 0),
            offsets = parsed,
            soundEnabled = p.getBoolean(KEY_DEFAULT_SOUND, true),
        )
    }

    fun saveThemeStyle(context: Context, styleKey: String) {
        prefs(context).edit().putString(KEY_THEME_STYLE, styleKey).apply()
    }

    fun loadThemeStyle(context: Context): String =
        prefs(context).getString(KEY_THEME_STYLE, "NEUTRAL") ?: "NEUTRAL"
}
