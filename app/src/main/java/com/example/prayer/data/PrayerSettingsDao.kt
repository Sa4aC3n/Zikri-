package com.example.prayer.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PrayerSettingsDao {

    @Query("SELECT * FROM prayer_settings WHERE id = 1 LIMIT 1")
    fun observeSettings(): Flow<PrayerSettingsEntity?>

    @Query("SELECT * FROM prayer_settings WHERE id = 1 LIMIT 1")
    suspend fun getSettings(): PrayerSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSettings(entity: PrayerSettingsEntity)
}
