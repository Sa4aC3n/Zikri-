package com.example.tracker.reminders

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.core.notifications.DhikrNotificationSoundCatalog
import com.example.core.notifications.DhikrNotificationTone
import com.example.core.notifications.SmartNotificationSoundEngine
import com.example.tracker.domain.TrackerCalendarHelper
import com.example.tracker.domain.TrackerSettings
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZonedDateTime

/**
 * Offline local scheduler & notification dispatcher for "محاسبتي اليومية" optional reminders.
 * - Strictly isolated from Prayer Times notifications (own channel & request codes 5101..5105).
 * - Cancels prior PendingIntents before rescheduling so stale/duplicate alarms never accumulate.
 * - Deduplicates daily deliveries by (reminderType + ISO date) to prevent annoying repeat alerts.
 * - Gracefully respects Android 13+ POST_NOTIFICATIONS and Android 12+ exact alarm policies.
 * - Never includes private charity amounts or judgmental wording in any notification.
 */
class TrackerReminderScheduler(
    private val context: Context
) {
    private val appContext: Context = context.applicationContext
    private val dedupPrefs by lazy {
        appContext.getSharedPreferences(DEDUP_PREFS_NAME, Context.MODE_PRIVATE)
    }

    fun ensureNotificationChannel(
        tone: DhikrNotificationTone = DhikrNotificationSoundCatalog.getSelectedTone(appContext)
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = appContext.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                ?: return
            runCatching { manager.deleteNotificationChannel(CHANNEL_ID) }
            SmartNotificationSoundEngine.ensureChannelGroup(appContext)
            val channelId = channelIdFor(tone)
            val existing = manager.getNotificationChannel(channelId)
            if (existing == null) {
                val channel = NotificationChannel(
                    channelId,
                    "تذكيرات محاسبتي اليومية • ${tone.titleAr}",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    group = SmartNotificationSoundEngine.CHANNEL_GROUP_ID
                    description = "تذكيرات اختيارية ولطيفة لمتابعة سجل محاسبتي اليومية بنغمة الذكر الصوتي."
                    enableVibration(true)
                    setSound(
                        DhikrNotificationSoundCatalog.soundUriFor(appContext, tone),
                        DhikrNotificationSoundCatalog.notificationAudioAttributes()
                    )
                }
                manager.createNotificationChannel(channel)
            }
            if (manager.getNotificationChannel(CHANNEL_TRACKER_SILENT) == null) {
                val silentChannel = NotificationChannel(
                    CHANNEL_TRACKER_SILENT,
                    "تذكيرات محاسبتي اليومية (صامت)",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    group = SmartNotificationSoundEngine.CHANNEL_GROUP_ID
                    description = "تذكيرات مرئية صامتة لمتابعة محاسبتي اليومية دون صوت."
                    enableVibration(false)
                    setSound(null, null)
                }
                manager.createNotificationChannel(silentChannel)
            }
        }
    }

    fun hasNotificationPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                appContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun canUseExactAlarms(): Boolean {
        val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
            ?: return false
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }
    }

    /**
     * Synchronizes all 5 independent tracker reminders with AlarmManager.
     * Cancels every stale alarm first, then schedules only enabled reminders.
     */
    fun syncAllReminders(
        settings: TrackerSettings,
        now: ZonedDateTime = ZonedDateTime.now()
    ): ReminderSyncResult {
        ensureNotificationChannel()
        var scheduledCount = 0
        var cancelledCount = 0
        val exactAllowed = canUseExactAlarms()

        TrackerReminderType.entries.forEach { type ->
            cancelReminder(type)
            if (type.isEnabledIn(settings)) {
                val triggerAtMillis = computeNextTriggerMillis(
                    timeHHmm = type.timeIn(settings),
                    now = now
                )
                scheduleSingleReminder(type, triggerAtMillis, exactAllowed)
                scheduledCount++
            } else {
                cancelledCount++
            }
        }

        return ReminderSyncResult(
            scheduledCount = scheduledCount,
            cancelledCount = cancelledCount,
            usedExactAlarms = exactAllowed,
            hasNotificationPermission = hasNotificationPermission()
        )
    }

    fun cancelReminder(type: TrackerReminderType) {
        val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val existingIntent = buildAlarmPendingIntent(type, PendingIntent.FLAG_NO_CREATE)
        if (existingIntent != null) {
            alarmManager.cancel(existingIntent)
            existingIntent.cancel()
        }
    }

    fun cancelAllReminders() {
        TrackerReminderType.entries.forEach { cancelReminder(it) }
    }

    fun scheduleNextDayForType(
        type: TrackerReminderType,
        timeHHmm: String,
        now: ZonedDateTime = ZonedDateTime.now()
    ) {
        cancelReminder(type)
        val nextTrigger = computeNextTriggerMillis(
            timeHHmm = timeHHmm,
            now = now.plusMinutes(1)
        )
        scheduleSingleReminder(type, nextTrigger, canUseExactAlarms())
    }

    private fun scheduleSingleReminder(
        type: TrackerReminderType,
        triggerAtMillis: Long,
        useExact: Boolean
    ) {
        val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val boundTone = SmartNotificationSoundEngine.selectNextTone(
            context = appContext,
            channelIdBuilder = ::channelIdFor
        )
        ensureNotificationChannel(boundTone)
        val pendingIntent = buildAlarmPendingIntent(
            type = type,
            flags = PendingIntent.FLAG_UPDATE_CURRENT,
            boundToneId = boundTone.id
        ) ?: return

        try {
            if (useExact) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            } else {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            }
        } catch (_: SecurityException) {
            // Safe fallback if exact alarm permission was revoked between check and schedule
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
        }
    }

    /**
     * Checks whether this reminder type has already been delivered on [date].
     */
    fun hasDeliveredOnDate(type: TrackerReminderType, date: LocalDate = LocalDate.now()): Boolean {
        val key = dedupKey(type)
        val lastDate = dedupPrefs.getString(key, null)
        return lastDate == TrackerCalendarHelper.formatDateKey(date)
    }

    fun markDeliveredOnDate(type: TrackerReminderType, date: LocalDate = LocalDate.now()) {
        dedupPrefs.edit()
            .putString(dedupKey(type), TrackerCalendarHelper.formatDateKey(date))
            .apply()
    }

    fun clearDeliveryHistory() {
        dedupPrefs.edit().clear().apply()
    }

    /**
     * Dispatches a scheduled reminder notification with strict per-day deduplication.
     * Returns true ONLY if the notification was actually posted.
     */
    fun deliverScheduledReminder(
        type: TrackerReminderType,
        today: LocalDate = LocalDate.now(),
        scheduledToneId: String? = null
    ): Boolean {
        if (!hasNotificationPermission()) return false
        if (hasDeliveredOnDate(type, today)) return false

        val activeTone = SmartNotificationSoundEngine.resolveBoundOrSelectNext(
            context = appContext,
            boundToneId = scheduledToneId,
            channelIdBuilder = ::channelIdFor
        )
        ensureNotificationChannel(activeTone)
        val posted = postNotification(
            notificationId = type.notificationId,
            title = type.notificationTitleAr,
            body = type.notificationBodyAr,
            activeTone = activeTone
        )
        if (posted) {
            markDeliveredOnDate(type, today)
        }
        return posted
    }

    /**
     * Sends an immediate test notification (distinct ID 5199, does not alter daily deduplication).
     * Picks next tone via Smart Shuffle Engine so repeated tests play distinct tones.
     */
    fun sendTestNotification(type: TrackerReminderType = TrackerReminderType.DAILY_REVIEW): Boolean {
        if (!hasNotificationPermission()) return false
        val activeTone = SmartNotificationSoundEngine.selectNextTone(
            context = appContext,
            channelIdBuilder = ::channelIdFor
        )
        ensureNotificationChannel(activeTone)
        return postNotification(
            notificationId = TEST_NOTIFICATION_ID,
            title = "${type.notificationTitleAr} (تجربة)",
            body = type.notificationBodyAr,
            activeTone = activeTone
        )
    }

    private fun postNotification(
        notificationId: Int,
        title: String,
        body: String,
        activeTone: DhikrNotificationTone = DhikrNotificationSoundCatalog.getSelectedTone(appContext)
    ): Boolean {
        if (!hasNotificationPermission()) return false
        val openTrackerIntent = Intent(appContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_NAVIGATE_ROUTE, ROUTE_WORSHIP_TRACKER)
        }
        val contentIntent = PendingIntent.getActivity(
            appContext,
            notificationId,
            openTrackerIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val soundEnabled = SmartNotificationSoundEngine.getSettings(appContext).soundEnabled
        val channelId = if (soundEnabled) channelIdFor(activeTone) else CHANNEL_TRACKER_SILENT
        val builder = NotificationCompat.Builder(appContext, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setSilent(!soundEnabled)
            .setAutoCancel(true)
            .setContentIntent(contentIntent)

        if (soundEnabled) {
            builder.setSound(DhikrNotificationSoundCatalog.soundUriFor(appContext, activeTone))
        }

        val notification = builder.build()

        return try {
            NotificationManagerCompat.from(appContext).notify(notificationId, notification)
            true
        } catch (_: SecurityException) {
            false
        }
    }

    fun buildAlarmPendingIntent(
        type: TrackerReminderType,
        flags: Int,
        boundToneId: String? = null
    ): PendingIntent? {
        val intent = Intent(appContext, TrackerReminderReceiver::class.java).apply {
            action = ACTION_FIRE_TRACKER_REMINDER
            putExtra(EXTRA_REMINDER_TYPE, type.name)
            if (!boundToneId.isNullOrBlank()) {
                putExtra(SmartNotificationSoundEngine.EXTRA_NOTIFICATION_TONE_ID, boundToneId)
            }
        }
        return PendingIntent.getBroadcast(
            appContext,
            type.requestCode,
            intent,
            flags or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun dedupKey(type: TrackerReminderType): String = "last_delivered_${type.name}"

    companion object {
        const val CHANNEL_ID = "zikri_tracker_reminders_v1"
        const val CHANNEL_TRACKER_SILENT = "zikri_tracker_reminders_silent_v2"

        fun channelIdFor(tone: DhikrNotificationTone): String =
            "zikri_tracker_reminders_v2_${tone.channelSuffix}"
        const val ACTION_FIRE_TRACKER_REMINDER = "com.zikri.app.action.FIRE_TRACKER_REMINDER"
        const val EXTRA_REMINDER_TYPE = "extra_tracker_reminder_type"
        const val EXTRA_NAVIGATE_ROUTE = "extra_zikri_navigate_route"
        const val ROUTE_WORSHIP_TRACKER = "worship_tracker"
        const val TEST_NOTIFICATION_ID = 5199
        private const val DEDUP_PREFS_NAME = "zikri_tracker_reminder_dedup"

        /**
         * Parses "HH:mm" safely into a LocalTime, falling back to 21:30 on malformed input.
         */
        fun parseTimeHHmm(timeHHmm: String): LocalTime {
            val parts = timeHHmm.trim().split(":")
            val hour = parts.getOrNull(0)?.toIntOrNull()?.coerceIn(0, 23) ?: 21
            val minute = parts.getOrNull(1)?.toIntOrNull()?.coerceIn(0, 59) ?: 30
            return LocalTime.of(hour, minute)
        }

        fun formatTimeHHmm(hour: Int, minute: Int): String {
            return String.format(java.util.Locale.US, "%02d:%02d", hour.coerceIn(0, 23), minute.coerceIn(0, 59))
        }

        /**
         * Formats HH:mm in natural Arabic 12-hour display (e.g. "9:30 م" / "6:30 ص").
         */
        fun formatTimeArabic12h(timeHHmm: String): String {
            val time = parseTimeHHmm(timeHHmm)
            val isPm = time.hour >= 12
            val hour12 = when {
                time.hour == 0 -> 12
                time.hour > 12 -> time.hour - 12
                else -> time.hour
            }
            val period = if (isPm) "م" else "ص"
            return String.format(java.util.Locale.US, "%d:%02d %s", hour12, time.minute, period)
        }

        /**
         * Computes the next epoch-millis trigger strictly after [now] in [now]'s timezone.
         */
        fun computeNextTriggerMillis(
            timeHHmm: String,
            now: ZonedDateTime = ZonedDateTime.now()
        ): Long {
            val localTime = parseTimeHHmm(timeHHmm)
            var candidate = now.toLocalDate()
                .atTime(localTime)
                .atZone(now.zone)
            if (!candidate.isAfter(now)) {
                candidate = now.toLocalDate()
                    .plusDays(1)
                    .atTime(localTime)
                    .atZone(now.zone)
            }
            return candidate.toInstant().toEpochMilli()
        }
    }
}
