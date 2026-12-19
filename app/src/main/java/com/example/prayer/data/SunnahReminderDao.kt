package com.example.prayer.data

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface SunnahReminderDao {

    @Query("SELECT * FROM sunnah_reminder_settings WHERE id = 1 LIMIT 1")
    fun observeSettings(): Flow<SunnahReminderSettingsEntity?>

    @Query("SELECT * FROM sunnah_reminder_settings WHERE id = 1 LIMIT 1")
    suspend fun getSettings(): SunnahReminderSettingsEntity?

    @Upsert
    suspend fun upsertSettings(entity: SunnahReminderSettingsEntity)
}
