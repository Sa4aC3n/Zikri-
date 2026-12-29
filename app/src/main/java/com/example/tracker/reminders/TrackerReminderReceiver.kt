package com.example.tracker.reminders

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.core.AppContainer
import com.example.core.ZikriApplication
import com.example.core.notifications.SmartNotificationSoundEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Handles firing and rescheduling of "محاسبتي اليومية" optional reminders.
 * Reschedules automatically on boot, clock/date changes, timezone changes, and app updates.
 */
class TrackerReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        val appContext = context.applicationContext
        val container = (appContext as? ZikriApplication)?.appContainer
            ?: AppContainer(appContext)
        val scheduler = TrackerReminderScheduler(appContext)

        when (action) {
            TrackerReminderScheduler.ACTION_FIRE_TRACKER_REMINDER -> {
                val type = TrackerReminderType.fromName(
                    intent.getStringExtra(TrackerReminderScheduler.EXTRA_REMINDER_TYPE)
                ) ?: return
                val boundToneId = intent.getStringExtra(SmartNotificationSoundEngine.EXTRA_NOTIFICATION_TONE_ID)
                val pendingResult = goAsync()
                CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                    try {
                        val settings = container.trackerRepository.getSettings()
                        if (type.isEnabledIn(settings)) {
                            scheduler.deliverScheduledReminder(type, scheduledToneId = boundToneId)
                            scheduler.scheduleNextDayForType(type, type.timeIn(settings))
                        } else {
                            scheduler.cancelReminder(type)
                        }
                    } finally {
                        pendingResult.finish()
                    }
                }
            }

            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_MY_PACKAGE_REPLACED -> {
                val pendingResult = goAsync()
                CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                    try {
                        val settings = container.trackerRepository.getSettings()
                        scheduler.syncAllReminders(settings)
                    } finally {
                        pendingResult.finish()
                    }
                }
            }
        }
    }
}
