package com.example.tracker.data

import com.example.tracker.domain.DailyTrackerEntry
import com.example.tracker.domain.DefaultTrackerCatalog
import com.example.tracker.domain.EntryStatus
import com.example.tracker.domain.PrayerAttendanceChoice
import com.example.tracker.domain.TaskApplicabilityRule
import com.example.tracker.domain.TrackerCalendarHelper
import com.example.tracker.domain.TrackerCategory
import com.example.tracker.domain.TrackerInputType
import com.example.tracker.domain.TrackerSettings
import com.example.tracker.domain.TrackerTask
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.util.UUID

/**
 * Local-only offline repository for "محاسبتي اليومية".
 * - Auto-saves every user update immediately to Room.
 * - Preserves all historical records even if tasks are renamed, reordered, disabled, or archived.
 * - Protects default categories & tasks from destructive deletion or ID mutation.
 */
class TrackerRepository(
    private val trackerDao: TrackerDao
) {

    suspend fun ensureDefaultsSeeded() {
        val now = System.currentTimeMillis()
        trackerDao.insertCategoriesIfMissing(
            DefaultTrackerCatalog.defaultCategories.map {
                TrackerCategoryEntity.fromDomainModel(it.copy(createdAtEpochMs = now, updatedAtEpochMs = now))
            }
        )
        trackerDao.insertTasksIfMissing(
            DefaultTrackerCatalog.defaultTasks.map {
                TrackerTaskEntity.fromDomainModel(it.copy(createdAtEpochMs = now, updatedAtEpochMs = now))
            }
        )
    }

    // ===== Reactive Streams =====

    val categoriesFlow: Flow<List<TrackerCategory>> =
        trackerDao.observeAllCategories().map { list -> list.map { it.toDomainModel() } }

    val tasksFlow: Flow<List<TrackerTask>> =
        trackerDao.observeAllTasks().map { list -> list.map { it.toDomainModel() } }

    val settingsFlow: Flow<TrackerSettings> =
        trackerDao.observeSettings().map { it?.toDomainModel() ?: TrackerSettings() }

    val recordedYearsFlow: Flow<List<Int>> = trackerDao.observeRecordedYears()

    fun observeEntriesForDate(date: LocalDate): Flow<List<DailyTrackerEntry>> {
        return trackerDao.observeEntriesForDate(TrackerCalendarHelper.formatDateKey(date))
            .map { list -> list.map { it.toDomainModel() } }
    }

    fun observeEntriesForMonth(year: Int, month: Int): Flow<List<DailyTrackerEntry>> {
        return trackerDao.observeEntriesForMonth(year, month)
            .map { list -> list.map { it.toDomainModel() } }
    }

    fun observeEntriesForYear(year: Int): Flow<List<DailyTrackerEntry>> {
        return trackerDao.observeEntriesForYear(year)
            .map { list -> list.map { it.toDomainModel() } }
    }

    suspend fun getAllCategories(): List<TrackerCategory> =
        trackerDao.getAllCategories().map { it.toDomainModel() }

    suspend fun getAllTasks(): List<TrackerTask> =
        trackerDao.getAllTasks().map { it.toDomainModel() }

    suspend fun getEntriesForDate(date: LocalDate): List<DailyTrackerEntry> =
        trackerDao.getEntriesForDate(TrackerCalendarHelper.formatDateKey(date)).map { it.toDomainModel() }

    suspend fun getEntriesForMonth(year: Int, month: Int): List<DailyTrackerEntry> =
        trackerDao.getEntriesForMonth(year, month).map { it.toDomainModel() }

    suspend fun getEntriesForYear(year: Int): List<DailyTrackerEntry> =
        trackerDao.getEntriesForYear(year).map { it.toDomainModel() }

    suspend fun getAllEntriesForTask(taskId: String): List<DailyTrackerEntry> =
        trackerDao.getAllEntriesForTask(taskId).map { it.toDomainModel() }

    suspend fun getSettings(): TrackerSettings =
        trackerDao.getSettings()?.toDomainModel() ?: TrackerSettings()

    // ===== Immediate Auto-Save Daily Recording =====

    /**
     * Records user's explicit personal choice for an obligatory prayer.
     * Passing null resets the entry to UNRECORDED (never treated as failure).
     */
    suspend fun recordPrayerChoice(
        date: LocalDate,
        taskId: String,
        choice: PrayerAttendanceChoice?,
        noteText: String? = null
    ) {
        val dateKey = TrackerCalendarHelper.formatDateKey(date)
        val existing = trackerDao.getEntry(dateKey, taskId, 0)
        val status = when {
            choice == null -> EntryStatus.UNRECORDED
            choice.marksCompleted -> EntryStatus.COMPLETED
            else -> EntryStatus.INCOMPLETE
        }
        val entry = DailyTrackerEntryEntity(
            id = existing?.id ?: 0L,
            dateString = dateKey,
            year = date.year,
            month = date.monthValue,
            dayOfMonth = date.dayOfMonth,
            taskId = taskId,
            entryIndex = 0,
            status = status.name,
            selectedChoice = choice?.name,
            countValue = existing?.countValue,
            quantityValue = existing?.quantityValue,
            quantityUnit = existing?.quantityUnit,
            noteText = noteText ?: existing?.noteText,
            updatedAtEpochMs = System.currentTimeMillis()
        )
        trackerDao.upsertEntry(entry)
    }

    /**
     * Records a custom choice label for user-defined CHOICE tasks.
     * Passing null resets to UNRECORDED; negative markers like "لم يتم" map to INCOMPLETE;
     * any positive selected option maps to COMPLETED.
     */
    suspend fun recordCustomChoice(
        date: LocalDate,
        taskId: String,
        choiceLabel: String?
    ) {
        val dateKey = TrackerCalendarHelper.formatDateKey(date)
        val existing = trackerDao.getEntry(dateKey, taskId, 0)
        val cleaned = choiceLabel?.trim()?.takeIf { it.isNotEmpty() }
        val status = when {
            cleaned == null -> EntryStatus.UNRECORDED
            cleaned.contains("لم يتم") || cleaned.contains("لم أصل") || cleaned.contains("غير مكتمل") -> EntryStatus.INCOMPLETE
            else -> EntryStatus.COMPLETED
        }
        val entry = DailyTrackerEntryEntity(
            id = existing?.id ?: 0L,
            dateString = dateKey,
            year = date.year,
            month = date.monthValue,
            dayOfMonth = date.dayOfMonth,
            taskId = taskId,
            entryIndex = 0,
            status = status.name,
            selectedChoice = cleaned,
            countValue = existing?.countValue,
            quantityValue = existing?.quantityValue,
            quantityUnit = existing?.quantityUnit,
            noteText = existing?.noteText,
            updatedAtEpochMs = System.currentTimeMillis()
        )
        trackerDao.upsertEntry(entry)
    }

    /**
     * Sets explicit 3-state status (COMPLETED / INCOMPLETE / UNRECORDED) for a task on a given date.
     */
    suspend fun setTaskStatus(
        date: LocalDate,
        taskId: String,
        status: EntryStatus,
        entryIndex: Int = 0
    ) {
        val dateKey = TrackerCalendarHelper.formatDateKey(date)
        val existing = trackerDao.getEntry(dateKey, taskId, entryIndex)
        val entry = DailyTrackerEntryEntity(
            id = existing?.id ?: 0L,
            dateString = dateKey,
            year = date.year,
            month = date.monthValue,
            dayOfMonth = date.dayOfMonth,
            taskId = taskId,
            entryIndex = entryIndex,
            status = status.name,
            selectedChoice = if (status == EntryStatus.UNRECORDED) null else existing?.selectedChoice,
            countValue = existing?.countValue,
            quantityValue = existing?.quantityValue,
            quantityUnit = existing?.quantityUnit,
            noteText = existing?.noteText,
            updatedAtEpochMs = System.currentTimeMillis()
        )
        trackerDao.upsertEntry(entry)
    }

    /**
     * Toggles quick checkbox completion: COMPLETED <-> UNRECORDED.
     */
    suspend fun toggleCheckboxCompletion(date: LocalDate, taskId: String) {
        val dateKey = TrackerCalendarHelper.formatDateKey(date)
        val existing = trackerDao.getEntry(dateKey, taskId, 0)
        val nextStatus = if (existing?.status == EntryStatus.COMPLETED.name) {
            EntryStatus.UNRECORDED
        } else {
            EntryStatus.COMPLETED
        }
        setTaskStatus(date, taskId, nextStatus, 0)
    }

    /**
     * Records a counter value (e.g., adhkar repetitions or optional rak'at count).
     */
    suspend fun recordCounter(
        date: LocalDate,
        taskId: String,
        countValue: Int?,
        explicitStatus: EntryStatus? = null
    ) {
        val dateKey = TrackerCalendarHelper.formatDateKey(date)
        val existing = trackerDao.getEntry(dateKey, taskId, 0)
        val sanitizedCount = countValue?.coerceAtLeast(0)
        val derivedStatus = explicitStatus ?: when {
            sanitizedCount != null && sanitizedCount > 0 -> EntryStatus.COMPLETED
            existing?.status == EntryStatus.COMPLETED.name && sanitizedCount == null -> EntryStatus.COMPLETED
            else -> EntryStatus.UNRECORDED
        }
        val entry = DailyTrackerEntryEntity(
            id = existing?.id ?: 0L,
            dateString = dateKey,
            year = date.year,
            month = date.monthValue,
            dayOfMonth = date.dayOfMonth,
            taskId = taskId,
            entryIndex = 0,
            status = derivedStatus.name,
            selectedChoice = existing?.selectedChoice,
            countValue = sanitizedCount,
            quantityValue = existing?.quantityValue,
            quantityUnit = existing?.quantityUnit,
            noteText = existing?.noteText,
            updatedAtEpochMs = System.currentTimeMillis()
        )
        trackerDao.upsertEntry(entry)
    }

    suspend fun incrementCounter(date: LocalDate, taskId: String, delta: Int = 1) {
        val dateKey = TrackerCalendarHelper.formatDateKey(date)
        val existing = trackerDao.getEntry(dateKey, taskId, 0)
        val nextCount = ((existing?.countValue ?: 0) + delta).coerceAtLeast(0)
        recordCounter(
            date = date,
            taskId = taskId,
            countValue = nextCount,
            explicitStatus = if (nextCount > 0) EntryStatus.COMPLETED else EntryStatus.UNRECORDED
        )
    }

    /**
     * Records a quantity (e.g., Quran pages/ayahs/juz or optional private charity amount).
     */
    suspend fun recordQuantity(
        date: LocalDate,
        taskId: String,
        quantityValue: Double?,
        quantityUnit: String?,
        markCompleted: Boolean = true,
        noteText: String? = null,
        entryIndex: Int = 0
    ) {
        val dateKey = TrackerCalendarHelper.formatDateKey(date)
        val existing = trackerDao.getEntry(dateKey, taskId, entryIndex)
        val sanitizedVal = quantityValue?.takeIf { it >= 0.0 }
        val status = when {
            markCompleted && (sanitizedVal == null || sanitizedVal >= 0.0) -> EntryStatus.COMPLETED
            sanitizedVal != null && sanitizedVal > 0.0 -> EntryStatus.COMPLETED
            else -> EntryStatus.UNRECORDED
        }
        val entry = DailyTrackerEntryEntity(
            id = existing?.id ?: 0L,
            dateString = dateKey,
            year = date.year,
            month = date.monthValue,
            dayOfMonth = date.dayOfMonth,
            taskId = taskId,
            entryIndex = entryIndex,
            status = status.name,
            selectedChoice = existing?.selectedChoice,
            countValue = existing?.countValue,
            quantityValue = sanitizedVal,
            quantityUnit = quantityUnit ?: existing?.quantityUnit,
            noteText = noteText ?: existing?.noteText,
            updatedAtEpochMs = System.currentTimeMillis()
        )
        trackerDao.upsertEntry(entry)
    }

    /**
     * Records or updates an optional private note on any task for a given day.
     */
    suspend fun recordNote(
        date: LocalDate,
        taskId: String,
        noteText: String?,
        markCompletedIfNonBlank: Boolean = false
    ) {
        val dateKey = TrackerCalendarHelper.formatDateKey(date)
        val existing = trackerDao.getEntry(dateKey, taskId, 0)
        val cleaned = noteText?.trim()?.takeIf { it.isNotEmpty() }
        val status = when {
            existing != null && existing.status != EntryStatus.UNRECORDED.name -> existing.status
            markCompletedIfNonBlank && cleaned != null -> EntryStatus.COMPLETED.name
            else -> EntryStatus.UNRECORDED.name
        }
        val entry = DailyTrackerEntryEntity(
            id = existing?.id ?: 0L,
            dateString = dateKey,
            year = date.year,
            month = date.monthValue,
            dayOfMonth = date.dayOfMonth,
            taskId = taskId,
            entryIndex = 0,
            status = status,
            selectedChoice = existing?.selectedChoice,
            countValue = existing?.countValue,
            quantityValue = existing?.quantityValue,
            quantityUnit = existing?.quantityUnit,
            noteText = cleaned,
            updatedAtEpochMs = System.currentTimeMillis()
        )
        trackerDao.upsertEntry(entry)
    }

    /**
     * Supports recording an additional same-day entry for multi-occurrence tasks (e.g. multiple charity acts).
     */
    suspend fun addAdditionalEntry(
        date: LocalDate,
        taskId: String,
        quantityValue: Double? = null,
        quantityUnit: String? = null,
        countValue: Int? = null,
        noteText: String? = null
    ): Int {
        val dateKey = TrackerCalendarHelper.formatDateKey(date)
        val nextIndex = trackerDao.getMaxEntryIndex(dateKey, taskId) + 1
        trackerDao.upsertEntry(
            DailyTrackerEntryEntity(
                id = 0L,
                dateString = dateKey,
                year = date.year,
                month = date.monthValue,
                dayOfMonth = date.dayOfMonth,
                taskId = taskId,
                entryIndex = nextIndex,
                status = EntryStatus.COMPLETED.name,
                countValue = countValue,
                quantityValue = quantityValue,
                quantityUnit = quantityUnit,
                noteText = noteText?.trim()?.takeIf { it.isNotEmpty() },
                updatedAtEpochMs = System.currentTimeMillis()
            )
        )
        return nextIndex
    }

    // ===== Custom Categories & Tasks Management (Non-Destructive) =====

    suspend fun addCustomCategory(
        nameAr: String,
        iconName: String = "star",
        colorHex: String = "#0F766E"
    ): TrackerCategory {
        val cleanedName = nameAr.trim()
        require(cleanedName.isNotEmpty()) { "Category name must not be blank" }
        val now = System.currentTimeMillis()
        val sortOrder = trackerDao.getMaxCategorySortOrder() + 1
        val category = TrackerCategory(
            id = "custom_cat_${UUID.randomUUID()}",
            nameAr = cleanedName,
            iconName = iconName,
            colorHex = colorHex,
            sortOrder = sortOrder,
            isDefault = false,
            isEnabled = true,
            isArchived = false,
            createdAtEpochMs = now,
            updatedAtEpochMs = now
        )
        trackerDao.upsertCategory(TrackerCategoryEntity.fromDomainModel(category))
        return category
    }

    suspend fun updateCategoryDisplay(
        categoryId: String,
        newNameAr: String,
        newIconName: String? = null,
        newColorHex: String? = null
    ): Boolean {
        val existing = trackerDao.getCategoryById(categoryId) ?: return false
        val cleaned = newNameAr.trim()
        if (cleaned.isEmpty()) return false
        trackerDao.upsertCategory(
            existing.copy(
                nameAr = cleaned,
                iconName = newIconName ?: existing.iconName,
                colorHex = newColorHex ?: existing.colorHex,
                updatedAtEpochMs = System.currentTimeMillis()
            )
        )
        return true
    }

    suspend fun setCategoryEnabled(categoryId: String, enabled: Boolean) {
        trackerDao.setCategoryEnabled(categoryId, enabled, System.currentTimeMillis())
    }

    suspend fun archiveCustomCategory(categoryId: String): Boolean {
        val updatedRows = trackerDao.archiveCustomCategory(
            id = categoryId,
            archived = true,
            enabled = false,
            updatedAt = System.currentTimeMillis()
        )
        return updatedRows > 0
    }

    suspend fun restoreCustomCategory(categoryId: String): Boolean {
        return trackerDao.restoreCustomCategory(categoryId, System.currentTimeMillis()) > 0
    }

    suspend fun addCustomTask(
        categoryId: String,
        titleAr: String,
        inputType: TrackerInputType = TrackerInputType.CHECKBOX,
        iconName: String = "check_circle",
        subtitleAr: String? = null,
        defaultUnitAr: String? = null,
        allowedUnits: List<String> = emptyList(),
        choiceOptions: List<String> = emptyList(),
        countsTowardDenominator: Boolean = true
    ): TrackerTask {
        val cleanedTitle = titleAr.trim()
        require(cleanedTitle.isNotEmpty()) { "Task title must not be blank" }
        val now = System.currentTimeMillis()
        val sortOrder = trackerDao.getMaxTaskSortOrder(categoryId) + 1
        val task = TrackerTask(
            id = "custom_task_${UUID.randomUUID()}",
            categoryId = categoryId,
            titleAr = cleanedTitle,
            subtitleAr = subtitleAr?.trim()?.takeIf { it.isNotEmpty() },
            iconName = iconName,
            inputType = inputType,
            choiceOptions = choiceOptions,
            defaultUnitAr = defaultUnitAr?.trim()?.takeIf { it.isNotEmpty() },
            allowedUnits = allowedUnits,
            applicabilityRule = TaskApplicabilityRule.DAILY,
            countsTowardDenominator = countsTowardDenominator,
            isPrivateAmount = false,
            sortOrder = sortOrder,
            isDefault = false,
            isEnabled = true,
            isArchived = false,
            createdAtEpochMs = now,
            updatedAtEpochMs = now
        )
        trackerDao.upsertTask(TrackerTaskEntity.fromDomainModel(task))
        return task
    }

    /**
     * Renames or updates display metadata of a task while strictly keeping its stable ID intact
     * so all historical entries remain connected. Default tasks retain their programmatic definition.
     */
    suspend fun updateTaskDisplay(
        taskId: String,
        newTitleAr: String,
        newIconName: String? = null,
        newUnitAr: String? = null
    ): Boolean {
        val existing = trackerDao.getTaskById(taskId) ?: return false
        val cleaned = newTitleAr.trim()
        if (cleaned.isEmpty()) return false
        trackerDao.upsertTask(
            existing.copy(
                titleAr = cleaned,
                iconName = newIconName ?: existing.iconName,
                defaultUnitAr = if (!existing.isDefault) (newUnitAr ?: existing.defaultUnitAr) else existing.defaultUnitAr,
                updatedAtEpochMs = System.currentTimeMillis()
            )
        )
        return true
    }

    suspend fun setTaskEnabled(taskId: String, enabled: Boolean) {
        trackerDao.setTaskEnabled(taskId, enabled, System.currentTimeMillis())
    }

    /**
     * Soft-archives a custom task without deleting any historical daily_tracker_entries.
     * Default tasks cannot be archived/deleted (returns false); they can only be temporarily disabled.
     */
    suspend fun archiveCustomTask(taskId: String): Boolean {
        val updatedRows = trackerDao.archiveCustomTask(
            id = taskId,
            archived = true,
            enabled = false,
            updatedAt = System.currentTimeMillis()
        )
        return updatedRows > 0
    }

    suspend fun restoreCustomTask(taskId: String): Boolean {
        return trackerDao.restoreCustomTask(taskId, System.currentTimeMillis()) > 0
    }

    suspend fun reorderTasksInCategory(orderedTaskIds: List<String>) {
        val now = System.currentTimeMillis()
        val all = trackerDao.getAllTasks().associateBy { it.id }
        val updated = orderedTaskIds.mapIndexedNotNull { idx, id ->
            all[id]?.copy(sortOrder = idx + 1, updatedAtEpochMs = now)
        }
        if (updated.isNotEmpty()) {
            trackerDao.updateTasks(updated)
        }
    }

    // ===== Settings =====

    suspend fun updateCurrency(currencyCode: String, currencySymbolAr: String) {
        val current = getSettings()
        trackerDao.upsertSettings(
            TrackerSettingsEntity.fromDomainModel(
                current.copy(
                    currencyCode = currencyCode,
                    currencySymbolAr = currencySymbolAr,
                    updatedAtEpochMs = System.currentTimeMillis()
                )
            )
        )
    }

    suspend fun setShowCharityAmountInStats(show: Boolean) {
        val current = getSettings()
        trackerDao.upsertSettings(
            TrackerSettingsEntity.fromDomainModel(
                current.copy(
                    showCharityAmountInStats = show,
                    updatedAtEpochMs = System.currentTimeMillis()
                )
            )
        )
    }

    suspend fun setHijriDayOffset(offset: Int) {
        val current = getSettings()
        trackerDao.upsertSettings(
            TrackerSettingsEntity.fromDomainModel(
                current.copy(
                    hijriDayOffset = offset.coerceIn(-2, 2),
                    updatedAtEpochMs = System.currentTimeMillis()
                )
            )
        )
    }

    suspend fun saveSettings(settings: TrackerSettings) {
        trackerDao.upsertSettings(
            TrackerSettingsEntity.fromDomainModel(
                settings.copy(updatedAtEpochMs = System.currentTimeMillis())
            )
        )
    }
}
