package com.example.prayer.domain

import com.batoulapps.adhan.CalculationMethod
import com.batoulapps.adhan.CalculationParameters
import com.batoulapps.adhan.Coordinates
import com.batoulapps.adhan.HighLatitudeRule
import com.batoulapps.adhan.Madhab
import com.batoulapps.adhan.PrayerTimes
import com.batoulapps.adhan.data.DateComponents
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.temporal.ChronoUnit

/**
 * Pure domain Prayer Times calculation engine powered by Batoul Apps Adhan library.
 * - Completely decoupled from Android UI / Context.
 * - Handles timezone & Egypt DST (Africa/Cairo) accurately via java.time.ZoneId.
 * - Keeps Sunrise clearly separated as a non-obligatory time marker.
 */
class PrayerTimesCalculator {

    data class DailyRawTimes(
        val date: LocalDate,
        val fajr: ZonedDateTime,
        val sunrise: ZonedDateTime,
        val dhuhr: ZonedDateTime,
        val asr: ZonedDateTime,
        val maghrib: ZonedDateTime,
        val isha: ZonedDateTime
    )

    fun calculateRawForDate(
        settings: PrayerSettings,
        date: LocalDate
    ): DailyRawTimes {
        val zoneId = resolveZoneId(settings.timeZoneId)
        val coordinates = Coordinates(settings.latitude, settings.longitude)
        val dateComponents = DateComponents(date.year, date.monthValue, date.dayOfMonth)
        val params = buildCalculationParameters(settings)

        val prayerTimes = PrayerTimes(coordinates, dateComponents, params)

        return DailyRawTimes(
            date = date,
            fajr = prayerTimes.fajr.toInstant().atZone(zoneId).truncatedTo(ChronoUnit.SECONDS),
            sunrise = prayerTimes.sunrise.toInstant().atZone(zoneId).truncatedTo(ChronoUnit.SECONDS),
            dhuhr = prayerTimes.dhuhr.toInstant().atZone(zoneId).truncatedTo(ChronoUnit.SECONDS),
            asr = prayerTimes.asr.toInstant().atZone(zoneId).truncatedTo(ChronoUnit.SECONDS),
            maghrib = prayerTimes.maghrib.toInstant().atZone(zoneId).truncatedTo(ChronoUnit.SECONDS),
            isha = prayerTimes.isha.toInstant().atZone(zoneId).truncatedTo(ChronoUnit.SECONDS)
        )
    }

    fun calculateSchedule(
        settings: PrayerSettings,
        nowInstant: Instant = Instant.now(),
        hijriDayOffset: Int = 0
    ): PrayerDaySchedule {
        val zoneId = resolveZoneId(settings.timeZoneId)
        val now = nowInstant.atZone(zoneId)
        val today = now.toLocalDate()

        val todayTimes = calculateRawForDate(settings, today)
        val tomorrowTimes = calculateRawForDate(settings, today.plusDays(1))

        val nextStatus = resolveNextPrayerStatus(
            now = now,
            today = todayTimes,
            tomorrow = tomorrowTimes
        )

        val entries = listOf(
            PrayerEntry(
                type = PrayerType.FAJR,
                time = todayTimes.fajr,
                adjustmentMinutes = settings.adjustments.fajr,
                isCurrentObligatory = nextStatus.currentObligatoryPrayer == PrayerType.FAJR,
                isNextObligatory = !nextStatus.isTomorrow && nextStatus.nextPrayer == PrayerType.FAJR
            ),
            PrayerEntry(
                type = PrayerType.SUNRISE,
                time = todayTimes.sunrise,
                adjustmentMinutes = settings.adjustments.sunrise,
                isCurrentObligatory = false,
                isNextObligatory = false
            ),
            PrayerEntry(
                type = PrayerType.DHUHR,
                time = todayTimes.dhuhr,
                adjustmentMinutes = settings.adjustments.dhuhr,
                isCurrentObligatory = nextStatus.currentObligatoryPrayer == PrayerType.DHUHR,
                isNextObligatory = !nextStatus.isTomorrow && nextStatus.nextPrayer == PrayerType.DHUHR
            ),
            PrayerEntry(
                type = PrayerType.ASR,
                time = todayTimes.asr,
                adjustmentMinutes = settings.adjustments.asr,
                isCurrentObligatory = nextStatus.currentObligatoryPrayer == PrayerType.ASR,
                isNextObligatory = !nextStatus.isTomorrow && nextStatus.nextPrayer == PrayerType.ASR
            ),
            PrayerEntry(
                type = PrayerType.MAGHRIB,
                time = todayTimes.maghrib,
                adjustmentMinutes = settings.adjustments.maghrib,
                isCurrentObligatory = nextStatus.currentObligatoryPrayer == PrayerType.MAGHRIB,
                isNextObligatory = !nextStatus.isTomorrow && nextStatus.nextPrayer == PrayerType.MAGHRIB
            ),
            PrayerEntry(
                type = PrayerType.ISHA,
                time = todayTimes.isha,
                adjustmentMinutes = settings.adjustments.isha,
                isCurrentObligatory = nextStatus.currentObligatoryPrayer == PrayerType.ISHA,
                isNextObligatory = !nextStatus.isTomorrow && nextStatus.nextPrayer == PrayerType.ISHA
            )
        )

        return PrayerDaySchedule(
            date = today,
            timeZoneId = zoneId.id,
            gregorianDateAr = ArabicPrayerFormatter.formatGregorianDateAr(today),
            hijriDateAr = ArabicPrayerFormatter.formatHijriDateAr(today, hijriDayOffset),
            fajr = todayTimes.fajr,
            sunrise = todayTimes.sunrise,
            dhuhr = todayTimes.dhuhr,
            asr = todayTimes.asr,
            maghrib = todayTimes.maghrib,
            isha = todayTimes.isha,
            entries = entries,
            nextPrayerStatus = nextStatus
        )
    }

