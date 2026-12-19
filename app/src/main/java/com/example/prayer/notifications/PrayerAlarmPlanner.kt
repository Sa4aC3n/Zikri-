package com.example.prayer.notifications

import com.example.prayer.domain.PrayerAlarmKind
import com.example.prayer.domain.PrayerNotificationConfig
import com.example.prayer.domain.PrayerSettings
import com.example.prayer.domain.PrayerTimesCalculator
import com.example.prayer.domain.PrayerType
import com.example.prayer.domain.ScheduledPrayerAlarm
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

/**
 * Pure deterministic planner for scheduling the 5 obligatory prayer notifications.
 * - Strictly excludes SUNRISE (never treated as an obligatory prayer).
 * - Uses deterministic request codes (6101..6105 at-time, 6201..6205 pre-reminder, 6300 midnight rollover)
 *   isolated from Daily Worship Tracker codes (5101..5105).
 * - Computes exact DST-aware local times from PrayerTimesCalculator.
 */
object PrayerAlarmPlanner {

    const val MIDNIGHT_ROLLOVER_REQUEST_CODE = 6300
    private val ISO_DATE = DateTimeFormatter.ISO_LOCAL_DATE

    fun requestCodeFor(prayerType: PrayerType, kind: PrayerAlarmKind): Int {
        val ordinalOffset = PrayerType.OBLIGATORY_PRAYERS.indexOf(prayerType)
        require(ordinalOffset >= 0) { "Only the 5 obligatory prayers have alarm request codes: $prayerType" }
        return when (kind) {
            PrayerAlarmKind.AT_TIME -> 6101 + ordinalOffset
            PrayerAlarmKind.PRE_REMINDER -> 6201 + ordinalOffset
        }
    }

    fun notificationIdFor(prayerType: PrayerType, kind: PrayerAlarmKind): Int {
        return requestCodeFor(prayerType, kind)
    }

    fun buildDedupKey(
        kind: PrayerAlarmKind,
        dateString: String,
        prayerType: PrayerType,
        preReminderMinutes: Int = 0
    ): String {
        return when (kind) {
            PrayerAlarmKind.AT_TIME -> "${kind.id}:$dateString:${prayerType.name}"
            PrayerAlarmKind.PRE_REMINDER -> "${kind.id}:$dateString:${prayerType.name}:$preReminderMinutes"
        }
    }

    fun buildUpcomingAlarms(
        settings: PrayerSettings,
        configs: List<PrayerNotificationConfig>,
        calculator: PrayerTimesCalculator = PrayerTimesCalculator(),
        nowInstant: Instant = Instant.now()
    ): List<ScheduledPrayerAlarm> {
        if (!settings.isCitySelected) return emptyList()

        val zoneId = resolveZoneId(settings.timeZoneId)
        val nowZoned = nowInstant.atZone(zoneId)
        val today = nowZoned.toLocalDate()
        val tomorrow = today.plusDays(1)

        val todayRaw = calculator.calculateRawForDate(settings, today)
        val tomorrowRaw = calculator.calculateRawForDate(settings, tomorrow)

        val configByPrayer = configs.associateBy { it.prayerType }
        val result = mutableListOf<ScheduledPrayerAlarm>()

        PrayerType.OBLIGATORY_PRAYERS.forEach { prayer ->
            val config = configByPrayer[prayer] ?: PrayerNotificationConfig(prayerType = prayer)
            if (!config.enabled) return@forEach

            val todayTime = timeFor(todayRaw, prayer)
            val tomorrowTime = timeFor(tomorrowRaw, prayer)

            // 1. At prayer time notification
            if (config.notifyAtTime) {
                val chosenTime = if (todayTime.toInstant().isAfter(nowInstant)) todayTime else tomorrowTime
                val dateKey = chosenTime.toLocalDate().format(ISO_DATE)
                result.add(
                    ScheduledPrayerAlarm(
                        prayerType = prayer,
                        kind = PrayerAlarmKind.AT_TIME,
                        triggerTime = chosenTime,
                        prayerDateString = dateKey,
                        requestCode = requestCodeFor(prayer, PrayerAlarmKind.AT_TIME),
                        dedupKey = buildDedupKey(PrayerAlarmKind.AT_TIME, dateKey, prayer),
                        preReminderMinutes = 0
                    )
                )
            }

            // 2. Optional pre-prayer reminder (OFF by default: preReminderMinutes == 0)
            if (config.preReminderMinutes > 0) {
                val todayPre = todayTime.minusMinutes(config.preReminderMinutes.toLong())
                val tomorrowPre = tomorrowTime.minusMinutes(config.preReminderMinutes.toLong())
                val (chosenPre, prayerDate) = if (todayPre.toInstant().isAfter(nowInstant)) {
                    todayPre to todayTime.toLocalDate()
                } else {
                    tomorrowPre to tomorrowTime.toLocalDate()
                }
                val dateKey = prayerDate.format(ISO_DATE)
                result.add(
                    ScheduledPrayerAlarm(
                        prayerType = prayer,
                        kind = PrayerAlarmKind.PRE_REMINDER,
                        triggerTime = chosenPre,
                        prayerDateString = dateKey,
                        requestCode = requestCodeFor(prayer, PrayerAlarmKind.PRE_REMINDER),
                        dedupKey = buildDedupKey(
                            PrayerAlarmKind.PRE_REMINDER,
                            dateKey,
                            prayer,
                            config.preReminderMinutes
                        ),
                        preReminderMinutes = config.preReminderMinutes
                    )
                )
            }
        }

        return result.sortedBy { it.triggerTime.toInstant() }
    }

    fun computeNextMidnightRollover(
        timeZoneId: String,
        nowInstant: Instant = Instant.now()
    ): ZonedDateTime {
        val zoneId = resolveZoneId(timeZoneId)
        val nowZoned = nowInstant.atZone(zoneId)
        return nowZoned.toLocalDate()
            .plusDays(1)
            .atTime(0, 5)
            .atZone(zoneId)
    }

    private fun timeFor(raw: PrayerTimesCalculator.DailyRawTimes, prayer: PrayerType): ZonedDateTime {
        return when (prayer) {
            PrayerType.FAJR -> raw.fajr
            PrayerType.SUNRISE -> raw.sunrise
            PrayerType.DHUHR -> raw.dhuhr
            PrayerType.ASR -> raw.asr
            PrayerType.MAGHRIB -> raw.maghrib
            PrayerType.ISHA -> raw.isha
        }
    }

    private fun resolveZoneId(timeZoneId: String): ZoneId {
        return try {
            ZoneId.of(timeZoneId)
        } catch (_: Exception) {
            ZoneId.of(PrayerSettings.DEFAULT_EGYPT_TIMEZONE)
        }
    }
}
