package com.example.alarms

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.MainActivity
import com.example.R
import com.example.data.Birthday
import com.example.data.BirthdayUtils

object BirthdayAlarmScheduler {
    const val CHANNEL_ALARMS = "wishbook_birthday_alarms"
    const val CHANNEL_REMINDERS = "wishbook_gentle_reminders"

    const val EXTRA_BIRTHDAY_ID = "extra_birthday_id"
    const val EXTRA_PERSON_NAME = "extra_person_name"
    const val EXTRA_MONTH = "extra_month"
    const val EXTRA_DAY = "extra_day"
    const val EXTRA_DAYS_BEFORE = "extra_days_before"
    const val EXTRA_HOUR = "extra_hour"
    const val EXTRA_MINUTE = "extra_minute"
    const val EXTRA_SOUND_ENABLED = "extra_sound_enabled"
    const val EXTRA_NOTIFICATION_ID = "extra_notification_id"

    const val ACTION_SNOOZE = "com.example.wishbook.ACTION_SNOOZE_ALARM"

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(NotificationManager::class.java) ?: return

        val alarmSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        val alarmAttrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        val alarmChannel = NotificationChannel(
            CHANNEL_ALARMS,
            context.getString(R.string.notification_channel_alarms_name),
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            description = context.getString(R.string.notification_channel_alarms_desc)
            enableVibration(true)
            vibrationPattern = longArrayOf(0, 350, 180, 350, 180, 500)
            setSound(alarmSound, alarmAttrs)
        }

        val reminderChannel = NotificationChannel(
            CHANNEL_REMINDERS,
            context.getString(R.string.notification_channel_reminders_name),
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
            description = context.getString(R.string.notification_channel_reminders_desc)
            enableVibration(true)
        }