    internal fun resolveNextPrayerStatus(
        now: ZonedDateTime,
        today: DailyRawTimes,
        tomorrow: DailyRawTimes
    ): NextPrayerStatus {
        val nowInst = now.toInstant()
        return when {
            nowInst.isBefore(today.fajr.toInstant()) -> NextPrayerStatus(
                nextPrayer = PrayerType.FAJR,
                nextPrayerTime = today.fajr,
                isTomorrow = false,
                currentObligatoryPrayer = PrayerType.ISHA,
                lastEnteredObligatoryPrayer = PrayerType.ISHA,
                upcomingSunriseTime = null
            )
            nowInst.isBefore(today.sunrise.toInstant()) -> NextPrayerStatus(
                nextPrayer = PrayerType.DHUHR,
                nextPrayerTime = today.dhuhr,
                isTomorrow = false,
                currentObligatoryPrayer = PrayerType.FAJR,
                lastEnteredObligatoryPrayer = PrayerType.FAJR,
                upcomingSunriseTime = today.sunrise
            )
            nowInst.isBefore(today.dhuhr.toInstant()) -> NextPrayerStatus(
                nextPrayer = PrayerType.DHUHR,
                nextPrayerTime = today.dhuhr,
                isTomorrow = false,
                currentObligatoryPrayer = null, // Fajr time ended at sunrise; Dhuha period
                lastEnteredObligatoryPrayer = PrayerType.FAJR,
                upcomingSunriseTime = null
            )
            nowInst.isBefore(today.asr.toInstant()) -> NextPrayerStatus(
                nextPrayer = PrayerType.ASR,
                nextPrayerTime = today.asr,
                isTomorrow = false,
                currentObligatoryPrayer = PrayerType.DHUHR,
                lastEnteredObligatoryPrayer = PrayerType.DHUHR,
                upcomingSunriseTime = null
            )
            nowInst.isBefore(today.maghrib.toInstant()) -> NextPrayerStatus(
                nextPrayer = PrayerType.MAGHRIB,
                nextPrayerTime = today.maghrib,
                isTomorrow = false,
                currentObligatoryPrayer = PrayerType.ASR,
                lastEnteredObligatoryPrayer = PrayerType.ASR,
                upcomingSunriseTime = null
            )
            nowInst.isBefore(today.isha.toInstant()) -> NextPrayerStatus(
                nextPrayer = PrayerType.ISHA,
                nextPrayerTime = today.isha,
                isTomorrow = false,
                currentObligatoryPrayer = PrayerType.MAGHRIB,
                lastEnteredObligatoryPrayer = PrayerType.MAGHRIB,
                upcomingSunriseTime = null
            )
            else -> NextPrayerStatus(
                nextPrayer = PrayerType.FAJR,
                nextPrayerTime = tomorrow.fajr,
                isTomorrow = true,
                currentObligatoryPrayer = PrayerType.ISHA,
                lastEnteredObligatoryPrayer = PrayerType.ISHA,
                upcomingSunriseTime = null
            )
        }
    }

    private fun buildCalculationParameters(settings: PrayerSettings): CalculationParameters {
        val method = when (settings.calculationMethod) {
            CalculationMethodOption.EGYPTIAN -> CalculationMethod.EGYPTIAN
            CalculationMethodOption.UMM_AL_QURA -> CalculationMethod.UMM_AL_QURA
            CalculationMethodOption.MUSLIM_WORLD_LEAGUE -> CalculationMethod.MUSLIM_WORLD_LEAGUE
            CalculationMethodOption.KARACHI -> CalculationMethod.KARACHI
            CalculationMethodOption.DUBAI -> CalculationMethod.DUBAI
            CalculationMethodOption.KUWAIT -> CalculationMethod.KUWAIT
            CalculationMethodOption.QATAR -> CalculationMethod.QATAR
            CalculationMethodOption.NORTH_AMERICA -> CalculationMethod.NORTH_AMERICA
        }

        return method.parameters.apply {
            madhab = when (settings.madhab) {
                MadhabOption.SHAFI -> Madhab.SHAFI
                MadhabOption.HANAFI -> Madhab.HANAFI
            }
            highLatitudeRule = if (kotlin.math.abs(settings.latitude) > 48.0) {
                HighLatitudeRule.SEVENTH_OF_THE_NIGHT
            } else {
                HighLatitudeRule.MIDDLE_OF_THE_NIGHT
            }
            adjustments.fajr = settings.adjustments.fajr
            adjustments.sunrise = settings.adjustments.sunrise
            adjustments.dhuhr = settings.adjustments.dhuhr
            adjustments.asr = settings.adjustments.asr
            adjustments.maghrib = settings.adjustments.maghrib
            adjustments.isha = settings.adjustments.isha
        }
    }

    private fun resolveZoneId(timeZoneId: String): ZoneId {
        return try {
            ZoneId.of(timeZoneId)
        } catch (e: Exception) {
            ZoneId.of(PrayerSettings.DEFAULT_EGYPT_TIMEZONE)
        }
    }
}
