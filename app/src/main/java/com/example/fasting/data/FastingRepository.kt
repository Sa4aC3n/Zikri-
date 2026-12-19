package com.example.fasting.data

import com.example.fasting.domain.FastingSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FastingRepository(
    private val fastingDao: FastingDao
) {
    val settingsFlow: Flow<FastingSettings> = fastingDao.observeSettings().map { entity ->
        entity?.toDomainModel() ?: FastingSettings()
    }

    suspend fun getSettings(): FastingSettings {
        return fastingDao.getSettings()?.toDomainModel() ?: FastingSettings()
    }

    suspend fun updateSettings(transform: (FastingSettings) -> FastingSettings): FastingSettings {
        val updated = transform(getSettings()).copy(updatedAtEpochMs = System.currentTimeMillis())
        fastingDao.upsertSettings(FastingSettingsEntity.fromDomainModel(updated))
        return updated
    }
}
