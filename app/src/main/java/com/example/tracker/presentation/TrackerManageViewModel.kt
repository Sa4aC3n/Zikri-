package com.example.tracker.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.tracker.data.TrackerRepository
import com.example.tracker.domain.TrackerCategory
import com.example.tracker.domain.TrackerInputType
import com.example.tracker.domain.TrackerSettings
import com.example.tracker.domain.TrackerTask
import com.example.tracker.reminders.TrackerReminderScheduler
import com.example.tracker.reminders.TrackerReminderType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ManageCategoryGroup(
    val category: TrackerCategory,
    val tasks: List<TrackerTask>
)

data class TrackerManageUiState(
    val activeGroups: List<ManageCategoryGroup> = emptyList(),
    val archivedCategories: List<TrackerCategory> = emptyList(),
    val archivedTasks: List<TrackerTask> = emptyList(),
    val settings: TrackerSettings = TrackerSettings(),
    val hasNotificationPermission: Boolean = true,
    val canUseExactAlarms: Boolean = true,
    val statusMessage: String? = null,
    val isLoading: Boolean = true
)

class TrackerManageViewModel(
    private val trackerRepository: TrackerRepository,
    private val reminderScheduler: TrackerReminderScheduler
) : ViewModel() {

    private val _permissionVersion = MutableStateFlow(0)
    private val _statusMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<TrackerManageUiState> = combine(
        trackerRepository.categoriesFlow,
        trackerRepository.tasksFlow,
        trackerRepository.settingsFlow,
        _permissionVersion,
        _statusMessage
    ) { categories, tasks, settings, _, message ->
        val activeCats = categories
            .filter { !it.isArchived }
            .sortedWith(compareBy<TrackerCategory> { it.sortOrder }.thenBy { it.createdAtEpochMs })
        val archivedCats = categories.filter { it.isArchived }

        val activeTasksByCat = tasks
            .filter { !it.isArchived }
            .groupBy { it.categoryId }
        val archivedTasks = tasks.filter { it.isArchived }

        val groups = activeCats.map { cat ->
            val catTasks = activeTasksByCat[cat.id]
                .orEmpty()
                .sortedWith(compareBy<TrackerTask> { it.sortOrder }.thenBy { it.createdAtEpochMs })
            ManageCategoryGroup(category = cat, tasks = catTasks)
        }

        TrackerManageUiState(
            activeGroups = groups,
            archivedCategories = archivedCats,
            archivedTasks = archivedTasks,
            settings = settings,
            hasNotificationPermission = reminderScheduler.hasNotificationPermission(),
            canUseExactAlarms = reminderScheduler.canUseExactAlarms(),
            statusMessage = message,
            isLoading = categories.isEmpty() && tasks.isEmpty()
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = TrackerManageUiState(
            hasNotificationPermission = reminderScheduler.hasNotificationPermission(),
            canUseExactAlarms = reminderScheduler.canUseExactAlarms()
        )
    )

    init {
        viewModelScope.launch {
            trackerRepository.ensureDefaultsSeeded()
        }
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun refreshPermissionState() {
        _permissionVersion.value += 1
        viewModelScope.launch {
            if (reminderScheduler.hasNotificationPermission()) {
                val settings = trackerRepository.getSettings()
                reminderScheduler.syncAllReminders(settings)
            }
        }
    }

    // ===== Category Management =====

    fun addCustomCategory(
        nameAr: String,
        iconName: String = "star",
        colorHex: String = "#0F766E"
    ) {
        val cleaned = nameAr.trim()
        if (cleaned.isEmpty()) return
        viewModelScope.launch {
            trackerRepository.addCustomCategory(cleaned, iconName, colorHex)
            _statusMessage.value = "تمت إضافة القسم «$cleaned» بنجاح."
        }
    }

    fun updateCategoryDisplay(
        categoryId: String,
        newNameAr: String,
        newIconName: String,
        newColorHex: String
    ) {
        val cleaned = newNameAr.trim()
        if (cleaned.isEmpty()) return
        viewModelScope.launch {
            val ok = trackerRepository.updateCategoryDisplay(categoryId, cleaned, newIconName, newColorHex)
            if (ok) {
                _statusMessage.value = "تم تحديث القسم مع الحفاظ على جميع السجلات السابقة."
            }
        }
    }

    fun setCategoryEnabled(categoryId: String, enabled: Boolean) {
        viewModelScope.launch {
            trackerRepository.setCategoryEnabled(categoryId, enabled)
        }
    }

    fun archiveCustomCategory(categoryId: String) {
        viewModelScope.launch {
            val archived = trackerRepository.archiveCustomCategory(categoryId)
            _statusMessage.value = if (archived) {
                "تمت أرشفة القسم المخصص مع الاحتفاظ بكامل سجلاته التاريخية."
            } else {
                "لا يمكن حذف الأقسام الافتراضية؛ يمكنك تعطيلها مؤقتًا فقط."
            }
        }
    }

    fun restoreCustomCategory(categoryId: String) {
        viewModelScope.launch {
            if (trackerRepository.restoreCustomCategory(categoryId)) {
                _statusMessage.value = "تمت استعادة القسم بنجاح."
            }
        }
    }

    // ===== Task Management =====

    fun addCustomTask(
        categoryId: String,
        titleAr: String,
        inputType: TrackerInputType,
        iconName: String = "check_circle",
        defaultUnitAr: String? = null,
        choiceOptions: List<String> = emptyList()
    ) {
        val cleaned = titleAr.trim()
        if (cleaned.isEmpty()) return
        viewModelScope.launch {
            val sanitizedChoices = if (inputType == TrackerInputType.CHOICE) {
                choiceOptions.map { it.trim() }.filter { it.isNotEmpty() }
                    .ifEmpty { listOf("مكتمل", "جزئي", "لم يتم") }
            } else {
                emptyList()
            }
            val cleanedUnit = defaultUnitAr?.trim()?.takeIf { it.isNotEmpty() }
            trackerRepository.addCustomTask(
                categoryId = categoryId,
                titleAr = cleaned,
                inputType = inputType,
                iconName = iconName,
                defaultUnitAr = cleanedUnit,
                allowedUnits = if (cleanedUnit != null) listOf(cleanedUnit) else emptyList(),
                choiceOptions = sanitizedChoices,
                countsTowardDenominator = true
            )
            _statusMessage.value = "تمت إضافة المهمة «$cleaned» بنجاح."
        }
    }

    fun updateTaskDisplay(
        taskId: String,
        newTitleAr: String,
        newIconName: String,
        newUnitAr: String?
    ) {
        val cleaned = newTitleAr.trim()
        if (cleaned.isEmpty()) return
        viewModelScope.launch {
            val ok = trackerRepository.updateTaskDisplay(
                taskId = taskId,
                newTitleAr = cleaned,
                newIconName = newIconName,
                newUnitAr = newUnitAr?.trim()?.takeIf { it.isNotEmpty() }
            )
            if (ok) {
                _statusMessage.value = "تم تحديث المهمة مع الحفاظ على سجلها التاريخي."
            }
        }
    }

    fun setTaskEnabled(taskId: String, enabled: Boolean) {
        viewModelScope.launch {
            trackerRepository.setTaskEnabled(taskId, enabled)
        }
    }

    fun archiveCustomTask(taskId: String) {
        viewModelScope.launch {
            val archived = trackerRepository.archiveCustomTask(taskId)
            _statusMessage.value = if (archived) {
                "تمت أرشفة المهمة المخصصة دون فقدان أي سجل سابق."
            } else {
                "لا يمكن حذف المهام الافتراضية؛ يمكنك تعطيلها مؤقتًا مع بقاء سجلاتها."
            }
        }
    }

    fun restoreCustomTask(taskId: String) {
        viewModelScope.launch {
            if (trackerRepository.restoreCustomTask(taskId)) {
                _statusMessage.value = "تمت استعادة المهمة بنجاح."
            }
        }
    }

    fun moveTaskInCategory(categoryId: String, taskId: String, moveUp: Boolean) {
        val group = uiState.value.activeGroups.firstOrNull { it.category.id == categoryId } ?: return
        val ids = group.tasks.map { it.id }.toMutableList()
        val index = ids.indexOf(taskId)
        if (index == -1) return
        val targetIndex = if (moveUp) index - 1 else index + 1
        if (targetIndex !in ids.indices) return

        val temp = ids[targetIndex]
        ids[targetIndex] = ids[index]
        ids[index] = temp

        viewModelScope.launch {
            trackerRepository.reorderTasksInCategory(ids)
        }
    }

    // ===== Preferences & Privacy =====

    fun updateCurrency(code: String, symbolAr: String) {
        viewModelScope.launch {
            trackerRepository.updateCurrency(code, symbolAr)
            _statusMessage.value = "تم تحديث عملة الصدقة الاختيارية إلى ($symbolAr)."
        }
    }

    fun setHijriDayOffset(offset: Int) {
        viewModelScope.launch {
            trackerRepository.setHijriDayOffset(offset)
        }
    }

    fun setShowCharityAmountInStats(show: Boolean) {
        viewModelScope.launch {
            trackerRepository.setShowCharityAmountInStats(show)
        }
    }

    // ===== Independent Optional Daily Reminders =====

    fun setReminderEnabled(type: TrackerReminderType, enabled: Boolean) {
        viewModelScope.launch {
            val current = trackerRepository.getSettings()
            val updated = type.updateEnabledIn(current, enabled)
            trackerRepository.saveSettings(updated)
            val sync = reminderScheduler.syncAllReminders(updated)
            _permissionVersion.value += 1
            _statusMessage.value = when {
                !enabled -> "تم إيقاف «${type.titleAr}»."
                !sync.hasNotificationPermission -> "تم حفظ التذكير، لكن يرجى منح إذن الإشعارات أولًا لظهوره على جهازك."
                !sync.usedExactAlarms -> "تم تفعيل «${type.titleAr}» بنجاح (توقيت مرن موفر للبطارية)."
                else -> "تم تفعيل «${type.titleAr}» الساعة ${TrackerReminderScheduler.formatTimeArabic12h(type.timeIn(updated))}."
            }
        }
    }

    fun setReminderTime(type: TrackerReminderType, hour: Int, minute: Int) {
        val formatted = TrackerReminderScheduler.formatTimeHHmm(hour, minute)
        viewModelScope.launch {
            val current = trackerRepository.getSettings()
            val updated = type.updateTimeIn(current, formatted)
            trackerRepository.saveSettings(updated)
            reminderScheduler.syncAllReminders(updated)
            _statusMessage.value = "تم ضبط وقت «${type.titleAr}» إلى ${TrackerReminderScheduler.formatTimeArabic12h(formatted)}."
        }
    }

    fun sendTestReminder(type: TrackerReminderType = TrackerReminderType.DAILY_REVIEW) {
        val sent = reminderScheduler.sendTestNotification(type)
        _permissionVersion.value += 1
        _statusMessage.value = if (sent) {
            "تم إرسال إشعار تجريبي لطيف الآن."
        } else {
            "تعذر إرسال الإشعار التجريبي؛ تأكد من منح إذن الإشعارات للتطبيق."
        }
    }

    class Factory(
        private val trackerRepository: TrackerRepository,
        private val reminderScheduler: TrackerReminderScheduler
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return TrackerManageViewModel(trackerRepository, reminderScheduler) as T
        }
    }
}
