package com.example.prayer.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.core.notifications.DhikrNotificationSoundCatalog
import com.example.core.notifications.DhikrNotificationTone
import com.example.core.notifications.SmartNotificationSoundEngine
import com.example.prayer.data.PrayerNotificationRepository
import com.example.prayer.domain.ArabicPrayerFormatter
import com.example.prayer.domain.PrayerAlarmKind
import com.example.prayer.domain.PrayerAlarmSyncResult
import com.example.prayer.domain.PrayerContentPreference
import com.example.prayer.domain.PrayerNotificationConfig
import com.example.prayer.domain.PrayerSettings
import com.example.prayer.domain.PrayerSoundMode
import com.example.prayer.domain.PrayerTimesCalculator
import com.example.prayer.domain.PrayerType
import com.example.prayer.domain.ScheduledPrayerAlarm
import com.example.prayer.domain.ScheduledSunnahAlarm
import com.example.prayer.domain.SunnahAlarmSlot
import com.example.prayer.domain.SunnahReminderSettings
import com.example.prayer.domain.SunnahTimesCalculator
import com.example.prayer.domain.VerifiedPrayerContent
import com.example.prayer.domain.VerifiedPrayerContentCatalog
import com.example.tracker.reminders.TrackerReminderScheduler
import java.time.Instant

/**
 * Unified offline AlarmManager + NotificationManager engine for the 5 obligatory prayers.
 * - Independent notification channels for Sound+Vibrate, Sound-Only, Soft Tone, Silent, and Pre-Prayer.
 * - Cancels stale PendingIntents before rescheduling so duplicate/parallel alarms never remain.
 * - Respects Android 13+ POST_NOTIFICATIONS and Android 12+ SCHEDULE_EXACT_ALARM with graceful fallback.
 * - Opens PrayerContentDetailScreen on tap with full text, source, takhrij, and scholarly ruling.
 */