        manager.createNotificationChannel(alarmChannel)
        manager.createNotificationChannel(reminderChannel)
    }

    fun requestCodeFor(birthdayId: String, daysBefore: Int): Int =
        ("${birthdayId}_$daysBefore").hashCode() and 0x7FFFFFFF

    fun syncAllAlarms(context: Context, birthdays: List<Birthday>) {
        val appContext = context.applicationContext
        ensureChannels(appContext)

        val previous = AlarmPreferences.loadRecords(appContext)
        previous.forEach { cancelAlarm(appContext, it.birthdayId, it.daysBefore) }

        val activeRecords = birthdays
            .filter { it.alarmEnabled && it.id.isNotBlank() }
            .flatMap { birthday ->
                birthday.alarmDaysBefore.distinct().map { offset ->
                    CachedAlarmRecord(
                        birthdayId = birthday.id,
                        personName = birthday.name,
                        month = birthday.month.toInt(),
                        day = birthday.day.toInt(),
                        daysBefore = offset.toInt(),
                        hour = birthday.alarmHour.toInt(),
                        minute = birthday.alarmMinute.toInt(),
                        soundEnabled = birthday.alarmSoundEnabled,
                    )
                }
            }

        AlarmPreferences.saveRecords(appContext, activeRecords)
        activeRecords.forEach { scheduleRecord(appContext, it) }
    }

    fun cancelAllAlarms(context: Context) {
        val appContext = context.applicationContext
        AlarmPreferences.loadRecords(appContext).forEach {
            cancelAlarm(appContext, it.birthdayId, it.daysBefore)
        }
        AlarmPreferences.clearRecords(appContext)
    }

    fun rescheduleFromCache(context: Context) {
        val appContext = context.applicationContext
        ensureChannels(appContext)
        AlarmPreferences.loadRecords(appContext).forEach { record ->
            scheduleRecord(appContext, record)
        }
    }

    fun scheduleRecord(context: Context, record: CachedAlarmRecord) {
        val triggerAtMillis = BirthdayUtils.nextAlarmTriggerMillis(
            month = record.month,
            day = record.day,
            daysBefore = record.daysBefore,
            hour = record.hour,
            minute = record.minute,
        )
        scheduleTrigger(context, record, triggerAtMillis)
    }

    fun scheduleSnooze(context: Context, record: CachedAlarmRecord, delayMillis: Long = 3_600_000L) {
        scheduleTrigger(context, record, System.currentTimeMillis() + delayMillis)
    }

    private fun scheduleTrigger(context: Context, record: CachedAlarmRecord, triggerAtMillis: Long) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, BirthdayAlarmReceiver::class.java).apply {
            putExtra(EXTRA_BIRTHDAY_ID, record.birthdayId)
            putExtra(EXTRA_PERSON_NAME, record.personName)
            putExtra(EXTRA_MONTH, record.month)
            putExtra(EXTRA_DAY, record.day)
            putExtra(EXTRA_DAYS_BEFORE, record.daysBefore)
            putExtra(EXTRA_HOUR, record.hour)
            putExtra(EXTRA_MINUTE, record.minute)
            putExtra(EXTRA_SOUND_ENABLED, record.soundEnabled)
        }
        val reqCode = requestCodeFor(record.birthdayId, record.daysBefore)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            reqCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val canUseExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }

        try {
            if (canUseExact) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
            } else {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
            }
        } catch (_: SecurityException) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
        }
    }

    fun cancelAlarm(context: Context, birthdayId: String, daysBefore: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, BirthdayAlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCodeFor(birthdayId, daysBefore),
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
        ) ?: return
        alarmManager.cancel(pendingIntent)
        pendingIntent.cancel()
    }

    fun canScheduleExactAlarms(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return false
        return alarmManager.canScheduleExactAlarms()
    }

    fun hasNotificationPermission(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ActivityCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS,
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun showBirthdayNotification(
        context: Context,
        record: CachedAlarmRecord,
        isTest: Boolean = false,
    ) {
        ensureChannels(context)
        if (!hasNotificationPermission(context)) return

        val notifId = if (isTest) 9901 else requestCodeFor(record.birthdayId, record.daysBefore)
        val title = when {
            isTest -> "Wishbook Alarm Preview"
            record.daysBefore == 0 -> "Today is ${record.personName}'s Birthday!"
            record.daysBefore == 1 -> "${record.personName}'s birthday is tomorrow!"
            else -> "${record.personName}'s birthday is in ${record.daysBefore} days"
        }
        val body = when {
            isTest -> "Your birthday alarms and sound alerts are working smoothly!"
            record.daysBefore == 0 -> "Send your drafted birthday wish and grab their wrapped gift."
            record.daysBefore == 1 -> "Last chance to wrap gifts, pick up the cake, and polish your message."
            else -> "Open Wishbook to plan gifts, check your to-buy list, or start a note."
        }

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            if (!isTest) putExtra(EXTRA_BIRTHDAY_ID, record.birthdayId)
        }
        val openPendingIntent = PendingIntent.getActivity(
            context,
            notifId,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val snoozeIntent = Intent(context, BirthdayAlarmActionReceiver::class.java).apply {
            action = ACTION_SNOOZE
            putExtra(EXTRA_NOTIFICATION_ID, notifId)
            putExtra(EXTRA_BIRTHDAY_ID, record.birthdayId)
            putExtra(EXTRA_PERSON_NAME, record.personName)
            putExtra(EXTRA_MONTH, record.month)
            putExtra(EXTRA_DAY, record.day)
            putExtra(EXTRA_DAYS_BEFORE, record.daysBefore)
            putExtra(EXTRA_HOUR, record.hour)
            putExtra(EXTRA_MINUTE, record.minute)
            putExtra(EXTRA_SOUND_ENABLED, record.soundEnabled)
        }
        val snoozePendingIntent = PendingIntent.getBroadcast(
            context,
            notifId + 17,
            snoozeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val channelId = if (record.soundEnabled) CHANNEL_ALARMS else CHANNEL_REMINDERS
        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_notification_cake)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(if (record.soundEnabled) NotificationCompat.PRIORITY_HIGH else NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(if (record.soundEnabled) NotificationCompat.CATEGORY_ALARM else NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(openPendingIntent)
            .addAction(0, context.getString(R.string.notification_action_open), openPendingIntent)
            .apply {
                if (!isTest) {
                    addAction(0, context.getString(R.string.notification_action_snooze), snoozePendingIntent)
                }
            }
            .build()

        NotificationManagerCompat.from(context).notify(notifId, notification)
    }

    fun sendTestAlarmNotification(context: Context, soundEnabled: Boolean = true) {
        val sample = CachedAlarmRecord(
            birthdayId = "preview",
            personName = "Wishbook",
            month = BirthdayUtils.currentMonth(),
            day = BirthdayUtils.currentDay(),
            daysBefore = 0,
            hour = 9,
            minute = 0,
            soundEnabled = soundEnabled,
        )
        showBirthdayNotification(context, sample, isTest = true)
    }
}
