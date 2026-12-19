package com.example.tracker.domain

import java.time.LocalDate
import java.time.YearMonth

/**
 * Pure, non-judgmental statistics engine for "محاسبتي اليومية".
 * - Strictly distinguishes COMPLETED, INCOMPLETE, and UNRECORDED.
 * - Never counts non-applicable or optional/fasting tasks against the user's denominator.
 * - Strictly hides private charity amounts unless explicitly enabled by user.
 */
object TrackerStatsCalculator {

    fun calculateDailyStats(
        date: LocalDate,
        categories: List<TrackerCategory>,
        tasks: List<TrackerTask>,
        dayEntries: List<DailyTrackerEntry>,
        hijriDayOffset: Int = 0,
        showCharityAmountInStats: Boolean = false
    ): DailySummaryStats {
        val dayInfo = TrackerCalendarHelper.dayInfo(date, hijriDayOffset)
        val entriesByTask = dayEntries.groupBy { it.taskId }

        val activeCategories = categories
            .filter { it.isEnabled && !it.isArchived }
            .sortedBy { it.sortOrder }
        val activeCategoryIds = activeCategories.map { it.id }.toSet()

        // Active tasks applicable on this date
        val applicableTasks = tasks
            .filter { task ->
                task.isEnabled &&
                    !task.isArchived &&
                    task.categoryId in activeCategoryIds &&
                    TrackerCalendarHelper.isTaskApplicableOnDate(task, dayInfo)
            }
            .sortedBy { it.sortOrder }

        var eligibleCompleted = 0
        var optionalCompleted = 0
        var incompleteCount = 0
        var unrecordedCount = 0
        var eligibleDenominator = 0

        val categoryStatsList = activeCategories.map { cat ->
            val catTasks = applicableTasks.filter { it.categoryId == cat.id }
            var catCompletedEligible = 0
            var catCompletedTotal = 0
            var catIncomplete = 0
            var catUnrecorded = 0
            var catEligibleDenom = 0

            for (task in catTasks) {
                val taskEntries = entriesByTask[task.id].orEmpty()
                val effectiveStatus = resolveEffectiveStatus(taskEntries)

                if (task.countsTowardDenominator) {
                    eligibleDenominator++
                    catEligibleDenom++
                    when (effectiveStatus) {
                        EntryStatus.COMPLETED -> {
                            eligibleCompleted++
                            catCompletedEligible++
                            catCompletedTotal++
                        }
                        EntryStatus.INCOMPLETE -> {
                            incompleteCount++
                            catIncomplete++
                        }
                        EntryStatus.UNRECORDED -> {
                            unrecordedCount++
                            catUnrecorded++
                        }
                    }
                } else {
                    // Fasting / voluntary tasks: never penalize denominator; count positively if completed
                    if (effectiveStatus == EntryStatus.COMPLETED) {
                        optionalCompleted++
                        catCompletedTotal++
                    }
                }
            }

            val catPercent = if (catEligibleDenom > 0) {
                (catCompletedEligible.toFloat() / catEligibleDenom.toFloat()) * 100f
            } else if (catCompletedTotal > 0) {
                100f
            } else {
                0f
            }

            CategoryDailyStats(
                categoryId = cat.id,
                categoryNameAr = cat.nameAr,
                completedCount = catCompletedTotal,
                incompleteCount = catIncomplete,
                unrecordedCount = catUnrecorded,
                eligibleDenominatorCount = catEligibleDenom,
                completionPercent = catPercent.coerceIn(0f, 100f)
            )
        }

        val dailyPercent = if (eligibleDenominator > 0) {
            (eligibleCompleted.toFloat() / eligibleDenominator.toFloat()) * 100f
        } else {
            0f
        }

        val visibleCharity = if (showCharityAmountInStats) {
            val privateTaskIds = tasks.filter { it.isPrivateAmount }.map { it.id }.toSet()
            dayEntries
                .filter { it.taskId in privateTaskIds && it.status == EntryStatus.COMPLETED }
                .sumOf { it.quantityValue ?: 0.0 }
        } else {
            null
        }

        return DailySummaryStats(
            date = date,
            completedCount = eligibleCompleted + optionalCompleted,
            optionalCompletedCount = optionalCompleted,
            incompleteCount = incompleteCount,
            unrecordedCount = unrecordedCount,
            totalApplicableCount = applicableTasks.size,
            eligibleDenominatorCount = eligibleDenominator,
            completionPercent = dailyPercent.coerceIn(0f, 100f),
            categoryStats = categoryStatsList,
            visibleCharityAmount = visibleCharity
        )
    }

