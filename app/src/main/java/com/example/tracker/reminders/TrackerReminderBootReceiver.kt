package com.example.tracker.reminders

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
 * Dedicated system-broadcast receiver for rescheduling enabled "محاسبتي اليومية" reminders
 * after device reboot, manual date/time change, timezone change, or app package update.
 * Only accepts Android system-protected broadcast actions.
 */
class TrackerReminderBootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        if (action !in ALLOWED_SYSTEM_ACTIONS) return

        val appContext = context.applicationContext
        val container = (appContext as? ZikriApplication)?.appContainer
            ?: AppContainer(appContext)
        val scheduler = TrackerReminderScheduler(appContext)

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

    companion object {
        private val ALLOWED_SYSTEM_ACTIONS = setOf(
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_MY_PACKAGE_REPLACED
        )
    }
}
