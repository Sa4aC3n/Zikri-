package com.example

import com.example.tracker.domain.DailyTrackerEntry
import com.example.tracker.domain.DefaultTrackerCatalog
import com.example.tracker.domain.EntryStatus
import com.example.tracker.domain.PrayerAttendanceChoice
import com.example.tracker.domain.TrackerCalendarHelper
import com.example.tracker.domain.TrackerStatsCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class TrackerStatsAndCalendarTest {

    @Test
    fun `default catalog has 6 categories 40 tasks unique ids non-penalizing fasting and private charity`() {
        val categories = DefaultTrackerCatalog.defaultCategories
        val tasks = DefaultTrackerCatalog.defaultTasks

        assertEquals(6, categories.size)
        assertEquals(40, tasks.size)
        assertEquals(categories.size, categories.map { it.id }.toSet().size)
        assertEquals(tasks.size, tasks.map { it.id }.toSet().size)

        val categoryIds = categories.map { it.id }.toSet()
        assertTrue(tasks.all { it.categoryId in categoryIds })

        // Every fasting task must NOT count toward daily denominator
        val fastingTasks = tasks.filter { it.categoryId == DefaultTrackerCatalog.CAT_FASTING }
        assertEquals(5, fastingTasks.size)
        assertTrue("No fasting task may penalize daily score", fastingTasks.none { it.countsTowardDenominator })

        // Charity task must have private amount enabled
        val charityTask = tasks.first { it.id == DefaultTrackerCatalog.TASK_GOOD_CHARITY }
        assertTrue(charityTask.isPrivateAmount)
    }

    @Test
    fun `calendar accurately handles all 12 months and leap year February 28 vs 29 days`() {
        // Non-leap year 2026
        val expected2026 = listOf(31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31)
        for (month in 1..12) {
            val days = TrackerCalendarHelper.daysInMonth(2026, month)
            assertEquals("Month $month of 2026", expected2026[month - 1], days.size)
        }

        // Leap years 2024 and 2028 must have 29 days in February
        val feb2024 = TrackerCalendarHelper.daysInMonth(2024, 2)
        assertEquals(29, feb2024.size)
        assertEquals("2024-02-29", feb2024.last().dateString)

        val feb2028 = TrackerCalendarHelper.daysInMonth(2028, 2)
        assertEquals(29, feb2028.size)
        assertEquals("2028-02-29", feb2028.last().dateString)
    }

    @Test
    fun `calendar detects Friday Monday Thursday White Days and Ramadan applicability rules`() {
        val tasks = DefaultTrackerCatalog.defaultTasks
        val monTask = tasks.first { it.id == DefaultTrackerCatalog.TASK_FASTING_MONDAY }
        val thuTask = tasks.first { it.id == DefaultTrackerCatalog.TASK_FASTING_THURSDAY }
        val whiteTask = tasks.first { it.id == DefaultTrackerCatalog.TASK_FASTING_WHITE_DAYS }
        val ramadanTask = tasks.first { it.id == DefaultTrackerCatalog.TASK_FASTING_RAMADAN }

        // 2026-01-16 is a Friday
        val friday = TrackerCalendarHelper.dayInfo(LocalDate.of(2026, 1, 16))
        assertTrue(friday.isFriday)
        assertFalse(TrackerCalendarHelper.isTaskApplicableOnDate(monTask, friday))
        assertFalse(TrackerCalendarHelper.isTaskApplicableOnDate(thuTask, friday))

        // 2026-01-19 is a Monday
        val monday = TrackerCalendarHelper.dayInfo(LocalDate.of(2026, 1, 19))
        assertTrue(monday.isMonday)
        assertTrue(TrackerCalendarHelper.isTaskApplicableOnDate(monTask, monday))
        assertFalse(TrackerCalendarHelper.isTaskApplicableOnDate(thuTask, monday))

        // 2026-01-22 is a Thursday
        val thursday = TrackerCalendarHelper.dayInfo(LocalDate.of(2026, 1, 22))
        assertTrue(thursday.isThursday)
        assertTrue(TrackerCalendarHelper.isTaskApplicableOnDate(thuTask, thursday))

        // Find a White Day (Hijri 13, 14, or 15) and a Ramadan day within 2026
        val year2026Days = (1..12).flatMap { TrackerCalendarHelper.daysInMonth(2026, it) }
        val whiteDay = year2026Days.first { it.isWhiteDay }
        val nonWhiteDay = year2026Days.first { !it.isWhiteDay }
        assertTrue(TrackerCalendarHelper.isTaskApplicableOnDate(whiteTask, whiteDay))
        assertFalse(TrackerCalendarHelper.isTaskApplicableOnDate(whiteTask, nonWhiteDay))

        val ramadanDay = year2026Days.first { it.isRamadan }
        val nonRamadanDay = year2026Days.first { !it.isRamadan }
        assertTrue(TrackerCalendarHelper.isTaskApplicableOnDate(ramadanTask, ramadanDay))
        assertFalse(TrackerCalendarHelper.isTaskApplicableOnDate(ramadanTask, nonRamadanDay))
    }

    @Test
    fun `daily stats distinguish completed incomplete unrecorded and exclude fasting from denominator`() {
        val categories = DefaultTrackerCatalog.defaultCategories
        val tasks = DefaultTrackerCatalog.defaultTasks
        val date = LocalDate.of(2026, 1, 19) // Monday (Monday fasting task is applicable)
        val dateKey = TrackerCalendarHelper.formatDateKey(date)

        // Complete all eligible daily tasks EXCEPT:
        // - Dhuhr marked INCOMPLETE (NOT_PRAYED)
        // - Asr left UNRECORDED
        // - Fasting tasks left UNRECORDED (must NOT reduce percentage!)
        val eligibleTasks = tasks.filter { it.countsTowardDenominator }
        val entries = mutableListOf<DailyTrackerEntry>()
        for (task in eligibleTasks) {
            when (task.id) {
                DefaultTrackerCatalog.TASK_PRAYER_DHUHR -> entries.add(
                    DailyTrackerEntry(
                        dateString = dateKey,
                        year = date.year,
                        month = date.monthValue,
                        dayOfMonth = date.dayOfMonth,
                        taskId = task.id,
                        status = EntryStatus.INCOMPLETE,
                        selectedChoice = PrayerAttendanceChoice.NOT_PRAYED.name
                    )
                )
                DefaultTrackerCatalog.TASK_PRAYER_ASR -> {
                    // Intentionally unrecorded!
                }
                DefaultTrackerCatalog.TASK_GOOD_CHARITY -> entries.add(
                    DailyTrackerEntry(
                        dateString = dateKey,
                        year = date.year,
                        month = date.monthValue,
                        dayOfMonth = date.dayOfMonth,
                        taskId = task.id,
                        status = EntryStatus.COMPLETED,
                        quantityValue = 150.0,
                        quantityUnit = "ج.م"
                    )
                )
                else -> entries.add(
                    DailyTrackerEntry(
                        dateString = dateKey,
                        year = date.year,
                        month = date.monthValue,
                        dayOfMonth = date.dayOfMonth,
                        taskId = task.id,
                        status = EntryStatus.COMPLETED
                    )
                )
            }
        }

        // 1. Privacy default: charity amount strictly hidden
        val privateStats = TrackerStatsCalculator.calculateDailyStats(
            date = date,
            categories = categories,
            tasks = tasks,
            dayEntries = entries,
            showCharityAmountInStats = false
        )
        assertEquals(eligibleTasks.size, privateStats.eligibleDenominatorCount)
        assertEquals(eligibleTasks.size - 2, privateStats.completedCount)
        assertEquals(1, privateStats.incompleteCount)
        assertEquals(1, privateStats.unrecordedCount)
        assertNull("Charity amount must be strictly hidden by default", privateStats.visibleCharityAmount)

        // 2. When user explicitly opts in, charity total becomes visible
        val optedInStats = TrackerStatsCalculator.calculateDailyStats(
            date = date,
            categories = categories,
            tasks = tasks,
            dayEntries = entries,
            showCharityAmountInStats = true
        )
        assertEquals(150.0, optedInStats.visibleCharityAmount!!, 0.001)

        // 3. Completing voluntary Monday fasting adds positively without inflating denominator
        val withFastingEntries = entries + DailyTrackerEntry(
            dateString = dateKey,
            year = date.year,
            month = date.monthValue,
            dayOfMonth = date.dayOfMonth,
            taskId = DefaultTrackerCatalog.TASK_FASTING_MONDAY,
            status = EntryStatus.COMPLETED
        )
        val withFastingStats = TrackerStatsCalculator.calculateDailyStats(
            date = date,
            categories = categories,
            tasks = tasks,
            dayEntries = withFastingEntries
        )
        assertEquals(eligibleTasks.size, withFastingStats.eligibleDenominatorCount)
        assertEquals(1, withFastingStats.optionalCompletedCount)
        assertEquals(privateStats.completedCount + 1, withFastingStats.completedCount)
    }

    @Test
    fun `monthly and annual stats aggregate across multiple months accurately`() {
        val categories = DefaultTrackerCatalog.defaultCategories
        val tasks = DefaultTrackerCatalog.defaultTasks

        val janDay = LocalDate.of(2026, 1, 10)
        val febDay = LocalDate.of(2026, 2, 14)

        val yearEntries = listOf(
            // Jan 10: 2 completed prayers
            DailyTrackerEntry(
                dateString = "2026-01-10", year = 2026, month = 1, dayOfMonth = 10,
                taskId = DefaultTrackerCatalog.TASK_PRAYER_FAJR, status = EntryStatus.COMPLETED,
                selectedChoice = PrayerAttendanceChoice.MOSQUE_JAMAAT.name
            ),
            DailyTrackerEntry(
                dateString = "2026-01-10", year = 2026, month = 1, dayOfMonth = 10,
                taskId = DefaultTrackerCatalog.TASK_PRAYER_DHUHR, status = EntryStatus.COMPLETED,
                selectedChoice = PrayerAttendanceChoice.HOME_JAMAAT.name
            ),
            // Feb 14: 1 completed prayer + 1 completed Quran tilawah
            DailyTrackerEntry(
                dateString = "2026-02-14", year = 2026, month = 2, dayOfMonth = 14,
                taskId = DefaultTrackerCatalog.TASK_PRAYER_FAJR, status = EntryStatus.COMPLETED,
                selectedChoice = PrayerAttendanceChoice.INDIVIDUAL.name
            ),
            DailyTrackerEntry(
                dateString = "2026-02-14", year = 2026, month = 2, dayOfMonth = 14,
                taskId = DefaultTrackerCatalog.TASK_QURAN_TILAWAH, status = EntryStatus.COMPLETED,
                quantityValue = 10.0, quantityUnit = "صفحة"
            )
        )

        val janStats = TrackerStatsCalculator.calculateMonthlyStats(
            year = 2026, month = 1, categories = categories, tasks = tasks,
            monthEntries = yearEntries.filter { it.month == 1 }
        )
        assertEquals(31, janStats.totalDaysInMonth)
        assertEquals(1, janStats.loggedDaysCount)
        assertEquals(2, janStats.totalCompletedTasks)
        assertEquals(janDay, janStats.bestDay)

        val febStats = TrackerStatsCalculator.calculateMonthlyStats(
            year = 2026, month = 2, categories = categories, tasks = tasks,
            monthEntries = yearEntries.filter { it.month == 2 }
        )
        assertEquals(28, febStats.totalDaysInMonth)
        assertEquals(1, febStats.loggedDaysCount)
        assertEquals(2, febStats.totalCompletedTasks)
        assertEquals(febDay, febStats.bestDay)

        val annualStats = TrackerStatsCalculator.calculateAnnualStats(
            year = 2026, categories = categories, tasks = tasks, yearEntries = yearEntries
        )
        assertEquals(12, annualStats.monthlyBreakdown.size)
        assertEquals(2, annualStats.activeMonthsCount)
        assertEquals(2, annualStats.totalLoggedDays)
        assertEquals(4, annualStats.totalCompletedTasks)
        assertNotNull(annualStats.topCategory)
        assertEquals(DefaultTrackerCatalog.CAT_PRAYER, annualStats.topCategory!!.categoryId)
    }
}
