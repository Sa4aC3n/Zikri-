package com.example.fasting.domain

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.chrono.HijrahChronology
import java.time.chrono.HijrahDate
import java.time.temporal.ChronoField

/**
 * Pure domain Hijri Calendar & Voluntary Fasting Engine.
 * - Supports all Hijri months & years offline via java.time.chrono.HijrahChronology.
 * - Supports +/-2 day Hijri sight correction consistently across grid & reminders.
 * - Highlights Mondays, Thursdays, and White Days (13, 14, 15) + detects overlaps cleanly.
 * - Respects Sharia rules by excluding Eid al-Fitr (1 Shawwal), Eid al-Adha (10 Dhu al-Hijjah),
 *   Days of Tashriq (11-13 Dhu al-Hijjah), and obligatory Ramadan days from voluntary reminders.
 */
object FastingCalendarEngine {

    private val hijriMonthNamesAr = listOf(
        "محرم", "صفر", "ربيع الأول", "ربيع الآخر",
        "جمادى الأولى", "جمادى الآخرة", "رجب", "شعبان",
        "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
    )

    private val arabicWeekdays = mapOf(
        DayOfWeek.SUNDAY to "الأحد",
        DayOfWeek.MONDAY to "الاثنين",
        DayOfWeek.TUESDAY to "الثلاثاء",
        DayOfWeek.WEDNESDAY to "الأربعاء",
        DayOfWeek.THURSDAY to "الخميس",
        DayOfWeek.FRIDAY to "الجمعة",
        DayOfWeek.SATURDAY to "السبت"
    )

    fun hijriMonthNameAr(hijriMonth: Int): String {
        return hijriMonthNamesAr[(hijriMonth - 1).coerceIn(0, 11)]
    }

    fun hijriDateForGregorian(gregorianDate: LocalDate, hijriDayOffset: Int = 0): HijrahDate {
        val clamped = hijriDayOffset.coerceIn(-2, 2)
        return HijrahChronology.INSTANCE.date(gregorianDate.plusDays(clamped.toLong()))
    }

    fun currentHijriMonthYear(
        today: LocalDate = LocalDate.now(),
        hijriDayOffset: Int = 0
    ): HijriMonthYear {
        val h = hijriDateForGregorian(today, hijriDayOffset)
        val yr = h.get(ChronoField.YEAR)
        val mo = h.get(ChronoField.MONTH_OF_YEAR)
        return HijriMonthYear(yr, mo, hijriMonthNameAr(mo))
    }

    fun nextHijriMonth(current: HijriMonthYear): HijriMonthYear {
        val (y, m) = if (current.hijriMonth == 12) (current.hijriYear + 1) to 1 else current.hijriYear to (current.hijriMonth + 1)
        return HijriMonthYear(y, m, hijriMonthNameAr(m))
    }

    fun previousHijriMonth(current: HijriMonthYear): HijriMonthYear {
        val (y, m) = if (current.hijriMonth == 1) (current.hijriYear - 1) to 12 else current.hijriYear to (current.hijriMonth - 1)
        return HijriMonthYear(y, m, hijriMonthNameAr(m))
    }

    fun evaluateGregorianDate(
        gregorianDate: LocalDate,
        hijriDayOffset: Int = 0,
        today: LocalDate = LocalDate.now()
    ): FastingCalendarDay {
        val hijri = hijriDateForGregorian(gregorianDate, hijriDayOffset)
        val hYear = hijri.get(ChronoField.YEAR)
        val hMonth = hijri.get(ChronoField.MONTH_OF_YEAR)
        val hDay = hijri.get(ChronoField.DAY_OF_MONTH)
        val monthName = hijriMonthNameAr(hMonth)

        val isRamadan = hMonth == 9
        val isEidFitr = hMonth == 10 && hDay == 1
        val isEidAdhaOrTashriq = hMonth == 12 && hDay in 10..13
        val isForbidden = isEidFitr || isEidAdhaOrTashriq

        val isMonday = gregorianDate.dayOfWeek == DayOfWeek.MONDAY
        val isThursday = gregorianDate.dayOfWeek == DayOfWeek.THURSDAY
        // White Days are 13, 14, 15 of Hijri month (excluding 13 Dhu al-Hijjah which is Tashriq)
        val isWhiteDay = hDay in 13..15 && !isForbidden

        val occasions = linkedSetOf<FastingOccasion>()
        if (isForbidden) {
            occasions.add(FastingOccasion.EID_OR_TASHRIQ)
        } else if (isRamadan) {
            occasions.add(FastingOccasion.RAMADAN)
        } else {
            if (isMonday) occasions.add(FastingOccasion.MONDAY)
            if (isThursday) occasions.add(FastingOccasion.THURSDAY)
            if (isWhiteDay) occasions.add(FastingOccasion.WHITE_DAY)
        }

        return FastingCalendarDay(
            gregorianDate = gregorianDate,
            hijriYear = hYear,
            hijriMonth = hMonth,
            hijriDay = hDay,
            hijriMonthNameAr = monthName,
            dayOfWeekAr = arabicWeekdays[gregorianDate.dayOfWeek] ?: "",
            isToday = gregorianDate == today,
            isMonday = isMonday,
            isThursday = isThursday,
            isWhiteDay = isWhiteDay,
            isRamadan = isRamadan,
            isForbiddenFastingDay = isForbidden,
            occasions = occasions
        )
    }

    /**
     * Builds the complete Hijri month (exact 29 or 30 days) for [hijriYear]/[hijriMonth],
     * applying [hijriDayOffset] cleanly so Gregorian dates align with local moon sighting.
     */
    fun buildHijriMonthDays(
        hijriYear: Int,
        hijriMonth: Int,
        hijriDayOffset: Int = 0,
        today: LocalDate = LocalDate.now()
    ): List<FastingCalendarDay> {
        val clamped = hijriDayOffset.coerceIn(-2, 2)
        val firstOfMonth = HijrahDate.of(hijriYear, hijriMonth, 1)
        val monthLength = firstOfMonth.lengthOfMonth()
        val firstGregorian = LocalDate.from(firstOfMonth).minusDays(clamped.toLong())

        return (0 until monthLength).map { dayOffset ->
            evaluateGregorianDate(
                gregorianDate = firstGregorian.plusDays(dayOffset.toLong()),
                hijriDayOffset = clamped,
                today = today
            )
        }
    }

    /**
     * Returns upcoming recommended voluntary fasting days starting from [fromDate] (exclusive of past days)
     * across the next [lookaheadDays] days.
     */
    fun upcomingRecommendedFastingDays(
        fromDate: LocalDate = LocalDate.now(),
        hijriDayOffset: Int = 0,
        lookaheadDays: Int = 35,
        maxResults: Int = 10
    ): List<FastingCalendarDay> {
        val results = mutableListOf<FastingCalendarDay>()
        for (i in 0..lookaheadDays) {
            val d = fromDate.plusDays(i.toLong())
            val info = evaluateGregorianDate(d, hijriDayOffset, today = fromDate)
            if (info.isRecommendedVoluntaryFastingDay) {
                results.add(info)
                if (results.size >= maxResults) break
            }
        }
        return results
    }
}
