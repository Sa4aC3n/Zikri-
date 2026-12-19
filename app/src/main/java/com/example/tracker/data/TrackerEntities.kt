package com.example.tracker.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.tracker.domain.DailyTrackerEntry
import com.example.tracker.domain.EntryStatus
import com.example.tracker.domain.TaskApplicabilityRule
import com.example.tracker.domain.TrackerCategory
import com.example.tracker.domain.TrackerInputType
import com.example.tracker.domain.TrackerSettings
import com.example.tracker.domain.TrackerTask

@Entity(
    tableName = "tracker_categories",
    indices = [Index(value = ["sortOrder"])]
)
data class TrackerCategoryEntity(
    @PrimaryKey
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
) {
    fun toDomainModel(): TrackerCategory = TrackerCategory(
        id = id,
        nameAr = nameAr,
        iconName = iconName,
        colorHex = colorHex,
        sortOrder = sortOrder,
        isDefault = isDefault,
        isEnabled = isEnabled,
        isArchived = isArchived,
        createdAtEpochMs = createdAtEpochMs,
        updatedAtEpochMs = updatedAtEpochMs
    )

    companion object {
        fun fromDomainModel(model: TrackerCategory): TrackerCategoryEntity = TrackerCategoryEntity(
            id = model.id,
            nameAr = model.nameAr,
            iconName = model.iconName,
            colorHex = model.colorHex,
            sortOrder = model.sortOrder,
            isDefault = model.isDefault,
            isEnabled = model.isEnabled,
            isArchived = model.isArchived,
            createdAtEpochMs = model.createdAtEpochMs,
            updatedAtEpochMs = model.updatedAtEpochMs
        )
    }
}

@Entity(
    tableName = "tracker_tasks",
    foreignKeys = [
        ForeignKey(
            entity = TrackerCategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["categoryId"]),
        Index(value = ["sortOrder"])
    ]
)
data class TrackerTaskEntity(
    @PrimaryKey
    val id: String,
    val categoryId: String,
    val titleAr: String,
    val subtitleAr: String? = null,
    val iconName: String,
    val inputType: String,
    val choiceOptionsCsv: String? = null,
    val defaultUnitAr: String? = null,
    val allowedUnitsCsv: String? = null,
    val defaultTargetCount: Int? = null,
    val applicabilityRule: String = TaskApplicabilityRule.DAILY.name,
    val countsTowardDenominator: Boolean = true,
    val isPrivateAmount: Boolean = false,
    val sortOrder: Int,
    val isDefault: Boolean,
    val isEnabled: Boolean = true,
    val isArchived: Boolean = false,
    val createdAtEpochMs: Long = 0L,
    val updatedAtEpochMs: Long = 0L
) {
    fun toDomainModel(): TrackerTask = TrackerTask(
        id = id,
        categoryId = categoryId,
        titleAr = titleAr,
        subtitleAr = subtitleAr,
        iconName = iconName,
        inputType = TrackerInputType.fromName(inputType),
        choiceOptions = choiceOptionsCsv?.split(",")?.map { it.trim() }?.filter { it.isNotEmpty() }.orEmpty(),
        defaultUnitAr = defaultUnitAr,
        allowedUnits = allowedUnitsCsv?.split(",")?.map { it.trim() }?.filter { it.isNotEmpty() }.orEmpty(),
        defaultTargetCount = defaultTargetCount,
        applicabilityRule = TaskApplicabilityRule.fromName(applicabilityRule),
        countsTowardDenominator = countsTowardDenominator,
        isPrivateAmount = isPrivateAmount,
        sortOrder = sortOrder,
        isDefault = isDefault,
        isEnabled = isEnabled,
        isArchived = isArchived,
        createdAtEpochMs = createdAtEpochMs,
        updatedAtEpochMs = updatedAtEpochMs
    )

    companion object {
        fun fromDomainModel(model: TrackerTask): TrackerTaskEntity = TrackerTaskEntity(
            id = model.id,
            categoryId = model.categoryId,
            titleAr = model.titleAr,
            subtitleAr = model.subtitleAr,
            iconName = model.iconName,
            inputType = model.inputType.name,
            choiceOptionsCsv = model.choiceOptions.takeIf { it.isNotEmpty() }?.joinToString(","),
            defaultUnitAr = model.defaultUnitAr,
            allowedUnitsCsv = model.allowedUnits.takeIf { it.isNotEmpty() }?.joinToString(","),
            defaultTargetCount = model.defaultTargetCount,
            applicabilityRule = model.applicabilityRule.name,
            countsTowardDenominator = model.countsTowardDenominator,
            isPrivateAmount = model.isPrivateAmount,
            sortOrder = model.sortOrder,
            isDefault = model.isDefault,
            isEnabled = model.isEnabled,
            isArchived = model.isArchived,
            createdAtEpochMs = model.createdAtEpochMs,
            updatedAtEpochMs = model.updatedAtEpochMs
        )
    }
}

