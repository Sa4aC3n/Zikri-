package com.example.prayer.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.core.AppContainer
import com.example.core.ZikriApplication
import com.example.core.notifications.SmartNotificationSoundEngine
import com.example.fasting.domain.FastingReminderTiming
import com.example.fasting.notifications.FastingReminderScheduler
import com.example.prayer.domain.PrayerAlarmKind
import com.example.prayer.domain.PrayerType
import com.example.prayer.domain.SunnahAlarmSlot
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Internal non-exported BroadcastReceiver handling scheduled prayer notification alarms
 * and daily midnight rollover recalculation.
 */
class PrayerAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        val appContext = context.applicationContext
        val container = (appContext as? ZikriApplication)?.appContainer
            ?: AppContainer(appContext)
        val scheduler = container.prayerNotificationScheduler

        when (action) {
            PrayerNotificationScheduler.ACTION_FIRE_PRAYER_ALARM -> {
                val prayerName = intent.getStringExtra(PrayerNotificationScheduler.EXTRA_PRAYER_TYPE)
                val prayerType = PrayerType.OBLIGATORY_PRAYERS.firstOrNull {
                    it.name.equals(prayerName, ignoreCase = true)
                } ?: return
                val kind = PrayerAlarmKind.fromId(
                    intent.getStringExtra(PrayerNotificationScheduler.EXTRA_ALARM_KIND)
                )
                val dedupKey = intent.getStringExtra(PrayerNotificationScheduler.EXTRA_DEDUP_KEY)
                    ?: return
                val dateString = intent.getStringExtra(PrayerNotificationScheduler.EXTRA_DATE_STRING)
                    ?: ""
                val preMinutes = intent.getIntExtra(PrayerNotificationScheduler.EXTRA_PRE_MINUTES, 0)
                val boundToneId = intent.getStringExtra(SmartNotificationSoundEngine.EXTRA_NOTIFICATION_TONE_ID)

                val pendingResult = goAsync()
                CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                    try {
                        val settings = container.prayerRepository.getSettings()
                        val configs = container.prayerNotificationRepository.getAllConfigs()
                        val config = configs.firstOrNull { it.prayerType == prayerType }
                        if (settings.isCitySelected && config != null) {
                            scheduler.deliverScheduledPrayerNotification(
                                prayerType = prayerType,
                                kind = kind,
                                dedupKey = dedupKey,
                                dateString = dateString,
                                preReminderMinutes = preMinutes,
                                cityNameAr = settings.cityNameAr,
                                config = config,
                                notificationRepository = container.prayerNotificationRepository,
                                scheduledToneId = boundToneId
                            )
                            // Re-sync so tomorrow's alarm for this prayer is immediately scheduled
                            scheduler.syncAllPrayerAlarms(settings, configs)
                        } else {
                            scheduler.cancelAllPrayerAlarms()
                        }
                    } finally {
                        pendingResult.finish()
                    }
                }
            }

            PrayerNotificationScheduler.ACTION_FIRE_SUNNAH_ALARM -> {
                val slot = SunnahAlarmSlot.fromId(
                    intent.getStringExtra(PrayerNotificationScheduler.EXTRA_SUNNAH_SLOT)
                ) ?: return
                val dedupKey = intent.getStringExtra(PrayerNotificationScheduler.EXTRA_DEDUP_KEY)
                    ?: return
                val dateString = intent.getStringExtra(PrayerNotificationScheduler.EXTRA_DATE_STRING)
                    ?: ""
                val boundToneId = intent.getStringExtra(SmartNotificationSoundEngine.EXTRA_NOTIFICATION_TONE_ID)

                val pendingResult = goAsync()
                CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                    try {
                        val prayerSettings = container.prayerRepository.getSettings()
                        val sunnahSettings = container.sunnahReminderRepository.getSettings()
                        if (prayerSettings.isCitySelected) {
                            scheduler.deliverScheduledSunnahNotification(
                                slot = slot,
                                dedupKey = dedupKey,
                                dateString = dateString,
                                cityNameAr = prayerSettings.cityNameAr,
                                sunnahSettings = sunnahSettings,
                                notificationRepository = container.prayerNotificationRepository,
                                scheduledToneId = boundToneId
                            )
                            scheduler.syncAllSunnahAlarms(prayerSettings, sunnahSettings)
                        } else {
                            scheduler.cancelAllSunnahAlarms()
                        }
                    } finally {
                        pendingResult.finish()
                    }
                }
            }

            FastingReminderScheduler.ACTION_FIRE_FASTING_REMINDER -> {
                val timing = FastingReminderTiming.fromId(
                    intent.getStringExtra(FastingReminderScheduler.EXTRA_FASTING_TIMING)
                )
                val title = intent.getStringExtra(FastingReminderScheduler.EXTRA_FASTING_TITLE) ?: return
                val body = intent.getStringExtra(FastingReminderScheduler.EXTRA_FASTING_BODY) ?: return
                val dedupKey = intent.getStringExtra(FastingReminderScheduler.EXTRA_FASTING_DEDUP_KEY) ?: return
                val dateString = intent.getStringExtra(FastingReminderScheduler.EXTRA_FASTING_DATE_STRING) ?: ""
                val boundToneId = intent.getStringExtra(SmartNotificationSoundEngine.EXTRA_NOTIFICATION_TONE_ID)

                val pendingResult = goAsync()
                CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                    try {
                        val fastingSettings = container.fastingRepository.getSettings()
                        val prayerSettings = container.prayerRepository.getSettings()
                        container.fastingReminderScheduler.deliverScheduledFastingNotification(
                            timing = timing,
                            titleAr = title,
                            bodyAr = body,
                            dedupKey = dedupKey,
                            dateString = dateString,
                            fastingSettings = fastingSettings,
                            notificationRepository = container.prayerNotificationRepository,
                            scheduledToneId = boundToneId
                        )
                        container.fastingReminderScheduler.syncFastingReminders(fastingSettings, prayerSettings)
                    } finally {
                        pendingResult.finish()
                    }
                }
            }

            PrayerNotificationScheduler.ACTION_MIDNIGHT_ROLLOVER -> {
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
        }
    }
}
