package com.example.prayer.data

import com.example.prayer.domain.PrayerContentPreference
import com.example.prayer.domain.PrayerNotificationConfig
import com.example.prayer.domain.PrayerSoundMode
import com.example.prayer.domain.PrayerType
import com.example.prayer.domain.VerifiedPrayerContent
import com.example.prayer.domain.VerifiedPrayerContentCatalog
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class PrayerNotificationRepository(
    private val dao: PrayerNotificationDao
) {
    suspend fun ensureDefaultsSeeded() {
        val now = System.currentTimeMillis()
        dao.insertConfigsIfMissing(
            PrayerNotificationConfig.defaultForAllObligatory().map {
                PrayerNotificationConfigEntity.fromDomainModel(it.copy(updatedAtEpochMs = now))
            }
        )
    }

    val configsFlow: Flow<List<PrayerNotificationConfig>> = dao.observeAllConfigs().map { entities ->
        normalizeOrderedConfigs(entities)
    }

    suspend fun getAllConfigs(): List<PrayerNotificationConfig> {
        ensureDefaultsSeeded()
        return normalizeOrderedConfigs(dao.getAllConfigs())
    }

    suspend fun getConfig(prayerType: PrayerType): PrayerNotificationConfig {
        require(prayerType.isObligatoryPrayer)
        ensureDefaultsSeeded()
        return dao.getConfig(prayerType.name)?.toDomainModel()
            ?: PrayerNotificationConfig(prayerType = prayerType)
    }

    suspend fun saveConfig(config: PrayerNotificationConfig) {
        dao.upsertConfig(
            PrayerNotificationConfigEntity.fromDomainModel(
                config.copy(updatedAtEpochMs = System.currentTimeMillis())
            )
        )
    }

    suspend fun setEnabled(prayerType: PrayerType, enabled: Boolean): PrayerNotificationConfig {
        val updated = getConfig(prayerType).copy(enabled = enabled)
        saveConfig(updated)
        return updated
    }

    suspend fun setNotifyAtTime(prayerType: PrayerType, notifyAtTime: Boolean): PrayerNotificationConfig {
        val updated = getConfig(prayerType).copy(notifyAtTime = notifyAtTime)
        saveConfig(updated)
        return updated
    }

    suspend fun setPreReminderMinutes(prayerType: PrayerType, minutes: Int): PrayerNotificationConfig {
        val updated = getConfig(prayerType).copy(preReminderMinutes = minutes.coerceIn(0, 60))
        saveConfig(updated)
        return updated
    }

    suspend fun setSoundMode(prayerType: PrayerType, mode: PrayerSoundMode): PrayerNotificationConfig {
        val updated = getConfig(prayerType).copy(soundMode = mode)
        saveConfig(updated)
        return updated
    }

    suspend fun setVibrate(prayerType: PrayerType, vibrate: Boolean): PrayerNotificationConfig {
        val updated = getConfig(prayerType).copy(vibrate = vibrate)
        saveConfig(updated)
        return updated
    }

    suspend fun setContentPreference(
        prayerType: PrayerType,
        preference: PrayerContentPreference
    ): PrayerNotificationConfig {
        val updated = getConfig(prayerType).copy(contentPreference = preference)
        saveConfig(updated)
        return updated
    }

    /**
     * Checks whether [dedupKey] has already been delivered.
     */
    suspend fun hasDelivered(dedupKey: String): Boolean {
        return dao.hasDeliveredKey(dedupKey)
    }

    /**
     * Atomically records delivery in Room. Returns true if newly recorded, false if duplicate.
     */
    suspend fun recordDeliveryIfNew(
        dedupKey: String,
        category: String,
        prayerType: PrayerType?,
        contentId: String?,
        dateString: String,
        nowEpochMs: Long = System.currentTimeMillis()
    ): Boolean {
        val rowId = dao.insertDeliveryLogIfNew(
            NotificationDeliveryLogEntity(
                dedupKey = dedupKey,
                category = category,
                prayerType = prayerType?.name,
                contentId = contentId,
                dateString = dateString,
                deliveredAtEpochMs = nowEpochMs
            )
        )
        return rowId != -1L
    }

    /**
     * Picks the next verified approved Islamic text for [prayerType] avoiding recent repeats.
     */
    suspend fun selectNextVerifiedContent(
        prayerType: PrayerType,
        preference: PrayerContentPreference
    ): VerifiedPrayerContent? {
        val recentIds = dao.getRecentContentIdsForPrayer(prayerType.name, limit = 20)
        return VerifiedPrayerContentCatalog.selectNextVerifiedContent(
            prayerType = prayerType,
            preference = preference,
            recentContentIds = recentIds
        )
    }

    suspend fun getRecentDeliveryLogs(limit: Int = 30): List<NotificationDeliveryLogEntity> {
        return dao.getRecentDeliveryLogs(limit)
    }

    private fun normalizeOrderedConfigs(
        entities: List<PrayerNotificationConfigEntity>
    ): List<PrayerNotificationConfig> {
        val byPrayer = entities.associateBy { it.prayerType }
        return PrayerType.OBLIGATORY_PRAYERS.map { prayer ->
            byPrayer[prayer.name]?.toDomainModel()
                ?: PrayerNotificationConfig(prayerType = prayer)
        }
    }
}
