package com.example.alarms

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationManagerCompat

class BirthdayAlarmActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != BirthdayAlarmScheduler.ACTION_SNOOZE) return

        val notifId = intent.getIntExtra(BirthdayAlarmScheduler.EXTRA_NOTIFICATION_ID, -1)
        if (notifId != -1) {
            NotificationManagerCompat.from(context).cancel(notifId)
        }

        val birthdayId = intent.getStringExtra(BirthdayAlarmScheduler.EXTRA_BIRTHDAY_ID).orEmpty()
        val personName = intent.getStringExtra(BirthdayAlarmScheduler.EXTRA_PERSON_NAME).orEmpty()
        if (birthdayId.isBlank() || personName.isBlank()) return

        val record = CachedAlarmRecord(
            birthdayId = birthdayId,
            personName = personName,
            month = intent.getIntExtra(BirthdayAlarmScheduler.EXTRA_MONTH, 1),
            day = intent.getIntExtra(BirthdayAlarmScheduler.EXTRA_DAY, 1),
            daysBefore = intent.getIntExtra(BirthdayAlarmScheduler.EXTRA_DAYS_BEFORE, 0),
            hour = intent.getIntExtra(BirthdayAlarmScheduler.EXTRA_HOUR, 9),
            minute = intent.getIntExtra(BirthdayAlarmScheduler.EXTRA_MINUTE, 0),
            soundEnabled = intent.getBooleanExtra(BirthdayAlarmScheduler.EXTRA_SOUND_ENABLED, true),
        )
        BirthdayAlarmScheduler.scheduleSnooze(context, record, delayMillis = 3_600_000L)
    }
}
