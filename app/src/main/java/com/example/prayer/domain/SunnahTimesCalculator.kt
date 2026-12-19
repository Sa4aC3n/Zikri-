package com.example.prayer.domain

import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

/**
 * Pure domain Sharia-accurate calculator for Duha, Last Third of the Night (Qiyam),
 * and Witr windows, dynamically derived from actual daily prayer times.
 *
 * Legal windows enforced:
 * - Duha: begins 15 minutes AFTER sunrise (sun elevated a spear's height) and ends 10 minutes
 *   BEFORE Dhuhr/Zawāl (avoiding prohibited zenith time).
 * - Qiyam / Last Third: calculated dynamically from actual Maghrib -> next Fajr night duration
 *   (lastThirdStart = nextFajr - nightDuration / 3), never a hardcoded clock hour.
 * - Witr: strictly between Isha and next Fajr.
 */
class SunnahTimesCalculator(
    private val prayerCalculator: PrayerTimesCalculator = PrayerTimesCalculator()
) {

    fun calculateDuhaWindowForDate(
        settings: PrayerSettings,
        date: LocalDate
    ): DuhaLegalWindow {
        val raw = prayerCalculator.calculateRawForDate(settings, date)
        val start = raw.sunrise.plusMinutes(DUHA_START_AFTER_SUNRISE_MINUTES)
        val end = raw.dhuhr.minusMinutes(DUHA_END_BEFORE_DHUHR_MINUTES)
        val safeEnd = if (end.toInstant().isAfter(start.toInstant())) end else start.plusMinutes(15)
        val halfSeconds = Duration.between(start.toInstant(), safeEnd.toInstant()).seconds / 2L
        val mid = start.plusSeconds(halfSeconds)
        return DuhaLegalWindow(
            start = start,
            end = safeEnd,
            recommendedMidTime = mid
        )
    }

    /**
     * Calculates the night window starting at [maghribDate]'s Maghrib and ending at
     * [maghribDate + 1]'s Fajr.
     */
    fun calculateNightWindowStartingOn(
        settings: PrayerSettings,
        maghribDate: LocalDate
    ): NightQiyamWindow {
        val eveningRaw = prayerCalculator.calculateRawForDate(settings, maghribDate)
        val nextMorningRaw = prayerCalculator.calculateRawForDate(settings, maghribDate.plusDays(1))
        val nightStart = eveningRaw.maghrib
        val nightEnd = nextMorningRaw.fajr
        val totalDuration = Duration.between(nightStart.toInstant(), nightEnd.toInstant())
            .let { if (it.isNegative) Duration.ZERO else it }

        val halfSeconds = totalDuration.seconds / 2L
        val twoThirdsSeconds = (totalDuration.seconds * 2L) / 3L

        return NightQiyamWindow(
            nightStartMaghrib = nightStart,
            nightEndFajr = nightEnd,
            totalNightDuration = totalDuration,
            islamicMidnight = nightStart.plusSeconds(halfSeconds),
            lastThirdStart = nightStart.plusSeconds(twoThirdsSeconds)
        )
    }

    fun calculateWitrWindowStartingOn(
        settings: PrayerSettings,
        ishaDate: LocalDate
    ): WitrLegalWindow {
        val eveningRaw = prayerCalculator.calculateRawForDate(settings, ishaDate)
        val nextMorningRaw = prayerCalculator.calculateRawForDate(settings, ishaDate.plusDays(1))
        return WitrLegalWindow(
            startIsha = eveningRaw.isha,
            endFajr = nextMorningRaw.fajr
        )
    }

    /**
     * Returns the relevant active/upcoming Duha, Qiyam, and Witr windows for [nowInstant].
     * If [nowInstant] is before today's Fajr, the active night/Witr window belongs to yesterday's Maghrib/Isha.
     */
    fun calculateDailyWindows(
        settings: PrayerSettings,
        nowInstant: Instant = Instant.now()
    ): DailySunnahWindows {
        val zoneId = resolveZoneId(settings.timeZoneId)
        val nowZoned = nowInstant.atZone(zoneId)
        val today = nowZoned.toLocalDate()
        val todayRaw = prayerCalculator.calculateRawForDate(settings, today)

        val nightAnchorDate = if (nowInstant.isBefore(todayRaw.fajr.toInstant())) {
            today.minusDays(1)
        } else {
            today
        }

        val duhaDate = if (nowInstant.isAfter(todayRaw.dhuhr.toInstant())) {
            today.plusDays(1)
        } else {
            today
        }

        return DailySunnahWindows(
            duhaWindow = calculateDuhaWindowForDate(settings, duhaDate),
            nightQiyamWindow = calculateNightWindowStartingOn(settings, nightAnchorDate),
            witrWindow = calculateWitrWindowStartingOn(settings, nightAnchorDate)
        )
    }

    /**
     * Validates a manual "HH:mm" time strictly against [window].
     * Returns isValid = false if the time falls outside [window.start .. window.end].
     */
    fun validateDuhaManualTime(
        timeHHmm: String,
        window: DuhaLegalWindow
    ): SunnahTimeValidation {
        val parsed = parseLocalTimeOrNull(timeHHmm)
            ?: return SunnahTimeValidation(false, null, "تنسيق الوقت غير صالح.")
        val candidate = window.start.toLocalDate().atTime(parsed).atZone(window.start.zone)
        return if (window.contains(candidate)) {
            SunnahTimeValidation(true, candidate, null)
        } else {
            val rangeAr = "${ArabicPrayerFormatter.formatTime12HourAr(window.start)} – ${ArabicPrayerFormatter.formatTime12HourAr(window.end)}"
            SunnahTimeValidation(
                isValid = false,
                candidateTime = candidate,
                reasonAr = "الوقت المختار خارج نافذة صلاة الضحى الشرعية ($rangeAr) ولن يُرسل تنبيه خارجها."
            )
        }
    }

    /**
     * Resolves & validates a manual "HH:mm" time inside an overnight window (such as Qiyam [maghrib..fajr]
     * or Witr [isha..fajr]), testing both evening date and post-midnight next date.
     */
    fun resolveTimeInsideOvernightWindow(
        timeHHmm: String,
        windowStart: ZonedDateTime,
        windowEnd: ZonedDateTime,
        windowNameAr: String
    ): SunnahTimeValidation {
        val parsed = parseLocalTimeOrNull(timeHHmm)
            ?: return SunnahTimeValidation(false, null, "تنسيق الوقت غير صالح.")

        val eveningCandidate = windowStart.toLocalDate().atTime(parsed).atZone(windowStart.zone)
        val morningCandidate = windowEnd.toLocalDate().atTime(parsed).atZone(windowEnd.zone)

        val validCandidate = listOf(eveningCandidate, morningCandidate).firstOrNull { c ->
            val inst = c.toInstant()
            !inst.isBefore(windowStart.toInstant()) && !inst.isAfter(windowEnd.toInstant())
        }

        return if (validCandidate != null) {
            SunnahTimeValidation(true, validCandidate, null)
        } else {
            val rangeAr = "${ArabicPrayerFormatter.formatTime12HourAr(windowStart)} – ${ArabicPrayerFormatter.formatTime12HourAr(windowEnd)}"
            SunnahTimeValidation(
                isValid = false,
                candidateTime = eveningCandidate,
                reasonAr = "الوقت المختار خارج نافذة $windowNameAr الشرعية ($rangeAr) ولن يُرسل تنبيه خارجها."
            )
        }
    }

    /**
     * Computes the exact Qiyam trigger time inside [nightWindow] according to [sunnahSettings].
     * Never produces a trigger outside [nightStartMaghrib .. nightEndFajr].
     */
    fun resolveQiyamTriggerTime(
        sunnahSettings: SunnahReminderSettings,
        nightWindow: NightQiyamWindow
    ): SunnahTimeValidation {
        return when (sunnahSettings.qiyamMode) {
            QiyamReminderMode.AT_LAST_THIRD_START -> {
                SunnahTimeValidation(true, nightWindow.lastThirdStart, null)
            }
            QiyamReminderMode.BEFORE_LAST_THIRD -> {
                val offset = sunnahSettings.qiyamMinutesBeforeLastThird.coerceIn(5, 120).toLong()
                val candidate = nightWindow.lastThirdStart.minusMinutes(offset)
                if (nightWindow.contains(candidate)) {
                    SunnahTimeValidation(true, candidate, null)
                } else {
                    SunnahTimeValidation(true, nightWindow.nightStartMaghrib, null)
                }
            }
            QiyamReminderMode.CUSTOM_TIME -> {
                resolveTimeInsideOvernightWindow(
                    timeHHmm = sunnahSettings.qiyamCustomTimeHHmm,
                    windowStart = nightWindow.nightStartMaghrib,
                    windowEnd = nightWindow.nightEndFajr,
                    windowNameAr = "قيام الليل"
                )
            }
        }
    }

    companion object {
        const val DUHA_START_AFTER_SUNRISE_MINUTES = 15L
        const val DUHA_END_BEFORE_DHUHR_MINUTES = 10L

        fun parseLocalTimeOrNull(timeHHmm: String): LocalTime? {
            val parts = timeHHmm.trim().split(":")
            if (parts.size != 2) return null
            val h = parts[0].toIntOrNull() ?: return null
            val m = parts[1].toIntOrNull() ?: return null
            if (h !in 0..23 || m !in 0..59) return null
            return LocalTime.of(h, m)
        }

        fun formatTimeHHmm(time: ZonedDateTime): String {
            return String.format(java.util.Locale.US, "%02d:%02d", time.hour, time.minute)
        }

        fun resolveZoneId(timeZoneId: String): ZoneId {
            return try {
                ZoneId.of(timeZoneId)
            } catch (_: Exception) {
                ZoneId.of(PrayerSettings.DEFAULT_EGYPT_TIMEZONE)
            }
        }
    }
}
