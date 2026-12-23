package com.example.alarms

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class BirthdayAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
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

        BirthdayAlarmScheduler.showBirthdayNotification(context, record)
        // Automatically schedule next year's recurrence
        BirthdayAlarmScheduler.scheduleRecord(context, record)
    }
}
