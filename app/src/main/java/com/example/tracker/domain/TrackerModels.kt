package com.example.tracker.domain

import java.time.DayOfWeek
import java.time.LocalDate

enum class TrackerInputType(val titleAr: String) {
    CHECKBOX("علامة صح (تم / لم يتم)"),
    CHOICE("اختيار حالة"),
    COUNTER("عداد رقمي"),
    QUANTITY("كمية أو مقدار"),
    NOTE("ملاحظة اختيارية");

    companion object {
        fun fromName(name: String?): TrackerInputType {
            return entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: CHECKBOX
        }
    }
}

/**
 * Explicit 3-state accountability status.
 * Unrecorded entries are NEVER treated as failure.
 */
enum class EntryStatus(val titleAr: String) {
    COMPLETED("مكتمل"),
    INCOMPLETE("غير مكتمل"),
    UNRECORDED("لم يتم تسجيله");

    companion object {
        fun fromName(name: String?): EntryStatus {
            return entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: UNRECORDED
        }
    }
}

/**
 * Non-judgmental personal attendance options for the 5 obligatory prayers.
 * Recorded strictly by the user's own action, never auto-logged from prayer times.
 */
enum class PrayerAttendanceChoice(
    val titleAr: String,
    val shortTitleAr: String,
    val marksCompleted: Boolean
) {
    MOSQUE_JAMAAT("جماعة في المسجد", "مسجد", true),
    HOME_JAMAAT("جماعة في المنزل", "منزل", true),
    INDIVIDUAL("منفردًا", "منفرد", true),
    NOT_PRAYED("لم أصلِّ", "لم أصلِّ", false);

    companion object {
        fun fromName(name: String?): PrayerAttendanceChoice? {
            return entries.firstOrNull { it.name.equals(name, ignoreCase = true) }
        }
    }
}

enum class TaskApplicabilityRule {
    DAILY,
    MONDAY_ONLY,
    THURSDAY_ONLY,
    WHITE_DAYS_ONLY,
    RAMADAN_ONLY,
    OPTIONAL_VOLUNTARY;

    companion object {
        fun fromName(name: String?): TaskApplicabilityRule {
            return entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: DAILY
        }
    }
}

data class TrackerCategory(
    val id: String,
    val nameAr: String,
    val iconName: String,
    val colorHex: String,
    val sortOrder: Int,
    val isDefault: Boolean,
    val isEnabled: Boolean = true,
    val isArchived: Boolean = false,
    val createdAtEpochMs: Long = 0L,
    val updatedAtEpochMs: Long = 0L
)

data class TrackerTask(
    val id: String,
    val categoryId: String,
    val titleAr: String,
    val subtitleAr: String? = null,
    val iconName: String,
    val inputType: TrackerInputType,
    val choiceOptions: List<String> = emptyList(),
    val defaultUnitAr: String? = null,
    val allowedUnits: List<String> = emptyList(),
    val defaultTargetCount: Int? = null,
    val applicabilityRule: TaskApplicabilityRule = TaskApplicabilityRule.DAILY,
    val countsTowardDenominator: Boolean = true,
    val isPrivateAmount: Boolean = false,
    val sortOrder: Int,
    val isDefault: Boolean,
    val isEnabled: Boolean = true,
    val isArchived: Boolean = false,
    val createdAtEpochMs: Long = 0L,
    val updatedAtEpochMs: Long = 0L
)

data class DailyTrackerEntry(
    val id: Long = 0L,
    val dateString: String,
    val year: Int,
    val month: Int,
    val dayOfMonth: Int,
    val taskId: String,
    val entryIndex: Int = 0,
    val status: EntryStatus = EntryStatus.UNRECORDED,
    val selectedChoice: String? = null,
    val countValue: Int? = null,
    val quantityValue: Double? = null,
    val quantityUnit: String? = null,
    val noteText: String? = null,
    val updatedAtEpochMs: Long = 0L
)

data class TrackerSettings(
    val currencyCode: String = "EGP",
    val currencySymbolAr: String = "ج.م",
    val showCharityAmountInStats: Boolean = false,
    val hijriDayOffset: Int = 0,
    // Independent optional tracker reminders (Phase 4) — all OFF by default
    val dailyReviewReminderEnabled: Boolean = false,
    val dailyReviewReminderTime: String = "21:30",
    val morningAdhkarReminderEnabled: Boolean = false,
    val morningAdhkarReminderTime: String = "06:30",
    val eveningAdhkarReminderEnabled: Boolean = false,
    val eveningAdhkarReminderTime: String = "17:30",
    val quranWirdReminderEnabled: Boolean = false,
    val quranWirdReminderTime: String = "20:00",
    val dailyDeedsReminderEnabled: Boolean = false,
    val dailyDeedsReminderTime: String = "19:00",
    val updatedAtEpochMs: Long = 0L
)

data class DayCalendarInfo(
    val date: LocalDate,
    val dateString: String,
    val dayOfWeek: DayOfWeek,
    val dayOfWeekAr: String,
    val isFriday: Boolean,
    val isMonday: Boolean,
    val isThursday: Boolean,
    val hijriDay: Int,
    val hijriMonth: Int,
    val hijriYear: Int,
    val isWhiteDay: Boolean,
    val isRamadan: Boolean,
    val gregorianDateAr: String,
    val hijriDateAr: String
)

data class CategoryDailyStats(
    val categoryId: String,
    val categoryNameAr: String,
    val completedCount: Int,
    val incompleteCount: Int,
    val unrecordedCount: Int,
    val eligibleDenominatorCount: Int,
    val completionPercent: Float
)

data class DailySummaryStats(
    val date: LocalDate,
    val completedCount: Int,
    val optionalCompletedCount: Int,
    val incompleteCount: Int,
    val unrecordedCount: Int,
    val totalApplicableCount: Int,
    val eligibleDenominatorCount: Int,
    val completionPercent: Float,
    val categoryStats: List<CategoryDailyStats>,
    /** Strictly null unless user explicitly enables showCharityAmountInStats */
    val visibleCharityAmount: Double? = null
)

data class CategoryPeriodStats(
    val categoryId: String,
    val categoryNameAr: String,
    val completedCount: Int,
    val eligibleTotalCount: Int,
    val completionPercent: Float
)

data class MonthlySummaryStats(
    val year: Int,
    val month: Int,
    val monthNameAr: String,
    val totalDaysInMonth: Int,
    val loggedDaysCount: Int,
    val totalCompletedTasks: Int,
    val averageDailyCompletionPercent: Float,
    val bestDay: LocalDate?,
    val bestDayCompletionPercent: Float,
    val categoryStats: List<CategoryPeriodStats>,
    /** Strictly null unless user explicitly enables showCharityAmountInStats */
    val visibleCharityTotalAmount: Double? = null
)

data class MonthComparisonPoint(
    val month: Int,
    val monthNameAr: String,
    val loggedDaysCount: Int,
    val totalCompletedTasks: Int,
    val averageDailyCompletionPercent: Float
)

data class AnnualSummaryStats(
    val year: Int,
    val totalCompletedTasks: Int,
    val totalLoggedDays: Int,
    val activeMonthsCount: Int,
    val averageMonthlyCompletionPercent: Float,
    val monthlyBreakdown: List<MonthComparisonPoint>,
    val topCategory: CategoryPeriodStats?
)