    fun calculateMonthlyStats(
        year: Int,
        month: Int,
        categories: List<TrackerCategory>,
        tasks: List<TrackerTask>,
        monthEntries: List<DailyTrackerEntry>,
        hijriDayOffset: Int = 0,
        showCharityAmountInStats: Boolean = false
    ): MonthlySummaryStats {
        val ym = YearMonth.of(year, month)
        val entriesByDate = monthEntries
            .filter { it.status != EntryStatus.UNRECORDED }
            .groupBy { it.dateString }

        val activeCategories = categories
            .filter { it.isEnabled && !it.isArchived }
            .sortedBy { it.sortOrder }

        val catCompletedAcc = mutableMapOf<String, Int>()
        val catEligibleAcc = mutableMapOf<String, Int>()
        activeCategories.forEach {
            catCompletedAcc[it.id] = 0
            catEligibleAcc[it.id] = 0
        }

        var loggedDays = 0
        var totalCompleted = 0
        var dailyPercentSum = 0f
        var bestDay: LocalDate? = null
        var bestDayPercent = -1f

        for (day in 1..ym.lengthOfMonth()) {
            val date = LocalDate.of(year, month, day)
            val dateKey = TrackerCalendarHelper.formatDateKey(date)
            val dayRows = entriesByDate[dateKey].orEmpty()
            if (dayRows.isEmpty()) continue

            loggedDays++
            val dayStats = calculateDailyStats(
                date = date,
                categories = activeCategories,
                tasks = tasks,
                dayEntries = dayRows,
                hijriDayOffset = hijriDayOffset,
                showCharityAmountInStats = false
            )

            totalCompleted += dayStats.completedCount
            dailyPercentSum += dayStats.completionPercent
            if (dayStats.completionPercent > bestDayPercent) {
                bestDayPercent = dayStats.completionPercent
                bestDay = date
            }

            for (cs in dayStats.categoryStats) {
                catCompletedAcc[cs.categoryId] = (catCompletedAcc[cs.categoryId] ?: 0) + cs.completedCount
                catEligibleAcc[cs.categoryId] = (catEligibleAcc[cs.categoryId] ?: 0) + cs.eligibleDenominatorCount
            }
        }

        val categoryStats = activeCategories.map { cat ->
            val comp = catCompletedAcc[cat.id] ?: 0
            val elig = catEligibleAcc[cat.id] ?: 0
            val pct = when {
                elig > 0 -> (comp.toFloat() / elig.toFloat()) * 100f
                comp > 0 -> 100f
                else -> 0f
            }
            CategoryPeriodStats(
                categoryId = cat.id,
                categoryNameAr = cat.nameAr,
                completedCount = comp,
                eligibleTotalCount = elig,
                completionPercent = pct.coerceIn(0f, 100f)
            )
        }

        val visibleCharityTotal = if (showCharityAmountInStats) {
            val privateTaskIds = tasks.filter { it.isPrivateAmount }.map { it.id }.toSet()
            monthEntries
                .filter { it.taskId in privateTaskIds && it.status == EntryStatus.COMPLETED }
                .sumOf { it.quantityValue ?: 0.0 }
        } else {
            null
        }

        return MonthlySummaryStats(
            year = year,
            month = month,
            monthNameAr = TrackerCalendarHelper.gregorianMonthNameAr(month),
            totalDaysInMonth = ym.lengthOfMonth(),
            loggedDaysCount = loggedDays,
            totalCompletedTasks = totalCompleted,
            averageDailyCompletionPercent = if (loggedDays > 0) (dailyPercentSum / loggedDays).coerceIn(0f, 100f) else 0f,
            bestDay = bestDay,
            bestDayCompletionPercent = if (bestDayPercent >= 0f) bestDayPercent else 0f,
            categoryStats = categoryStats,
            visibleCharityTotalAmount = visibleCharityTotal
        )
    }

