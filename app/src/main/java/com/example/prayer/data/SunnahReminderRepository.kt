package com.example.prayer.data

import com.example.prayer.domain.SunnahReminderSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SunnahReminderRepository(
    private val dao: SunnahReminderDao
) {
    val settingsFlow: Flow<SunnahReminderSettings> = dao.observeSettings().map { entity ->
        entity?.toDomainModel() ?: SunnahReminderSettings()
    }

    suspend fun getSettings(): SunnahReminderSettings {
        return dao.getSettings()?.toDomainModel() ?: SunnahReminderSettings()
    }

    suspend fun saveSettings(settings: SunnahReminderSettings) {
        dao.upsertSettings(
            SunnahReminderSettingsEntity.fromDomainModel(
                settings.copy(updatedAtEpochMs = System.currentTimeMillis())
            )
        )
    }

    suspend fun updateSettings(transform: (SunnahReminderSettings) -> SunnahReminderSettings): SunnahReminderSettings {
        val current = getSettings()
        val updated = transform(current).copy(updatedAtEpochMs = System.currentTimeMillis())
        dao.upsertSettings(SunnahReminderSettingsEntity.fromDomainModel(updated))
        return updated
    }
}
