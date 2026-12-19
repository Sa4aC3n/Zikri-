package com.example.tracker.domain

import com.example.prayer.domain.ArabicPrayerFormatter
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.chrono.HijrahChronology
import java.time.chrono.HijrahDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoField

/**
 * Annual Gregorian + Hijri calendar engine for "محاسبتي اليومية".
 * Accurately respects 28/29 (leap year)/30/31-day months across all 12 months and past/future years.
 */
object TrackerCalendarHelper {

    private val isoDateFormatter: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE

    private val gregorianMonthsAr = listOf(
        "يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
        "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"
    )

    private val arabicDaysOfWeek = mapOf(
        DayOfWeek.MONDAY to "الاثنين",
        DayOfWeek.TUESDAY to "الثلاثاء",
        DayOfWeek.WEDNESDAY to "الأربعاء",
        DayOfWeek.THURSDAY to "الخميس",
        DayOfWeek.FRIDAY to "الجمعة",
        DayOfWeek.SATURDAY to "السبت",
        DayOfWeek.SUNDAY to "الأحد"
    )

    fun formatDateKey(date: LocalDate): String = date.format(isoDateFormatter)

    fun parseDateKey(dateString: String): LocalDate = LocalDate.parse(dateString, isoDateFormatter)

    fun gregorianMonthNameAr(month: Int): String {
        return gregorianMonthsAr[(month - 1).coerceIn(0, 11)]
    }

    fun lengthOfMonth(year: Int, month: Int): Int {
        return YearMonth.of(year, month).lengthOfMonth()
    }

    fun dayInfo(date: LocalDate, hijriDayOffset: Int = 0): DayCalendarInfo {
        val shiftedForHijri = date.plusDays(hijriDayOffset.toLong())
        val hijri: HijrahDate = HijrahChronology.INSTANCE.date(shiftedForHijri)
        val hijriDay = hijri.get(ChronoField.DAY_OF_MONTH)
        val hijriMonth = hijri.get(ChronoField.MONTH_OF_YEAR)
        val hijriYear = hijri.get(ChronoField.YEAR)

        return DayCalendarInfo(
            date = date,
            dateString = formatDateKey(date),
            dayOfWeek = date.dayOfWeek,
            dayOfWeekAr = arabicDaysOfWeek[date.dayOfWeek] ?: "",
            isFriday = date.dayOfWeek == DayOfWeek.FRIDAY,
            isMonday = date.dayOfWeek == DayOfWeek.MONDAY,
            isThursday = date.dayOfWeek == DayOfWeek.THURSDAY,
            hijriDay = hijriDay,
            hijriMonth = hijriMonth,
            hijriYear = hijriYear,
            isWhiteDay = hijriDay in 13..15,
            isRamadan = hijriMonth == 9,
            gregorianDateAr = ArabicPrayerFormatter.formatGregorianDateAr(date),
            hijriDateAr = ArabicPrayerFormatter.formatHijriDateAr(date, hijriDayOffset)
        )
    }

    fun daysInMonth(year: Int, month: Int, hijriDayOffset: Int = 0): List<DayCalendarInfo> {
        val ym = YearMonth.of(year, month)
        return (1..ym.lengthOfMonth()).map { day ->
            dayInfo(LocalDate.of(year, month, day), hijriDayOffset)
        }
    }

    /**
     * Determines whether a task should be offered on the given date.
     * Fasting tasks appear strictly when relevant (Monday, Thursday, White Days 13-15, Ramadan)
     * or as voluntary optional tasks — never forced as daily obligations.
     */
    fun isTaskApplicableOnDate(task: TrackerTask, dayInfo: DayCalendarInfo): Boolean {
        return when (task.applicabilityRule) {
            TaskApplicabilityRule.DAILY -> true
            TaskApplicabilityRule.MONDAY_ONLY -> dayInfo.isMonday
            TaskApplicabilityRule.THURSDAY_ONLY -> dayInfo.isThursday
            TaskApplicabilityRule.WHITE_DAYS_ONLY -> dayInfo.isWhiteDay
            TaskApplicabilityRule.RAMADAN_ONLY -> dayInfo.isRamadan
            TaskApplicabilityRule.OPTIONAL_VOLUNTARY -> true
        }
    }
}