@Entity(
    tableName = "daily_tracker_entries",
    foreignKeys = [
        ForeignKey(
            entity = TrackerTaskEntity::class,
            parentColumns = ["id"],
            childColumns = ["taskId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["dateString", "taskId", "entryIndex"], unique = true),
        Index(value = ["year", "month"]),
        Index(value = ["dateString"]),
        Index(value = ["taskId"])
    ]
)
data class DailyTrackerEntryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val dateString: String,
    val year: Int,
    val month: Int,
    val dayOfMonth: Int,
    val taskId: String,
    val entryIndex: Int = 0,
    val status: String = EntryStatus.UNRECORDED.name,
    val selectedChoice: String? = null,
    val countValue: Int? = null,
    val quantityValue: Double? = null,
    val quantityUnit: String? = null,
    val noteText: String? = null,
    val updatedAtEpochMs: Long = 0L
) {
    fun toDomainModel(): DailyTrackerEntry = DailyTrackerEntry(
        id = id,
        dateString = dateString,
        year = year,
        month = month,
        dayOfMonth = dayOfMonth,
        taskId = taskId,
        entryIndex = entryIndex,
        status = EntryStatus.fromName(status),
        selectedChoice = selectedChoice,
        countValue = countValue,
        quantityValue = quantityValue,
        quantityUnit = quantityUnit,
        noteText = noteText,
        updatedAtEpochMs = updatedAtEpochMs
    )

    companion object {
        fun fromDomainModel(model: DailyTrackerEntry): DailyTrackerEntryEntity = DailyTrackerEntryEntity(
            id = model.id,
            dateString = model.dateString,
            year = model.year,
            month = model.month,
            dayOfMonth = model.dayOfMonth,
            taskId = model.taskId,
            entryIndex = model.entryIndex,
            status = model.status.name,
            selectedChoice = model.selectedChoice,
            countValue = model.countValue,
            quantityValue = model.quantityValue,
            quantityUnit = model.quantityUnit,
            noteText = model.noteText,
            updatedAtEpochMs = model.updatedAtEpochMs
        )
    }
}

@Entity(tableName = "tracker_settings")
data class TrackerSettingsEntity(
    @PrimaryKey
    val id: Int = SINGLETON_ID,
    val currencyCode: String = "EGP",
    val currencySymbolAr: String = "ج.م",
    val showCharityAmountInStats: Boolean = false,
    val hijriDayOffset: Int = 0,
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
) {
    fun toDomainModel(): TrackerSettings = TrackerSettings(
        currencyCode = currencyCode,
        currencySymbolAr = currencySymbolAr,
        showCharityAmountInStats = showCharityAmountInStats,
        hijriDayOffset = hijriDayOffset,
        dailyReviewReminderEnabled = dailyReviewReminderEnabled,
        dailyReviewReminderTime = dailyReviewReminderTime,
        morningAdhkarReminderEnabled = morningAdhkarReminderEnabled,
        morningAdhkarReminderTime = morningAdhkarReminderTime,
        eveningAdhkarReminderEnabled = eveningAdhkarReminderEnabled,
        eveningAdhkarReminderTime = eveningAdhkarReminderTime,
        quranWirdReminderEnabled = quranWirdReminderEnabled,
        quranWirdReminderTime = quranWirdReminderTime,
        dailyDeedsReminderEnabled = dailyDeedsReminderEnabled,
        dailyDeedsReminderTime = dailyDeedsReminderTime,
        updatedAtEpochMs = updatedAtEpochMs
    )

    companion object {
        const val SINGLETON_ID = 1

        fun fromDomainModel(model: TrackerSettings): TrackerSettingsEntity = TrackerSettingsEntity(
            id = SINGLETON_ID,
            currencyCode = model.currencyCode,
            currencySymbolAr = model.currencySymbolAr,
            showCharityAmountInStats = model.showCharityAmountInStats,
            hijriDayOffset = model.hijriDayOffset,
            dailyReviewReminderEnabled = model.dailyReviewReminderEnabled,
            dailyReviewReminderTime = model.dailyReviewReminderTime,
            morningAdhkarReminderEnabled = model.morningAdhkarReminderEnabled,
            morningAdhkarReminderTime = model.morningAdhkarReminderTime,
            eveningAdhkarReminderEnabled = model.eveningAdhkarReminderEnabled,
            eveningAdhkarReminderTime = model.eveningAdhkarReminderTime,
            quranWirdReminderEnabled = model.quranWirdReminderEnabled,
            quranWirdReminderTime = model.quranWirdReminderTime,
            dailyDeedsReminderEnabled = model.dailyDeedsReminderEnabled,
            dailyDeedsReminderTime = model.dailyDeedsReminderTime,
            updatedAtEpochMs = model.updatedAtEpochMs
        )
    }
}
