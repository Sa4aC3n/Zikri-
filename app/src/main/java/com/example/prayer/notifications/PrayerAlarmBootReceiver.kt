package com.example.prayer.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.core.AppContainer
import com.example.core.ZikriApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * System-protected BroadcastReceiver that recalculates and reschedules all enabled prayer
 * notifications upon device boot, date/time/DST/timezone change, app update, or exact alarm
 * permission grant/revocation.
 */
class PrayerAlarmBootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        if (action !in ALLOWED_SYSTEM_ACTIONS) return

        val appContext = context.applicationContext
        val container = (appContext as? ZikriApplication)?.appContainer
            ?: AppContainer(appContext)
        val scheduler = container.prayerNotificationScheduler

        val pendingResult = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val settings = container.prayerRepository.getSettings()
                val configs = container.prayerNotificationRepository.getAllConfigs()
                val sunnahSettings = container.sunnahReminderRepository.getSettings()
                val fastingSettings = container.fastingRepository.getSettings()
                scheduler.syncAllPrayerAlarms(settings, configs)
                scheduler.syncAllSunnahAlarms(settings, sunnahSettings)
                container.fastingReminderScheduler.syncFastingReminders(fastingSettings, settings)
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        // Equivalent to AlarmManager.ACTION_SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED (API 31+)
        const val ACTION_EXACT_ALARM_STATE_CHANGED =
            "android.app.action.SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED"

        private val ALLOWED_SYSTEM_ACTIONS = setOf(
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_DATE_CHANGED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            ACTION_EXACT_ALARM_STATE_CHANGED
        )
    }
}
