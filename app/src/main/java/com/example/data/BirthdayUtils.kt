package com.example.data

import java.text.DateFormatSymbols
import java.text.NumberFormat
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.TimeUnit

data class ScheduledAlarmPreview(
    val birthdayId: String,
    val personName: String,
    val accentTheme: AccentTheme,
    val offsetDays: Int,
    val triggerTimeMillis: Long,
    val soundEnabled: Boolean,
)

object BirthdayUtils {

    private val monthNames = DateFormatSymbols(Locale.getDefault()).months
    private val shortMonthNames = DateFormatSymbols(Locale.getDefault()).shortMonths

    fun monthName(month: Int): String =
        monthNames.getOrNull((month - 1).coerceIn(0, 11)).orEmpty()

    fun shortMonthName(month: Int): String =
        shortMonthNames.getOrNull((month - 1).coerceIn(0, 11)).orEmpty()

    fun formatMonthDay(month: Int, day: Int): String =
        "${shortMonthName(month)} $day"

    fun formatFullDate(month: Int, day: Int, birthYear: Long?): String {
        val base = "${monthName(month)} $day"
        return if (birthYear != null) "$base, $birthYear" else base
    }

    fun formatTime(hour: Int, minute: Int): String {
        val period = if (hour < 12) "AM" else "PM"
        val displayHour = when {
            hour == 0 -> 12
            hour > 12 -> hour - 12
            else -> hour
        }
        return String.format(Locale.getDefault(), "%d:%02d %s", displayHour, minute, period)
    }

    fun formatPrice(amount: Double): String {
        val formatter = NumberFormat.getCurrencyInstance(Locale.getDefault())
        return formatter.format(amount)
    }

    fun offsetLabel(daysBefore: Int): String = when (daysBefore) {
        0 -> "Day of"
        1 -> "1 day before"
        3 -> "3 days before"
        7 -> "1 week before"
        14 -> "2 weeks before"
        30 -> "1 month before"
        else -> "$daysBefore days before"
    }

    fun shortOffsetLabel(daysBefore: Int): String = when (daysBefore) {
        0 -> "Day of"
        1 -> "1d"
        3 -> "3d"
        7 -> "1w"
        14 -> "2w"
        30 -> "1m"
        else -> "${daysBefore}d"
    }

    fun daysInMonth(month: Int, year: Int = currentYear()): Int {
        val cal = Calendar.getInstance()
        cal.set(Calendar.YEAR, year)
        cal.set(Calendar.DAY_OF_MONTH, 1)
        cal.set(Calendar.MONTH, (month - 1).coerceIn(0, 11))
        return cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    }

    fun firstDayOfWeekOffset(month: Int, year: Int = currentYear()): Int {
        val cal = Calendar.getInstance()
        cal.set(Calendar.YEAR, year)
        cal.set(Calendar.MONTH, (month - 1).coerceIn(0, 11))
        cal.set(Calendar.DAY_OF_MONTH, 1)
        return cal.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY
    }

    fun currentYear(): Int = Calendar.getInstance().get(Calendar.YEAR)

    fun currentMonth(): Int = Calendar.getInstance().get(Calendar.MONTH) + 1

    fun currentDay(): Int = Calendar.getInstance().get(Calendar.DAY_OF_MONTH)

