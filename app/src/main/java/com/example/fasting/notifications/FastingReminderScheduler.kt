package com.example.fasting.notifications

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
import com.example.fasting.domain.FastingReminderTiming
import com.example.fasting.domain.FastingSettings
import com.example.fasting.domain.ScheduledFastingReminder
import com.example.prayer.data.PrayerNotificationRepository
import com.example.prayer.domain.PrayerSettings
import com.example.prayer.domain.PrayerSoundMode
import com.example.prayer.domain.PrayerTimesCalculator
import com.example.prayer.notifications.PrayerAlarmReceiver
import com.example.prayer.notifications.PrayerNotificationScheduler
import com.example.tracker.reminders.TrackerReminderScheduler
import java.time.Instant

/**
 * Offline AlarmManager + NotificationManager scheduler for Voluntary Fasting Reminders.
 * - Dedicated channel `zikri_fasting_reminders_v1` (plus silent fallback).
 * - Fixed request codes 6501 (Eve) and 6502 (Fajr-of-day) so stale alarms are always replaced.
 * - Uses Room `notification_delivery_log` for atomic duplicate prevention across overlaps & reboots.
 */
class FastingReminderScheduler(
    context: Context,
    private val prayerCalculator: PrayerTimesCalculator = PrayerTimesCalculator()
) {
    private val appContext: Context = context.applicationContext

    fun ensureNotificationChannel(
        tone: DhikrNotificationTone = DhikrNotificationSoundCatalog.getSelectedTone(appContext)
    ) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = appContext.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return
        runCatching { manager.deleteNotificationChannel(CHANNEL_FASTING) }
        SmartNotificationSoundEngine.ensureChannelGroup(appContext)
        val channelId = channelIdFor(tone)
        if (manager.getNotificationChannel(channelId) == null) {
            val channel = NotificationChannel(
                channelId,
                "تذكيرات الصيام والسنن • ${tone.titleAr}",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                group = SmartNotificationSoundEngine.CHANNEL_GROUP_ID
                description = "تذكيرات لطيفة بصيام الاثنين والخميس والأيام البيض بنغمة الذكر الصوتي"
                enableVibration(true)
                setSound(
                    DhikrNotificationSoundCatalog.soundUriFor(appContext, tone),
                    DhikrNotificationSoundCatalog.notificationAudioAttributes()
                )
            }
            manager.createNotificationChannel(channel)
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

    fun canScheduleExactAlarms(): Boolean {
        val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
            ?: return false
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }
    }

    fun syncFastingReminders(
        fastingSettings: FastingSettings,
        prayerSettings: PrayerSettings,
        nowInstant: Instant = Instant.now()
    ): List<ScheduledFastingReminder> {
        ensureNotificationChannel()
        cancelAllFastingReminders()

        val upcoming = FastingReminderPlanner.planNextUpcomingReminders(
            fastingSettings = fastingSettings,
            prayerSettings = prayerSettings,
            prayerCalculator = prayerCalculator,
            nowInstant = nowInstant
        )

        val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
            ?: return upcoming
        val useExact = canScheduleExactAlarms()

        upcoming.forEach { reminder ->
            val boundTone = SmartNotificationSoundEngine.selectNextTone(
                context = appContext,
                channelIdBuilder = ::channelIdFor
            )
            ensureNotificationChannel(boundTone)
            val intent = Intent(appContext, PrayerAlarmReceiver::class.java).apply {
                action = ACTION_FIRE_FASTING_REMINDER
                putExtra(EXTRA_FASTING_TIMING, reminder.timing.id)
                putExtra(EXTRA_FASTING_TITLE, reminder.titleAr)
                putExtra(EXTRA_FASTING_BODY, reminder.bodyAr)
                putExtra(EXTRA_FASTING_DEDUP_KEY, reminder.dedupKey)
                putExtra(EXTRA_FASTING_DATE_STRING, reminder.targetFastingDate.toString())
                putExtra(SmartNotificationSoundEngine.EXTRA_NOTIFICATION_TONE_ID, boundTone.id)
            }
            val pi = PendingIntent.getBroadcast(
                appContext,
                reminder.requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val triggerMillis = reminder.triggerTime.toInstant().toEpochMilli()
            try {
                if (useExact) {
                    alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMillis, pi)
                } else {
                    alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMillis, pi)
                }
            } catch (_: SecurityException) {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMillis, pi)
            }
        }

        return upcoming
    }

    fun cancelAllFastingReminders(): Int {
        val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return 0
        var cancelled = 0
        FastingReminderTiming.entries.forEach { timing ->
            val existing = PendingIntent.getBroadcast(
                appContext,
                timing.requestCode,
                Intent(appContext, PrayerAlarmReceiver::class.java).apply {
                    action = ACTION_FIRE_FASTING_REMINDER
                },
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            if (existing != null) {
                alarmManager.cancel(existing)
                existing.cancel()
                cancelled++
            }
        }
        return cancelled
    }

    /**
     * Dispatches a scheduled fasting reminder with strict Room-backed deduplication.
     */
    suspend fun deliverScheduledFastingNotification(
        timing: FastingReminderTiming,
        titleAr: String,
        bodyAr: String,
        dedupKey: String,
        dateString: String,
        fastingSettings: FastingSettings,
        notificationRepository: PrayerNotificationRepository,
        scheduledToneId: String? = null
    ): Boolean {
        if (!hasNotificationPermission()) return false
        if (notificationRepository.hasDelivered(dedupKey)) return false

        val soundSettings = SmartNotificationSoundEngine.getSettings(appContext)
        val activeTone = SmartNotificationSoundEngine.resolveBoundOrSelectNext(
            context = appContext,
            boundToneId = scheduledToneId,
            channelIdBuilder = ::channelIdFor
        )
        ensureNotificationChannel(activeTone)

        val recorded = notificationRepository.recordDeliveryIfNew(
            dedupKey = dedupKey,
            category = timing.id,
            prayerType = null,
            contentId = "fasting_white_days_bukhari_1979",
            dateString = dateString
        )
        if (!recorded) return false

        val silent = fastingSettings.soundMode == PrayerSoundMode.SILENT || !soundSettings.soundEnabled
        val channelId = if (silent) {
            PrayerNotificationScheduler.CHANNEL_PRAYER_SILENT
        } else {
            channelIdFor(activeTone)
        }

        val tapIntent = Intent(appContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(TrackerReminderScheduler.EXTRA_NAVIGATE_ROUTE, "fasting_calendar")
        }
        val contentIntent = PendingIntent.getActivity(
            appContext,
            timing.requestCode,
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(appContext, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(titleAr)
            .setContentText(bodyAr)
            .setStyle(NotificationCompat.BigTextStyle().bigText(bodyAr))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setSilent(silent)
            .setContentIntent(contentIntent)

        if (!silent) {
            builder.setSound(DhikrNotificationSoundCatalog.soundUriFor(appContext, activeTone))
        }

        if (!fastingSettings.vibrate || silent) {
            builder.setVibrate(longArrayOf(0L))
        }

        return try {
            NotificationManagerCompat.from(appContext).notify(timing.requestCode, builder.build())
            true
        } catch (_: SecurityException) {
            false
        }
    }

    companion object {
        const val CHANNEL_FASTING = "zikri_fasting_reminders_v1"

        fun channelIdFor(tone: DhikrNotificationTone): String =
            "zikri_fasting_reminders_v2_${tone.channelSuffix}"
        const val ACTION_FIRE_FASTING_REMINDER = "com.zikri.app.action.FIRE_FASTING_REMINDER"
        const val EXTRA_FASTING_TIMING = "extra_fasting_timing"
        const val EXTRA_FASTING_TITLE = "extra_fasting_title"
        const val EXTRA_FASTING_BODY = "extra_fasting_body"
        const val EXTRA_FASTING_DEDUP_KEY = "extra_fasting_dedup_key"
        const val EXTRA_FASTING_DATE_STRING = "extra_fasting_date_string"
    }
}