class PrayerNotificationScheduler(
    context: Context,
    private val calculator: PrayerTimesCalculator = PrayerTimesCalculator(),
    private val sunnahCalculator: SunnahTimesCalculator = SunnahTimesCalculator(calculator)
) {
    private val appContext: Context = context.applicationContext

    fun ensureNotificationChannels(
        tone: DhikrNotificationTone = DhikrNotificationSoundCatalog.getSelectedTone(appContext)
    ) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = appContext.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return

        // Clean up legacy v1 channels that used system default beep
        LEGACY_V1_CHANNELS.forEach { legacyId ->
            runCatching { manager.deleteNotificationChannel(legacyId) }
        }
        SmartNotificationSoundEngine.ensureChannelGroup(appContext)

        val dhikrSoundUri = DhikrNotificationSoundCatalog.soundUriFor(appContext, tone)
        val soundAttrs = DhikrNotificationSoundCatalog.notificationAudioAttributes()

        val channels = listOf(
            NotificationChannel(
                soundVibrateChannelId(tone),
                "مواقيت الصلاة • ${tone.titleAr} (صوت واهتزاز)",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                group = SmartNotificationSoundEngine.CHANNEL_GROUP_ID
                description = "إشعارات دخول أوقات الصلوات الخمس بنغمة الذكر الصوتي مع الاهتزاز"
                enableVibration(true)
                setSound(dhikrSoundUri, soundAttrs)
            },
            NotificationChannel(
                soundOnlyChannelId(tone),
                "مواقيت الصلاة • ${tone.titleAr} (صوت فقط)",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                group = SmartNotificationSoundEngine.CHANNEL_GROUP_ID
                description = "إشعارات دخول أوقات الصلوات الخمس بنغمة الذكر الصوتي دون اهتزاز"
                enableVibration(false)
                setSound(dhikrSoundUri, soundAttrs)
            },
            NotificationChannel(
                softChannelId(tone),
                "مواقيت الصلاة • ${tone.titleAr} (هادئ)",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                group = SmartNotificationSoundEngine.CHANNEL_GROUP_ID
                description = "تنبيه هادئ بنغمة الذكر الصوتي عند دخول وقت الصلاة"
                enableVibration(true)
                setSound(dhikrSoundUri, soundAttrs)
            },
            NotificationChannel(
                CHANNEL_PRAYER_SILENT,
                "مواقيت الصلاة (صامت)",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                group = SmartNotificationSoundEngine.CHANNEL_GROUP_ID
                description = "إشعار مرئي صامت لدخول وقت الصلاة دون صوت أو اهتزاز"
                enableVibration(false)
                setSound(null, null)
            },
            NotificationChannel(
                preReminderChannelId(tone),
                "تذكير ما قبل الصلاة • ${tone.titleAr}",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                group = SmartNotificationSoundEngine.CHANNEL_GROUP_ID
                description = "تذكير اختياري قبل دخول وقت الصلاة بنغمة الذكر الصوتي"
                enableVibration(true)
                setSound(dhikrSoundUri, soundAttrs)
            }
        )

        channels.forEach { channel ->
            if (manager.getNotificationChannel(channel.id) == null) {
                manager.createNotificationChannel(channel)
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

    fun canScheduleExactAlarms(): Boolean {
        val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
            ?: return false
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }
    }

    fun buildExactAlarmSettingsIntent(): Intent? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                data = Uri.parse("package:${appContext.packageName}")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        } else {
            null
        }
    }

    /**
     * Cancels every stale prayer alarm and reschedules all active prayer notifications
     * based on today's/tomorrow's actual calculated prayer times.
     */
    fun syncAllPrayerAlarms(
        settings: PrayerSettings,
        configs: List<PrayerNotificationConfig>,
        nowInstant: Instant = Instant.now()
    ): PrayerAlarmSyncResult {
        ensureNotificationChannels()
        val cancelledCount = cancelAllPrayerAlarms()
        val exactAllowed = canScheduleExactAlarms()
        val hasPerm = hasNotificationPermission()

        if (!settings.isCitySelected) {
            return PrayerAlarmSyncResult(
                scheduledAlarms = emptyList(),
                cancelledCount = cancelledCount,
                usedExactAlarms = exactAllowed,
                hasNotificationPermission = hasPerm,
                cityConfigured = false
            )
        }

        val upcomingAlarms = PrayerAlarmPlanner.buildUpcomingAlarms(
            settings = settings,
            configs = configs,
            calculator = calculator,
            nowInstant = nowInstant
        )

        upcomingAlarms.forEach { alarm ->
            scheduleAlarm(alarm, exactAllowed)
        }

        if (upcomingAlarms.isNotEmpty()) {
            val rolloverTime = PrayerAlarmPlanner.computeNextMidnightRollover(
                timeZoneId = settings.timeZoneId,
                nowInstant = nowInstant
            )
            scheduleMidnightRollover(rolloverTime.toInstant().toEpochMilli(), exactAllowed)
        }

        return PrayerAlarmSyncResult(
            scheduledAlarms = upcomingAlarms,
            cancelledCount = cancelledCount,
            usedExactAlarms = exactAllowed,
            hasNotificationPermission = hasPerm,
            cityConfigured = true
        )
    }

    /**
     * Cancels all 10 prayer alarm slots + midnight rollover cleanly.
     */
    fun cancelAllPrayerAlarms(): Int {
        val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return 0
        var cancelled = 0

        PrayerType.OBLIGATORY_PRAYERS.forEach { prayer ->
            listOf(PrayerAlarmKind.AT_TIME, PrayerAlarmKind.PRE_REMINDER).forEach { kind ->
                val rc = PrayerAlarmPlanner.requestCodeFor(prayer, kind)
                val existing = PendingIntent.getBroadcast(
                    appContext,
                    rc,
                    Intent(appContext, PrayerAlarmReceiver::class.java).apply {
                        action = ACTION_FIRE_PRAYER_ALARM
                    },
                    PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
                )
                if (existing != null) {
                    alarmManager.cancel(existing)
                    existing.cancel()
                    cancelled++
                }
            }
        }

        val rolloverExisting = PendingIntent.getBroadcast(
            appContext,
            PrayerAlarmPlanner.MIDNIGHT_ROLLOVER_REQUEST_CODE,
            Intent(appContext, PrayerAlarmReceiver::class.java).apply {
                action = ACTION_MIDNIGHT_ROLLOVER
            },
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (rolloverExisting != null) {
            alarmManager.cancel(rolloverExisting)
            rolloverExisting.cancel()
            cancelled++
        }

        return cancelled
    }

    /**
     * Cancels stale Sunnah/Nawafil alarms and schedules all valid upcoming Duha, Qiyam,
     * Witr, and Rawatib reminders strictly inside their Sharia-valid daily windows.
     */
    fun syncAllSunnahAlarms(
        prayerSettings: PrayerSettings,
        sunnahSettings: SunnahReminderSettings,
        nowInstant: Instant = Instant.now()
    ): List<ScheduledSunnahAlarm> {
        ensureNotificationChannels()
        cancelAllSunnahAlarms()
        if (!prayerSettings.isCitySelected) return emptyList()

        val exactAllowed = canScheduleExactAlarms()
        val upcoming = SunnahAlarmPlanner.buildUpcomingSunnahAlarms(
            prayerSettings = prayerSettings,
            sunnahSettings = sunnahSettings,
            prayerCalculator = calculator,
            sunnahCalculator = sunnahCalculator,
            nowInstant = nowInstant
        )

        val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
        if (alarmManager != null) {
            upcoming.forEach { alarm ->
                // Bind distinct tone & channel at schedule time via Smart Shuffle Engine
                val boundTone = SmartNotificationSoundEngine.selectNextTone(
                    context = appContext,
                    channelIdBuilder = ::soundVibrateChannelId
                )
                ensureNotificationChannels(boundTone)
                val intent = Intent(appContext, PrayerAlarmReceiver::class.java).apply {
                    action = ACTION_FIRE_SUNNAH_ALARM
                    putExtra(EXTRA_SUNNAH_SLOT, alarm.slot.id)
                    putExtra(EXTRA_DEDUP_KEY, alarm.dedupKey)
                    putExtra(EXTRA_DATE_STRING, alarm.dateString)
                    putExtra(SmartNotificationSoundEngine.EXTRA_NOTIFICATION_TONE_ID, boundTone.id)
                }
                val pi = PendingIntent.getBroadcast(
                    appContext,
                    alarm.requestCode,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                scheduleMillis(alarmManager, alarm.triggerTime.toInstant().toEpochMilli(), pi, exactAllowed)
            }

            if (upcoming.isNotEmpty()) {
                val rollover = PrayerAlarmPlanner.computeNextMidnightRollover(
                    timeZoneId = prayerSettings.timeZoneId,
                    nowInstant = nowInstant
                )
                scheduleMidnightRollover(rollover.toInstant().toEpochMilli(), exactAllowed)
            }
        }
        return upcoming
    }

    fun cancelAllSunnahAlarms(): Int {
        val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return 0
        var cancelled = 0
        SunnahAlarmSlot.entries.forEach { slot ->
            val existing = PendingIntent.getBroadcast(
                appContext,
                slot.requestCode,
                Intent(appContext, PrayerAlarmReceiver::class.java).apply {
                    action = ACTION_FIRE_SUNNAH_ALARM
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
     * Dispatches a scheduled Sunnah/Nawafil reminder with Room-backed deduplication
     * and verified Sahih Hadith content opening PrayerContentDetailScreen on tap.
     */
    suspend fun deliverScheduledSunnahNotification(
        slot: SunnahAlarmSlot,
        dedupKey: String,
        dateString: String,
        cityNameAr: String,
        sunnahSettings: SunnahReminderSettings,
        notificationRepository: PrayerNotificationRepository,
        scheduledToneId: String? = null
    ): Boolean {
        if (!hasNotificationPermission()) return false
        if (notificationRepository.hasDelivered(dedupKey)) return false

        val soundSettings = SmartNotificationSoundEngine.getSettings(appContext)
        val activeTone = SmartNotificationSoundEngine.resolveBoundOrSelectNext(
            context = appContext,
            boundToneId = scheduledToneId,
            channelIdBuilder = ::soundVibrateChannelId
        )
        ensureNotificationChannels(activeTone)

        val content = VerifiedPrayerContentCatalog.selectNextVerifiedSunnahContent(slot = slot)
        val recorded = notificationRepository.recordDeliveryIfNew(
            dedupKey = dedupKey,
            category = "SUNNAH_${slot.id}",
            prayerType = null,
            contentId = content?.id,
            dateString = dateString
        )
        if (!recorded) return false

        val soundMode = sunnahSettings.soundModeFor(slot)
        val vibrate = sunnahSettings.vibrateFor(slot)
        val isSilent = soundMode == PrayerSoundMode.SILENT || !soundSettings.soundEnabled
        val citySuffix = if (cityNameAr.isNotBlank()) " • $cityNameAr" else ""
        val title = "${slot.titleAr}$citySuffix"
        val body = if (content != null) {
            "${content.notificationPreviewAr}\nاضغط لعرض النص كاملًا والمصدر والتخريج."
        } else {
            "تذكير لطيف بأداء ${slot.titleAr}."
        }
        val channelId = when {
            isSilent -> CHANNEL_PRAYER_SILENT
            soundMode == PrayerSoundMode.SOFT_TONE -> softChannelId(activeTone)
            else -> if (vibrate) soundVibrateChannelId(activeTone) else soundOnlyChannelId(activeTone)
        }
        val targetRoute = if (content != null) {
            "prayer_content_detail/${content.id}?prayer=SUNNAH"
        } else {
            "sunnah_reminders"
        }

        return postPrayerNotification(
            notificationId = slot.requestCode,
            channelId = channelId,
            title = title,
            body = body,
            targetRoute = targetRoute,
            silent = isSilent,
            vibrate = vibrate && !isSilent,
            activeTone = activeTone
        )
    }

    private fun scheduleAlarm(alarm: ScheduledPrayerAlarm, useExact: Boolean) {
        val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        // Bind distinct tone & pre-create its Android 8+ channel at schedule time
        val boundTone = SmartNotificationSoundEngine.selectNextTone(
            context = appContext,
            channelIdBuilder = ::soundVibrateChannelId
        )
        ensureNotificationChannels(boundTone)
        val intent = Intent(appContext, PrayerAlarmReceiver::class.java).apply {
            action = ACTION_FIRE_PRAYER_ALARM
            putExtra(EXTRA_PRAYER_TYPE, alarm.prayerType.name)
            putExtra(EXTRA_ALARM_KIND, alarm.kind.id)
            putExtra(EXTRA_DEDUP_KEY, alarm.dedupKey)
            putExtra(EXTRA_DATE_STRING, alarm.prayerDateString)
            putExtra(EXTRA_PRE_MINUTES, alarm.preReminderMinutes)
            putExtra(EXTRA_PRAYER_TIME_FORMATTED, ArabicPrayerFormatter.formatTime12HourAr(alarm.triggerTime))
            putExtra(SmartNotificationSoundEngine.EXTRA_NOTIFICATION_TONE_ID, boundTone.id)
        }
        val pi = PendingIntent.getBroadcast(
            appContext,
            alarm.requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        scheduleMillis(alarmManager, alarm.triggerTime.toInstant().toEpochMilli(), pi, useExact)
    }

    private fun scheduleMidnightRollover(triggerAtMillis: Long, useExact: Boolean) {
        val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(appContext, PrayerAlarmReceiver::class.java).apply {
            action = ACTION_MIDNIGHT_ROLLOVER
        }
        val pi = PendingIntent.getBroadcast(
            appContext,
            PrayerAlarmPlanner.MIDNIGHT_ROLLOVER_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        scheduleMillis(alarmManager, triggerAtMillis, pi, useExact)
    }

    private fun scheduleMillis(
        alarmManager: AlarmManager,
        triggerAtMillis: Long,
        pendingIntent: PendingIntent,
        useExact: Boolean
    ) {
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
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
        }
    }

    /**
     * Dispatches a scheduled prayer notification with atomic Room-backed deduplication
     * and non-repeating verified Islamic content rotation.
     * Returns true ONLY if the notification was genuinely posted.
     */
    suspend fun deliverScheduledPrayerNotification(
        prayerType: PrayerType,
        kind: PrayerAlarmKind,
        dedupKey: String,
        dateString: String,
        preReminderMinutes: Int,
        cityNameAr: String,
        config: PrayerNotificationConfig,
        notificationRepository: PrayerNotificationRepository,
        scheduledToneId: String? = null
    ): Boolean {
        if (!hasNotificationPermission()) return false
        if (!config.enabled) return false
        if (kind == PrayerAlarmKind.AT_TIME && !config.notifyAtTime) return false
        if (kind == PrayerAlarmKind.PRE_REMINDER && config.preReminderMinutes <= 0) return false
        if (notificationRepository.hasDelivered(dedupKey)) return false

        val soundSettings = SmartNotificationSoundEngine.getSettings(appContext)
        val activeTone = SmartNotificationSoundEngine.resolveBoundOrSelectNext(
            context = appContext,
            boundToneId = scheduledToneId,
            channelIdBuilder = { resolveChannelId(kind, config, it) }
        )
        ensureNotificationChannels(activeTone)

        val content: VerifiedPrayerContent? = if (kind == PrayerAlarmKind.AT_TIME) {
            notificationRepository.selectNextVerifiedContent(prayerType, config.contentPreference)
        } else {
            if (config.contentPreference != PrayerContentPreference.NONE) {
                notificationRepository.selectNextVerifiedContent(prayerType, config.contentPreference)
            } else {
                null
            }
        }

        val recordedNew = notificationRepository.recordDeliveryIfNew(
            dedupKey = dedupKey,
            category = kind.id,
            prayerType = prayerType,
            contentId = content?.id,
            dateString = dateString
        )
        if (!recordedNew) return false

        val isSilent = config.soundMode == PrayerSoundMode.SILENT || !soundSettings.soundEnabled
        val title = buildNotificationTitle(prayerType, kind, preReminderMinutes, cityNameAr)
        val body = buildNotificationBody(prayerType, kind, preReminderMinutes, content)
        val channelId = if (isSilent) CHANNEL_PRAYER_SILENT else resolveChannelId(kind, config, activeTone)
        val targetRoute = buildTapRoute(prayerType, content)

        return postPrayerNotification(
            notificationId = PrayerAlarmPlanner.notificationIdFor(prayerType, kind),
            channelId = channelId,
            title = title,
            body = body,
            targetRoute = targetRoute,
            silent = isSilent,
            vibrate = config.vibrate && !isSilent,
            activeTone = activeTone
        )
    }

    /**
     * Sends an immediate test prayer notification with verified content (separate ID 6399;
     * does NOT pollute deduplication logs). Uses Smart Shuffle Engine so consecutive tests
     * play distinct bundled tones!
     */
    fun sendTestPrayerNotification(
        prayerType: PrayerType = PrayerType.FAJR,
        config: PrayerNotificationConfig = PrayerNotificationConfig(prayerType = prayerType),
        cityNameAr: String = ""
    ): Boolean {
        if (!hasNotificationPermission()) return false
        val soundSettings = SmartNotificationSoundEngine.getSettings(appContext)
        val activeTone = SmartNotificationSoundEngine.selectNextTone(
            context = appContext,
            channelIdBuilder = { resolveChannelId(PrayerAlarmKind.AT_TIME, config, it) }
        )
        ensureNotificationChannels(activeTone)

        val sampleContent = VerifiedPrayerContentCatalog.selectNextVerifiedContent(
            prayerType = prayerType,
            preference = if (config.contentPreference == PrayerContentPreference.NONE) {
                PrayerContentPreference.AUTO_ROTATE
            } else {
                config.contentPreference
            },
            recentContentIds = emptyList()
        )
        val isSilent = config.soundMode == PrayerSoundMode.SILENT || !soundSettings.soundEnabled
        val title = "${buildNotificationTitle(prayerType, PrayerAlarmKind.AT_TIME, 0, cityNameAr)} (تجربة)"
        val body = buildNotificationBody(prayerType, PrayerAlarmKind.AT_TIME, 0, sampleContent)
        val channelId = if (isSilent) CHANNEL_PRAYER_SILENT else resolveChannelId(PrayerAlarmKind.AT_TIME, config, activeTone)
        val targetRoute = buildTapRoute(prayerType, sampleContent)

        return postPrayerNotification(
            notificationId = TEST_NOTIFICATION_ID,
            channelId = channelId,
            title = title,
            body = body,
            targetRoute = targetRoute,
            silent = isSilent,
            vibrate = config.vibrate && !isSilent,
            activeTone = activeTone
        )
    }

    private fun postPrayerNotification(
        notificationId: Int,
        channelId: String,
        title: String,
        body: String,
        targetRoute: String,
        silent: Boolean,
        vibrate: Boolean,
        activeTone: DhikrNotificationTone = DhikrNotificationSoundCatalog.getSelectedTone(appContext)
    ): Boolean {
        if (!hasNotificationPermission()) return false

        val tapIntent = Intent(appContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(TrackerReminderScheduler.EXTRA_NAVIGATE_ROUTE, targetRoute)
        }
        val contentIntent = PendingIntent.getActivity(
            appContext,
            notificationId,
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(appContext, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(if (silent) NotificationCompat.PRIORITY_DEFAULT else NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setSilent(silent)
            .setContentIntent(contentIntent)

        if (!silent) {
            builder.setSound(DhikrNotificationSoundCatalog.soundUriFor(appContext, activeTone))
        }

        if (!vibrate || silent) {
            builder.setVibrate(longArrayOf(0L))
        }

        return try {
            NotificationManagerCompat.from(appContext).notify(notificationId, builder.build())
            true
        } catch (_: SecurityException) {
            false
        }
    }

    fun resolveChannelId(
        kind: PrayerAlarmKind,
        config: PrayerNotificationConfig,
        tone: DhikrNotificationTone = DhikrNotificationSoundCatalog.getSelectedTone(appContext)
    ): String {
        if (kind == PrayerAlarmKind.PRE_REMINDER) {
            return if (config.soundMode == PrayerSoundMode.SILENT) {
                CHANNEL_PRAYER_SILENT
            } else {
                preReminderChannelId(tone)
            }
        }
        return when (config.soundMode) {
            PrayerSoundMode.SILENT -> CHANNEL_PRAYER_SILENT
            PrayerSoundMode.SOFT_TONE -> softChannelId(tone)
            PrayerSoundMode.DEFAULT_SOUND -> {
                if (config.vibrate) soundVibrateChannelId(tone) else soundOnlyChannelId(tone)
            }
        }
    }

    companion object {
        const val CHANNEL_PRAYER_SOUND_VIBRATE = "zikri_prayer_sound_vibrate_v1"
        const val CHANNEL_PRAYER_SOUND_ONLY = "zikri_prayer_sound_only_v1"
        const val CHANNEL_PRAYER_SOFT = "zikri_prayer_soft_v1"
        const val CHANNEL_PRAYER_SILENT = "zikri_prayer_silent_v1"
        const val CHANNEL_PRAYER_PRE_REMINDER = "zikri_prayer_pre_reminder_v1"

        private val LEGACY_V1_CHANNELS = listOf(
            CHANNEL_PRAYER_SOUND_VIBRATE,
            CHANNEL_PRAYER_SOUND_ONLY,
            CHANNEL_PRAYER_SOFT,
            CHANNEL_PRAYER_PRE_REMINDER
        )

        fun soundVibrateChannelId(tone: DhikrNotificationTone): String =
            "zikri_prayer_sound_vibrate_v2_${tone.channelSuffix}"

        fun soundOnlyChannelId(tone: DhikrNotificationTone): String =
            "zikri_prayer_sound_only_v2_${tone.channelSuffix}"

        fun softChannelId(tone: DhikrNotificationTone): String =
            "zikri_prayer_soft_v2_${tone.channelSuffix}"

        fun preReminderChannelId(tone: DhikrNotificationTone): String =
            "zikri_prayer_pre_reminder_v2_${tone.channelSuffix}"

        const val ACTION_FIRE_PRAYER_ALARM = "com.zikri.app.action.FIRE_PRAYER_ALARM"
        const val ACTION_FIRE_SUNNAH_ALARM = "com.zikri.app.action.FIRE_SUNNAH_ALARM"
        const val ACTION_MIDNIGHT_ROLLOVER = "com.zikri.app.action.PRAYER_MIDNIGHT_ROLLOVER"

        const val EXTRA_PRAYER_TYPE = "extra_prayer_type"
        const val EXTRA_SUNNAH_SLOT = "extra_sunnah_slot"
        const val EXTRA_ALARM_KIND = "extra_prayer_alarm_kind"
        const val EXTRA_DEDUP_KEY = "extra_prayer_dedup_key"
        const val EXTRA_DATE_STRING = "extra_prayer_date_string"
        const val EXTRA_PRE_MINUTES = "extra_prayer_pre_minutes"
        const val EXTRA_PRAYER_TIME_FORMATTED = "extra_prayer_time_formatted"

        const val TEST_NOTIFICATION_ID = 6399

        fun buildTapRoute(prayerType: PrayerType, content: VerifiedPrayerContent?): String {
            return if (content != null) {
                "prayer_content_detail/${content.id}?prayer=${prayerType.name}"
            } else {
                "prayer_times"
            }
        }

        fun buildNotificationTitle(
            prayerType: PrayerType,
            kind: PrayerAlarmKind,
            preReminderMinutes: Int,
            cityNameAr: String
        ): String {
            val citySuffix = if (cityNameAr.isNotBlank()) " • $cityNameAr" else ""
            return when (kind) {
                PrayerAlarmKind.AT_TIME -> "حان الآن وقت ${prayerType.subtitleAr}$citySuffix"
                PrayerAlarmKind.PRE_REMINDER -> "اقترب وقت ${prayerType.subtitleAr} (بعد $preReminderMinutes د)$citySuffix"
            }
        }

        fun buildNotificationBody(
            prayerType: PrayerType,
            kind: PrayerAlarmKind,
            preReminderMinutes: Int,
            content: VerifiedPrayerContent?
        ): String {
            if (content != null) {
                return "${content.notificationPreviewAr}\nاضغط لعرض النص كاملًا والمصدر والتخريج."
            }
            return when (kind) {
                PrayerAlarmKind.AT_TIME -> "دخل الآن وقت ${prayerType.subtitleAr}. تقبّل الله طاعتكم."
                PrayerAlarmKind.PRE_REMINDER -> "تبقّى $preReminderMinutes دقيقة على دخول وقت ${prayerType.subtitleAr}."
            }
        }
    }
}