    private fun startOfToday(): Calendar = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }

    fun nextBirthdayCalendar(month: Int, day: Int, now: Calendar = startOfToday()): Calendar {
        val safeMonth = (month - 1).coerceIn(0, 11)
        val candidate = Calendar.getInstance().apply {
            clear()
            set(Calendar.YEAR, now.get(Calendar.YEAR))
            set(Calendar.MONTH, safeMonth)
            val maxDay = getActualMaximum(Calendar.DAY_OF_MONTH)
            set(Calendar.DAY_OF_MONTH, day.coerceIn(1, maxDay))
        }
        val today = Calendar.getInstance().apply {
            clear()
            set(Calendar.YEAR, now.get(Calendar.YEAR))
            set(Calendar.MONTH, now.get(Calendar.MONTH))
            set(Calendar.DAY_OF_MONTH, now.get(Calendar.DAY_OF_MONTH))
        }
        if (candidate.before(today)) {
            candidate.set(Calendar.YEAR, now.get(Calendar.YEAR) + 1)
            candidate.set(Calendar.MONTH, safeMonth)
            val maxDay = candidate.getActualMaximum(Calendar.DAY_OF_MONTH)
            candidate.set(Calendar.DAY_OF_MONTH, day.coerceIn(1, maxDay))
        }
        return candidate
    }

    fun daysUntil(month: Int, day: Int): Int {
        val today = startOfToday()
        val next = nextBirthdayCalendar(month, day, today)
        val diffMillis = next.timeInMillis - today.timeInMillis
        return TimeUnit.MILLISECONDS.toDays(diffMillis).toInt().coerceAtLeast(0)
    }

    fun countdownHeadline(days: Int): String = when (days) {
        0 -> "Today!"
        1 -> "Tomorrow"
        else -> "In $days days"
    }

    fun turningAge(month: Int, day: Int, birthYear: Long?): Int? {
        if (birthYear == null || birthYear < 1900L) return null
        val next = nextBirthdayCalendar(month, day)
        val age = next.get(Calendar.YEAR) - birthYear.toInt()
        return if (age > 0) age else null
    }

    fun nextAlarmTriggerMillis(
        month: Int,
        day: Int,
        daysBefore: Int,
        hour: Int,
        minute: Int,
        nowMillis: Long = System.currentTimeMillis(),
    ): Long {
        val now = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val baseYear = now.get(Calendar.YEAR)
        for (yearOffset in 0..2) {
            val year = baseYear + yearOffset
            val target = Calendar.getInstance().apply {
                clear()
                set(Calendar.YEAR, year)
                set(Calendar.MONTH, (month - 1).coerceIn(0, 11))
                val maxDay = getActualMaximum(Calendar.DAY_OF_MONTH)
                set(Calendar.DAY_OF_MONTH, day.coerceIn(1, maxDay))
                add(Calendar.DAY_OF_YEAR, -daysBefore)
                set(Calendar.HOUR_OF_DAY, hour.coerceIn(0, 23))
                set(Calendar.MINUTE, minute.coerceIn(0, 59))
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            if (target.timeInMillis > nowMillis + 5_000L) {
                return target.timeInMillis
            }
        }
        return nowMillis + TimeUnit.DAYS.toMillis(365)
    }

    fun formatAlarmDateTime(triggerMillis: Long): String {
        val cal = Calendar.getInstance().apply { timeInMillis = triggerMillis }
        val month = shortMonthName(cal.get(Calendar.MONTH) + 1)
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val year = cal.get(Calendar.YEAR)
        val time = formatTime(cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE))
        val suffix = if (year != currentYear()) " $year" else ""
        return "$month $day$suffix · $time"
    }

    fun upcomingAlarms(birthdays: List<Birthday>): List<ScheduledAlarmPreview> {
        val now = System.currentTimeMillis()
        return birthdays
            .filter { it.alarmEnabled && it.alarmDaysBefore.isNotEmpty() }
            .flatMap { birthday ->
                birthday.alarmDaysBefore.distinct().map { offset ->
                    ScheduledAlarmPreview(
                        birthdayId = birthday.id,
                        personName = birthday.name,
                        accentTheme = birthday.accentThemeEnum,
                        offsetDays = offset.toInt(),
                        triggerTimeMillis = nextAlarmTriggerMillis(
                            month = birthday.month.toInt(),
                            day = birthday.day.toInt(),
                            daysBefore = offset.toInt(),
                            hour = birthday.alarmHour.toInt(),
                            minute = birthday.alarmMinute.toInt(),
                            nowMillis = now,
                        ),
                        soundEnabled = birthday.alarmSoundEnabled,
                    )
                }
            }
            .sortedBy { it.triggerTimeMillis }
    }

    fun zodiacSign(month: Int, day: Int): String = when (month) {
        1 -> if (day < 20) "Capricorn" else "Aquarius"
        2 -> if (day < 19) "Aquarius" else "Pisces"
        3 -> if (day < 21) "Pisces" else "Aries"
        4 -> if (day < 20) "Aries" else "Taurus"
        5 -> if (day < 21) "Taurus" else "Gemini"
        6 -> if (day < 21) "Gemini" else "Cancer"
        7 -> if (day < 23) "Cancer" else "Leo"
        8 -> if (day < 23) "Leo" else "Virgo"
        9 -> if (day < 23) "Virgo" else "Libra"
        10 -> if (day < 23) "Libra" else "Scorpio"
        11 -> if (day < 22) "Scorpio" else "Sagittarius"
        else -> if (day < 22) "Sagittarius" else "Capricorn"
    }

    fun birthstone(month: Int): String = when (month) {
        1 -> "Garnet"
        2 -> "Amethyst"
        3 -> "Aquamarine"
        4 -> "Diamond"
        5 -> "Emerald"
        6 -> "Pearl"
        7 -> "Ruby"
        8 -> "Peridot"
        9 -> "Sapphire"
        10 -> "Opal"
        11 -> "Topaz"
        else -> "Turquoise"
    }

    fun initials(name: String): String {
        val parts = name.trim().split("\\s+".toRegex()).filter { it.isNotEmpty() }
        return when {
            parts.isEmpty() -> "?"
            parts.size == 1 -> parts[0].take(2).uppercase(Locale.getDefault())
            else -> "${parts[0].first()}${parts[1].first()}".uppercase(Locale.getDefault())
        }
    }
}
