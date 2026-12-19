package com.example.tracker.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.tracker.data.TrackerRepository
import com.example.tracker.domain.AnnualSummaryStats
import com.example.tracker.domain.DailySummaryStats
import com.example.tracker.domain.DailyTrackerEntry
import com.example.tracker.domain.DayCalendarInfo
import com.example.tracker.domain.EntryStatus
import com.example.tracker.domain.MonthlySummaryStats
import com.example.tracker.domain.PrayerAttendanceChoice
import com.example.tracker.domain.TrackerCalendarHelper
import com.example.tracker.domain.TrackerCategory
import com.example.tracker.domain.TrackerSettings
import com.example.tracker.domain.TrackerStatsCalculator
import com.example.tracker.domain.TrackerTask
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

enum class TrackerViewMode {
    DAILY_CARDS,
    MONTHLY_TABLE
}

data class TrackerTaskWithEntry(
    val task: TrackerTask,
    val primaryEntry: DailyTrackerEntry?
) {
    val status: EntryStatus
        get() = primaryEntry?.status ?: EntryStatus.UNRECORDED
}

data class TrackerSectionUiModel(
    val category: TrackerCategory,
    val tasks: List<TrackerTaskWithEntry>,
    val completedCount: Int,
    val totalApplicableCount: Int
)

data class MatrixCategoryGroup(
    val category: TrackerCategory,
    val tasks: List<TrackerTask>
)

data class DailyTrackerUiState(
    val selectedDate: LocalDate = LocalDate.now(),
    val today: LocalDate = LocalDate.now(),
    val viewMode: TrackerViewMode = TrackerViewMode.DAILY_CARDS,
    val matrixFilterCategoryId: String? = null,
    val dayInfo: DayCalendarInfo = TrackerCalendarHelper.dayInfo(LocalDate.now()),
    val currentMonthNameAr: String = TrackerCalendarHelper.gregorianMonthNameAr(LocalDate.now().monthValue),
    val monthDays: List<DayCalendarInfo> = TrackerCalendarHelper.daysInMonth(
        LocalDate.now().year,
        LocalDate.now().monthValue
    ),
    val loggedDatesInMonth: Set<String> = emptySet(),
    val sections: List<TrackerSectionUiModel> = emptyList(),
    val matrixGroups: List<MatrixCategoryGroup> = emptyList(),
    val activeCategories: List<TrackerCategory> = emptyList(),
    val monthEntriesByDateAndTask: Map<String, Map<String, DailyTrackerEntry>> = emptyMap(),
    val dailyStats: DailySummaryStats? = null,
    val monthlyStats: MonthlySummaryStats? = null,
    val annualStats: AnnualSummaryStats? = null,
    val availableYears: List<Int> = listOf(LocalDate.now().year),
    val settings: TrackerSettings = TrackerSettings(),
    val isLoading: Boolean = true
)

private data class SelectionUiParams(
    val selectedDate: LocalDate,
    val viewMode: TrackerViewMode,
    val matrixFilterCategoryId: String?
)

private data class CatalogAndSettings(
    val categories: List<TrackerCategory>,
    val tasks: List<TrackerTask>,
    val settings: TrackerSettings,
    val recordedYears: List<Int>
)

