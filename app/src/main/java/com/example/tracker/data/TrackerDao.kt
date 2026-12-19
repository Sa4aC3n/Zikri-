package com.example.tracker.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface TrackerDao {

    // ===== Categories =====
    @Query("SELECT * FROM tracker_categories ORDER BY sortOrder ASC, createdAtEpochMs ASC")
    fun observeAllCategories(): Flow<List<TrackerCategoryEntity>>

    @Query("SELECT * FROM tracker_categories ORDER BY sortOrder ASC, createdAtEpochMs ASC")
    suspend fun getAllCategories(): List<TrackerCategoryEntity>

    @Query("SELECT * FROM tracker_categories WHERE id = :id LIMIT 1")
    suspend fun getCategoryById(id: String): TrackerCategoryEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCategoriesIfMissing(categories: List<TrackerCategoryEntity>)

    @Upsert
    suspend fun upsertCategory(category: TrackerCategoryEntity)

    @Query("UPDATE tracker_categories SET isEnabled = :enabled, updatedAtEpochMs = :updatedAt WHERE id = :id")
    suspend fun setCategoryEnabled(id: String, enabled: Boolean, updatedAt: Long)

    @Query("UPDATE tracker_categories SET isArchived = :archived, isEnabled = :enabled, updatedAtEpochMs = :updatedAt WHERE id = :id AND isDefault = 0")
    suspend fun archiveCustomCategory(id: String, archived: Boolean, enabled: Boolean, updatedAt: Long): Int

    @Query("UPDATE tracker_categories SET isArchived = 0, isEnabled = 1, updatedAtEpochMs = :updatedAt WHERE id = :id AND isDefault = 0")
    suspend fun restoreCustomCategory(id: String, updatedAt: Long): Int

    @Query("SELECT COALESCE(MAX(sortOrder), 0) FROM tracker_categories")
    suspend fun getMaxCategorySortOrder(): Int

    // ===== Tasks =====
    @Query("SELECT * FROM tracker_tasks ORDER BY sortOrder ASC, createdAtEpochMs ASC")
    fun observeAllTasks(): Flow<List<TrackerTaskEntity>>

    @Query("SELECT * FROM tracker_tasks ORDER BY sortOrder ASC, createdAtEpochMs ASC")
    suspend fun getAllTasks(): List<TrackerTaskEntity>

    @Query("SELECT * FROM tracker_tasks WHERE id = :id LIMIT 1")
    suspend fun getTaskById(id: String): TrackerTaskEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertTasksIfMissing(tasks: List<TrackerTaskEntity>)

    @Upsert
    suspend fun upsertTask(task: TrackerTaskEntity)

    @Update
    suspend fun updateTasks(tasks: List<TrackerTaskEntity>)

    @Query("UPDATE tracker_tasks SET isEnabled = :enabled, updatedAtEpochMs = :updatedAt WHERE id = :id")
    suspend fun setTaskEnabled(id: String, enabled: Boolean, updatedAt: Long)

    @Query("UPDATE tracker_tasks SET isArchived = :archived, isEnabled = :enabled, updatedAtEpochMs = :updatedAt WHERE id = :id AND isDefault = 0")
    suspend fun archiveCustomTask(id: String, archived: Boolean, enabled: Boolean, updatedAt: Long): Int

    @Query("UPDATE tracker_tasks SET isArchived = 0, isEnabled = 1, updatedAtEpochMs = :updatedAt WHERE id = :id AND isDefault = 0")
    suspend fun restoreCustomTask(id: String, updatedAt: Long): Int

    @Query("SELECT COALESCE(MAX(sortOrder), 0) FROM tracker_tasks WHERE categoryId = :categoryId")
    suspend fun getMaxTaskSortOrder(categoryId: String): Int

    // ===== Daily Entries =====
    @Query("SELECT * FROM daily_tracker_entries WHERE dateString = :dateString ORDER BY entryIndex ASC, id ASC")
    fun observeEntriesForDate(dateString: String): Flow<List<DailyTrackerEntryEntity>>

    @Query("SELECT * FROM daily_tracker_entries WHERE dateString = :dateString ORDER BY entryIndex ASC, id ASC")
    suspend fun getEntriesForDate(dateString: String): List<DailyTrackerEntryEntity>

    @Query("SELECT * FROM daily_tracker_entries WHERE year = :year AND month = :month ORDER BY dateString ASC, entryIndex ASC")
    fun observeEntriesForMonth(year: Int, month: Int): Flow<List<DailyTrackerEntryEntity>>

    @Query("SELECT * FROM daily_tracker_entries WHERE year = :year AND month = :month ORDER BY dateString ASC, entryIndex ASC")
    suspend fun getEntriesForMonth(year: Int, month: Int): List<DailyTrackerEntryEntity>

    @Query("SELECT * FROM daily_tracker_entries WHERE year = :year ORDER BY dateString ASC, entryIndex ASC")
    fun observeEntriesForYear(year: Int): Flow<List<DailyTrackerEntryEntity>>

    @Query("SELECT * FROM daily_tracker_entries WHERE year = :year ORDER BY dateString ASC, entryIndex ASC")
    suspend fun getEntriesForYear(year: Int): List<DailyTrackerEntryEntity>

    @Query("SELECT * FROM daily_tracker_entries WHERE dateString = :dateString AND taskId = :taskId AND entryIndex = :entryIndex LIMIT 1")
    suspend fun getEntry(dateString: String, taskId: String, entryIndex: Int = 0): DailyTrackerEntryEntity?

    @Query("SELECT * FROM daily_tracker_entries WHERE taskId = :taskId ORDER BY dateString DESC, entryIndex ASC")
    suspend fun getAllEntriesForTask(taskId: String): List<DailyTrackerEntryEntity>

    @Query("SELECT COALESCE(MAX(entryIndex), -1) FROM daily_tracker_entries WHERE dateString = :dateString AND taskId = :taskId")
    suspend fun getMaxEntryIndex(dateString: String, taskId: String): Int

    @Upsert
    suspend fun upsertEntry(entry: DailyTrackerEntryEntity): Long

    @Query("SELECT DISTINCT year FROM daily_tracker_entries WHERE status != 'UNRECORDED' ORDER BY year DESC")
    fun observeRecordedYears(): Flow<List<Int>>

    @Query("SELECT DISTINCT year FROM daily_tracker_entries WHERE status != 'UNRECORDED' ORDER BY year DESC")
    suspend fun getRecordedYears(): List<Int>

    // ===== Tracker Settings =====
    @Query("SELECT * FROM tracker_settings WHERE id = 1 LIMIT 1")
    fun observeSettings(): Flow<TrackerSettingsEntity?>

    @Query("SELECT * FROM tracker_settings WHERE id = 1 LIMIT 1")
    suspend fun getSettings(): TrackerSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSettings(settings: TrackerSettingsEntity)
}