    fun calculateAnnualStats(
        year: Int,
        categories: List<TrackerCategory>,
        tasks: List<TrackerTask>,
        yearEntries: List<DailyTrackerEntry>,
        hijriDayOffset: Int = 0
    ): AnnualSummaryStats {
        val entriesByMonth = yearEntries.groupBy { it.month }
        val activeCategories = categories
            .filter { it.isEnabled && !it.isArchived }
            .sortedBy { it.sortOrder }

        val yearlyCatCompleted = mutableMapOf<String, Int>()
        val yearlyCatEligible = mutableMapOf<String, Int>()
        activeCategories.forEach {
            yearlyCatCompleted[it.id] = 0
            yearlyCatEligible[it.id] = 0
        }

        val monthlyPoints = (1..12).map { month ->
            val mEntries = entriesByMonth[month].orEmpty()
            val mStats = calculateMonthlyStats(
                year = year,
                month = month,
                categories = activeCategories,
                tasks = tasks,
                monthEntries = mEntries,
                hijriDayOffset = hijriDayOffset,
                showCharityAmountInStats = false
            )
            for (cs in mStats.categoryStats) {
                yearlyCatCompleted[cs.categoryId] = (yearlyCatCompleted[cs.categoryId] ?: 0) + cs.completedCount
                yearlyCatEligible[cs.categoryId] = (yearlyCatEligible[cs.categoryId] ?: 0) + cs.eligibleTotalCount
            }
            MonthComparisonPoint(
                month = month,
                monthNameAr = mStats.monthNameAr,
                loggedDaysCount = mStats.loggedDaysCount,
                totalCompletedTasks = mStats.totalCompletedTasks,
                averageDailyCompletionPercent = mStats.averageDailyCompletionPercent
            )
        }

        val activeMonths = monthlyPoints.filter { it.loggedDaysCount > 0 }
        val avgMonthlyPercent = if (activeMonths.isNotEmpty()) {
            activeMonths.map { it.averageDailyCompletionPercent }.average().toFloat().coerceIn(0f, 100f)
        } else {
            0f
        }

        val topCat = activeCategories.map { cat ->
            val comp = yearlyCatCompleted[cat.id] ?: 0
            val elig = yearlyCatEligible[cat.id] ?: 0
            val pct = if (elig > 0) (comp.toFloat() / elig.toFloat()) * 100f else if (comp > 0) 100f else 0f
            CategoryPeriodStats(
                categoryId = cat.id,
                categoryNameAr = cat.nameAr,
                completedCount = comp,
                eligibleTotalCount = elig,
                completionPercent = pct.coerceIn(0f, 100f)
            )
        }.maxByOrNull { it.completedCount }?.takeIf { it.completedCount > 0 }

        return AnnualSummaryStats(
            year = year,
            totalCompletedTasks = monthlyPoints.sumOf { it.totalCompletedTasks },
            totalLoggedDays = monthlyPoints.sumOf { it.loggedDaysCount },
            activeMonthsCount = activeMonths.size,
            averageMonthlyCompletionPercent = avgMonthlyPercent,
            monthlyBreakdown = monthlyPoints,
            topCategory = topCat
        )
    }

    private fun resolveEffectiveStatus(entries: List<DailyTrackerEntry>): EntryStatus {
        if (entries.isEmpty()) return EntryStatus.UNRECORDED
        if (entries.any { it.status == EntryStatus.COMPLETED }) return EntryStatus.COMPLETED
        if (entries.any { it.status == EntryStatus.INCOMPLETE }) return EntryStatus.INCOMPLETE
        return EntryStatus.UNRECORDED
    }
}