@OptIn(ExperimentalCoroutinesApi::class)
class DailyTrackerViewModel(
    private val trackerRepository: TrackerRepository,
    initialDate: LocalDate = LocalDate.now()
) : ViewModel() {

    private val _selectedDate = MutableStateFlow(initialDate)
    private val _viewMode = MutableStateFlow(TrackerViewMode.DAILY_CARDS)
    private val _matrixFilterCategoryId = MutableStateFlow<String?>(null)

    private val selectionParamsFlow = combine(
        _selectedDate,
        _viewMode,
        _matrixFilterCategoryId
    ) { date, mode, filterCatId ->
        SelectionUiParams(date, mode, filterCatId)
    }

    private val catalogFlow = combine(
        trackerRepository.categoriesFlow,
        trackerRepository.tasksFlow,
        trackerRepository.settingsFlow,
        trackerRepository.recordedYearsFlow
    ) { categories, tasks, settings, years ->
        CatalogAndSettings(categories, tasks, settings, years)
    }

    private val dayEntriesFlow = _selectedDate.flatMapLatest { date ->
        trackerRepository.observeEntriesForDate(date)
    }

    private val monthEntriesFlow = _selectedDate
        .map { it.year to it.monthValue }
        .distinctUntilChanged()
        .flatMapLatest { (year, month) ->
            trackerRepository.observeEntriesForMonth(year, month)
        }

    private val yearEntriesFlow = _selectedDate
        .map { it.year }
        .distinctUntilChanged()
        .flatMapLatest { year ->
            trackerRepository.observeEntriesForYear(year)
        }

    val uiState: StateFlow<DailyTrackerUiState> = combine(
        selectionParamsFlow,
        catalogFlow,
        dayEntriesFlow,
        monthEntriesFlow,
        yearEntriesFlow
    ) { params, catalog, dayEntries, monthEntries, yearEntries ->
        val selectedDate = params.selectedDate
        val categories = catalog.categories
        val tasks = catalog.tasks
        val settings = catalog.settings

        val dayInfo = TrackerCalendarHelper.dayInfo(selectedDate, settings.hijriDayOffset)
        val monthDays = TrackerCalendarHelper.daysInMonth(
            selectedDate.year,
            selectedDate.monthValue,
            settings.hijriDayOffset
        )
        val loggedDates = monthEntries
            .filter { it.status != EntryStatus.UNRECORDED }
            .map { it.dateString }
            .toSet()

        val monthEntriesMap: Map<String, Map<String, DailyTrackerEntry>> = monthEntries
            .groupBy { it.dateString }
            .mapValues { (_, list) ->
                list.groupBy { it.taskId }.mapValues { (_, taskEntries) ->
                    taskEntries.firstOrNull { it.entryIndex == 0 } ?: taskEntries.first()
                }
            }

        val entriesByTask = dayEntries.groupBy { it.taskId }
        val activeCategories = categories
            .filter { it.isEnabled && !it.isArchived }
            .sortedBy { it.sortOrder }

        val sections = activeCategories.mapNotNull { category ->
            val catTasks = tasks
                .filter { task ->
                    val hasHistoricalEntry = entriesByTask[task.id]?.any { it.status != EntryStatus.UNRECORDED } == true
                    val isVisibleToday = task.isEnabled && !task.isArchived &&
                        TrackerCalendarHelper.isTaskApplicableOnDate(task, dayInfo)
                    task.categoryId == category.id && (isVisibleToday || hasHistoricalEntry)
                }
                .sortedBy { it.sortOrder }
                .map { task ->
                    val primary = entriesByTask[task.id]?.firstOrNull { it.entryIndex == 0 }
                        ?: entriesByTask[task.id]?.firstOrNull()
                    TrackerTaskWithEntry(task = task, primaryEntry = primary)
                }

            if (catTasks.isEmpty()) {
                null
            } else {
                TrackerSectionUiModel(
                    category = category,
                    tasks = catTasks,
                    completedCount = catTasks.count { it.status == EntryStatus.COMPLETED },
                    totalApplicableCount = catTasks.size
                )
            }
        }

        val matrixGroups = activeCategories
            .filter { params.matrixFilterCategoryId == null || it.id == params.matrixFilterCategoryId }
            .mapNotNull { category ->
                val catTasks = tasks
                    .filter { it.categoryId == category.id && it.isEnabled && !it.isArchived }
                    .sortedBy { it.sortOrder }
                if (catTasks.isEmpty()) null else MatrixCategoryGroup(category, catTasks)
            }

        val dailyStats = TrackerStatsCalculator.calculateDailyStats(
            date = selectedDate,
            categories = categories,
            tasks = tasks,
            dayEntries = dayEntries,
            hijriDayOffset = settings.hijriDayOffset,
            showCharityAmountInStats = settings.showCharityAmountInStats
        )

        val monthlyStats = TrackerStatsCalculator.calculateMonthlyStats(
            year = selectedDate.year,
            month = selectedDate.monthValue,
            categories = categories,
            tasks = tasks,
            monthEntries = monthEntries,
            hijriDayOffset = settings.hijriDayOffset,
            showCharityAmountInStats = settings.showCharityAmountInStats
        )

        val annualStats = TrackerStatsCalculator.calculateAnnualStats(
            year = selectedDate.year,
            categories = categories,
            tasks = tasks,
            yearEntries = yearEntries,
            hijriDayOffset = settings.hijriDayOffset
        )

        val today = LocalDate.now()
        val availableYears = (catalog.recordedYears + listOf(today.year, selectedDate.year))
            .distinct()
            .sortedDescending()

        DailyTrackerUiState(
            selectedDate = selectedDate,
            today = today,
            viewMode = params.viewMode,
            matrixFilterCategoryId = params.matrixFilterCategoryId,
            dayInfo = dayInfo,
            currentMonthNameAr = TrackerCalendarHelper.gregorianMonthNameAr(selectedDate.monthValue),
            monthDays = monthDays,
            loggedDatesInMonth = loggedDates,
            sections = sections,
            matrixGroups = matrixGroups,
            activeCategories = activeCategories,
            monthEntriesByDateAndTask = monthEntriesMap,
            dailyStats = dailyStats,
            monthlyStats = monthlyStats,
            annualStats = annualStats,
            availableYears = availableYears,
            settings = settings,
            isLoading = categories.isEmpty() && tasks.isEmpty()
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DailyTrackerUiState(selectedDate = initialDate)
    )

    init {
        viewModelScope.launch {
            trackerRepository.ensureDefaultsSeeded()
        }
    }

    // ===== View Mode & Filters =====

    fun setViewMode(mode: TrackerViewMode) {
        _viewMode.value = mode
    }

    fun setMatrixCategoryFilter(categoryId: String?) {
        _matrixFilterCategoryId.value = categoryId
    }

    // ===== Date, Month & Year Navigation =====

    fun selectDate(date: LocalDate) {
        _selectedDate.value = date
    }

    fun openDayDetail(date: LocalDate) {
        _selectedDate.value = date
        _viewMode.value = TrackerViewMode.DAILY_CARDS
    }

    fun goToToday() {
        _selectedDate.value = LocalDate.now()
    }

    fun selectMonthAndYear(year: Int, month: Int) {
        val current = _selectedDate.value
        val ym = YearMonth.of(year, month.coerceIn(1, 12))
        val clampedDay = current.dayOfMonth.coerceAtMost(ym.lengthOfMonth())
        _selectedDate.value = LocalDate.of(ym.year, ym.monthValue, clampedDay)
    }

    fun selectYear(year: Int) {
        val current = _selectedDate.value
        selectMonthAndYear(year, current.monthValue)
    }

    fun goToPreviousMonth() {
        val current = _selectedDate.value
        val prevYm = YearMonth.of(current.year, current.monthValue).minusMonths(1)
        val clampedDay = current.dayOfMonth.coerceAtMost(prevYm.lengthOfMonth())
        _selectedDate.value = LocalDate.of(prevYm.year, prevYm.monthValue, clampedDay)
    }

    fun goToNextMonth() {
        val current = _selectedDate.value
        val nextYm = YearMonth.of(current.year, current.monthValue).plusMonths(1)
        val clampedDay = current.dayOfMonth.coerceAtMost(nextYm.lengthOfMonth())
        _selectedDate.value = LocalDate.of(nextYm.year, nextYm.monthValue, clampedDay)
    }

    // ===== Instant Auto-Save Actions (Supports Any Date Including Monthly Matrix Cells) =====

    fun recordPrayerChoice(
        taskId: String,
        choice: PrayerAttendanceChoice?,
        date: LocalDate = _selectedDate.value
    ) {
        viewModelScope.launch {
            trackerRepository.recordPrayerChoice(date, taskId, choice)
        }
    }

    fun recordCustomChoice(
        taskId: String,
        choiceLabel: String?,
        date: LocalDate = _selectedDate.value
    ) {
        viewModelScope.launch {
            trackerRepository.recordCustomChoice(date, taskId, choiceLabel)
        }
    }

    fun toggleCheckbox(taskId: String, date: LocalDate = _selectedDate.value) {
        viewModelScope.launch {
            trackerRepository.toggleCheckboxCompletion(date, taskId)
        }
    }

    fun setTaskStatus(taskId: String, status: EntryStatus, date: LocalDate = _selectedDate.value) {
        viewModelScope.launch {
            trackerRepository.setTaskStatus(date, taskId, status)
        }
    }

    fun incrementCounter(taskId: String, delta: Int, date: LocalDate = _selectedDate.value) {
        viewModelScope.launch {
            trackerRepository.incrementCounter(date, taskId, delta)
        }
    }

    fun recordCounter(taskId: String, countValue: Int?, date: LocalDate = _selectedDate.value) {
        viewModelScope.launch {
            trackerRepository.recordCounter(date, taskId, countValue)
        }
    }

    fun recordQuantity(
        taskId: String,
        quantityValue: Double?,
        quantityUnit: String?,
        markCompleted: Boolean = true,
        noteText: String? = null,
        date: LocalDate = _selectedDate.value
    ) {
        viewModelScope.launch {
            trackerRepository.recordQuantity(
                date = date,
                taskId = taskId,
                quantityValue = quantityValue,
                quantityUnit = quantityUnit,
                markCompleted = markCompleted,
                noteText = noteText
            )
        }
    }

    fun recordNote(
        taskId: String,
        noteText: String?,
        markCompletedIfNonBlank: Boolean = false,
        date: LocalDate = _selectedDate.value
    ) {
        viewModelScope.launch {
            trackerRepository.recordNote(
                date = date,
                taskId = taskId,
                noteText = noteText,
                markCompletedIfNonBlank = markCompletedIfNonBlank
            )
        }
    }

    fun setShowCharityAmountInStats(show: Boolean) {
        viewModelScope.launch {
            trackerRepository.setShowCharityAmountInStats(show)
        }
    }

    class Factory(
        private val trackerRepository: TrackerRepository,
        private val initialDate: LocalDate = LocalDate.now()
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return DailyTrackerViewModel(trackerRepository, initialDate) as T
        }
    }
}
