package com.example.prayer.notifications

import com.example.prayer.domain.PrayerSettings
import com.example.prayer.domain.PrayerTimesCalculator
import com.example.prayer.domain.ScheduledSunnahAlarm
import com.example.prayer.domain.SunnahAlarmSlot
import com.example.prayer.domain.SunnahReminderSettings
import com.example.prayer.domain.SunnahTimesCalculator
import java.time.Instant
import java.time.LocalDate
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

/**
 * Pure deterministic planner for Duha, Qiyam (Last Third), Witr, and Rawatib alarms.
 * Strictly enforces legal Sharia windows — NEVER schedules any Duha, Qiyam, Witr, or Rawatib
 * reminder outside its valid calculated window for the user's selected city and date.
 */
object SunnahAlarmPlanner {

    private val ISO_DATE = DateTimeFormatter.ISO_LOCAL_DATE

    fun buildDedupKey(slot: SunnahAlarmSlot, dateString: String): String {
        return "SUNNAH:${slot.id}:$dateString"
    }

    fun buildUpcomingSunnahAlarms(
        prayerSettings: PrayerSettings,
        sunnahSettings: SunnahReminderSettings,
        prayerCalculator: PrayerTimesCalculator = PrayerTimesCalculator(),
        sunnahCalculator: SunnahTimesCalculator = SunnahTimesCalculator(prayerCalculator),
        nowInstant: Instant = Instant.now()
    ): List<ScheduledSunnahAlarm> {
        if (!prayerSettings.isCitySelected) return emptyList()

        val zoneId = SunnahTimesCalculator.resolveZoneId(prayerSettings.timeZoneId)
        val nowZoned = nowInstant.atZone(zoneId)
        val today = nowZoned.toLocalDate()
        val tomorrow = today.plusDays(1)
        val result = mutableListOf<ScheduledSunnahAlarm>()

        // 1. Duha Primary & Optional Secondary (strictly inside [sunrise+15m .. dhuhr-10m])
        if (sunnahSettings.duhaEnabled) {
            planNextDuhaSlot(
                slot = SunnahAlarmSlot.DUHA_PRIMARY,
                timeHHmm = sunnahSettings.duhaPrimaryTimeHHmm,
                prayerSettings = prayerSettings,
                sunnahCalculator = sunnahCalculator,
                today = today,
                nowInstant = nowInstant
            )?.let { result.add(it) }

            if (sunnahSettings.duhaSecondEnabled) {
                planNextDuhaSlot(
                    slot = SunnahAlarmSlot.DUHA_SECONDARY,
                    timeHHmm = sunnahSettings.duhaSecondTimeHHmm,
                    prayerSettings = prayerSettings,
                    sunnahCalculator = sunnahCalculator,
                    today = today,
                    nowInstant = nowInstant
                )?.let { result.add(it) }
            }
        }

        // 2. Qiyam & Last Third of Night (strictly inside [maghrib .. nextFajr])
        if (sunnahSettings.qiyamEnabled) {
            val candidateNights = listOf(today.minusDays(1), today, tomorrow)
            val chosenQiyam = candidateNights.firstNotNullOfOrNull { nightAnchor ->
                val nightWindow = sunnahCalculator.calculateNightWindowStartingOn(prayerSettings, nightAnchor)
                val validation = sunnahCalculator.resolveQiyamTriggerTime(sunnahSettings, nightWindow)
                val trigger = validation.candidateTime
                if (validation.isValid && trigger != null && trigger.toInstant().isAfter(nowInstant)) {
                    val dateKey = nightAnchor.format(ISO_DATE)
                    ScheduledSunnahAlarm(
                        slot = SunnahAlarmSlot.QIYAM,
                        triggerTime = trigger,
                        dateString = dateKey,
                        requestCode = SunnahAlarmSlot.QIYAM.requestCode,
                        dedupKey = buildDedupKey(SunnahAlarmSlot.QIYAM, dateKey)
                    )
                } else {
                    null
                }
            }
            chosenQiyam?.let { result.add(it) }
        }

        // 3. Witr (strictly inside [isha .. nextFajr])
        if (sunnahSettings.witrEnabled) {
            val candidateNights = listOf(today.minusDays(1), today, tomorrow)
            val chosenWitr = candidateNights.firstNotNullOfOrNull { nightAnchor ->
                val witrWindow = sunnahCalculator.calculateWitrWindowStartingOn(prayerSettings, nightAnchor)
                val validation = sunnahCalculator.resolveTimeInsideOvernightWindow(
                    timeHHmm = sunnahSettings.witrTimeHHmm,
                    windowStart = witrWindow.startIsha,
                    windowEnd = witrWindow.endFajr,
                    windowNameAr = "صلاة الوتر"
                )
                val trigger = validation.candidateTime
                if (validation.isValid && trigger != null && trigger.toInstant().isAfter(nowInstant)) {
                    val dateKey = nightAnchor.format(ISO_DATE)
                    ScheduledSunnahAlarm(
                        slot = SunnahAlarmSlot.WITR,
                        triggerTime = trigger,
                        dateString = dateKey,
                        requestCode = SunnahAlarmSlot.WITR.requestCode,
                        dedupKey = buildDedupKey(SunnahAlarmSlot.WITR, dateKey)
                    )
                } else {
                    null
                }
            }
            chosenWitr?.let { result.add(it) }
        }

        // 4. Rawatib (Sunnah prayers tied to actual daily obligatory prayer times)
        if (sunnahSettings.rawatibEnabled) {
            val todayRaw = prayerCalculator.calculateRawForDate(prayerSettings, today)
            val tomorrowRaw = prayerCalculator.calculateRawForDate(prayerSettings, tomorrow)
            val dayAfterRaw = prayerCalculator.calculateRawForDate(prayerSettings, tomorrow.plusDays(1))

            fun addRawatib(
                enabled: Boolean,
                slot: SunnahAlarmSlot,
                todayCandidate: ZonedDateTime,
                todayUpperBound: ZonedDateTime,
                tomorrowCandidate: ZonedDateTime,
                tomorrowUpperBound: ZonedDateTime
            ) {
                if (!enabled) return
                val validToday = todayCandidate.toInstant().isAfter(nowInstant) &&
                    todayCandidate.toInstant().isBefore(todayUpperBound.toInstant())
                val validTomorrow = tomorrowCandidate.toInstant().isAfter(nowInstant) &&
                    tomorrowCandidate.toInstant().isBefore(tomorrowUpperBound.toInstant())

                val chosen = when {
                    validToday -> todayCandidate
                    validTomorrow -> tomorrowCandidate
                    else -> null
                } ?: return

                val dateKey = chosen.toLocalDate().format(ISO_DATE)
                result.add(
                    ScheduledSunnahAlarm(
                        slot = slot,
                        triggerTime = chosen,
                        dateString = dateKey,
                        requestCode = slot.requestCode,
                        dedupKey = buildDedupKey(slot, dateKey)
                    )
                )
            }

            addRawatib(
                enabled = sunnahSettings.rawatibFajrBefore,
                slot = SunnahAlarmSlot.RAWATIB_FAJR_BEFORE,
                todayCandidate = todayRaw.fajr.plusMinutes(5),
                todayUpperBound = todayRaw.sunrise,
                tomorrowCandidate = tomorrowRaw.fajr.plusMinutes(5),
                tomorrowUpperBound = tomorrowRaw.sunrise
            )
            addRawatib(
                enabled = sunnahSettings.rawatibDhuhrBefore,
                slot = SunnahAlarmSlot.RAWATIB_DHUHR_BEFORE,
                todayCandidate = todayRaw.dhuhr.plusMinutes(5),
                todayUpperBound = todayRaw.asr,
                tomorrowCandidate = tomorrowRaw.dhuhr.plusMinutes(5),
                tomorrowUpperBound = tomorrowRaw.asr
            )
            addRawatib(
                enabled = sunnahSettings.rawatibDhuhrAfter,
                slot = SunnahAlarmSlot.RAWATIB_DHUHR_AFTER,
                todayCandidate = todayRaw.dhuhr.plusMinutes(20),
                todayUpperBound = todayRaw.asr,
                tomorrowCandidate = tomorrowRaw.dhuhr.plusMinutes(20),
                tomorrowUpperBound = tomorrowRaw.asr
            )
            addRawatib(
                enabled = sunnahSettings.rawatibMaghribAfter,
                slot = SunnahAlarmSlot.RAWATIB_MAGHRIB_AFTER,
                todayCandidate = todayRaw.maghrib.plusMinutes(15),
                todayUpperBound = todayRaw.isha,
                tomorrowCandidate = tomorrowRaw.maghrib.plusMinutes(15),
                tomorrowUpperBound = tomorrowRaw.isha
            )
            addRawatib(
                enabled = sunnahSettings.rawatibIshaAfter,
                slot = SunnahAlarmSlot.RAWATIB_ISHA_AFTER,
                todayCandidate = todayRaw.isha.plusMinutes(15),
                todayUpperBound = tomorrowRaw.fajr,
                tomorrowCandidate = tomorrowRaw.isha.plusMinutes(15),
                tomorrowUpperBound = dayAfterRaw.fajr
            )
        }

        return result.sortedBy { it.triggerTime.toInstant() }
    }

    private fun planNextDuhaSlot(
        slot: SunnahAlarmSlot,
        timeHHmm: String,
        prayerSettings: PrayerSettings,
        sunnahCalculator: SunnahTimesCalculator,
        today: LocalDate,
        nowInstant: Instant
    ): ScheduledSunnahAlarm? {
        val candidateDays = listOf(today, today.plusDays(1))
        for (day in candidateDays) {
            val window = sunnahCalculator.calculateDuhaWindowForDate(prayerSettings, day)
            val validation = sunnahCalculator.validateDuhaManualTime(timeHHmm, window)
            val trigger = validation.candidateTime
            if (validation.isValid && trigger != null && trigger.toInstant().isAfter(nowInstant)) {
                val dateKey = day.format(ISO_DATE)
                return ScheduledSunnahAlarm(
                    slot = slot,
                    triggerTime = trigger,
                    dateString = dateKey,
                    requestCode = slot.requestCode,
                    dedupKey = buildDedupKey(slot, dateKey)
                )
            }
        }
        return null
    }
}
