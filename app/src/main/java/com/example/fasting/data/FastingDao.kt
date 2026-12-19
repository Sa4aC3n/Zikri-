package com.example.fasting.data

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface FastingDao {

    @Query("SELECT * FROM fasting_settings WHERE id = 1 LIMIT 1")
    fun observeSettings(): Flow<FastingSettingsEntity?>

    @Query("SELECT * FROM fasting_settings WHERE id = 1 LIMIT 1")
    suspend fun getSettings(): FastingSettingsEntity?

    @Upsert
    suspend fun upsertSettings(entity: FastingSettingsEntity)
}
