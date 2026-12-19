package com.example.prayer.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface PrayerNotificationDao {

    @Query("SELECT * FROM prayer_notification_configs")
    fun observeAllConfigs(): Flow<List<PrayerNotificationConfigEntity>>

    @Query("SELECT * FROM prayer_notification_configs")
    suspend fun getAllConfigs(): List<PrayerNotificationConfigEntity>

    @Query("SELECT * FROM prayer_notification_configs WHERE prayerType = :prayerType LIMIT 1")
    suspend fun getConfig(prayerType: String): PrayerNotificationConfigEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertConfigsIfMissing(configs: List<PrayerNotificationConfigEntity>)

    @Upsert
    suspend fun upsertConfig(config: PrayerNotificationConfigEntity)

    /**
     * Atomically records a notification delivery keyed by unique [dedupKey].
     * Returns -1L if this exact notification event was already recorded (duplicate prevention).
     */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertDeliveryLogIfNew(log: NotificationDeliveryLogEntity): Long

    @Query("SELECT EXISTS(SELECT 1 FROM notification_delivery_log WHERE dedupKey = :dedupKey)")
    suspend fun hasDeliveredKey(dedupKey: String): Boolean

    @Query(
        """
        SELECT contentId FROM notification_delivery_log
        WHERE prayerType = :prayerType AND contentId IS NOT NULL
        ORDER BY deliveredAtEpochMs DESC
        LIMIT :limit
        """
    )
    suspend fun getRecentContentIdsForPrayer(prayerType: String, limit: Int = 20): List<String>

    @Query("SELECT * FROM notification_delivery_log ORDER BY deliveredAtEpochMs DESC LIMIT :limit")
    suspend fun getRecentDeliveryLogs(limit: Int = 30): List<NotificationDeliveryLogEntity>

    @Query("DELETE FROM notification_delivery_log WHERE deliveredAtEpochMs < :olderThanEpochMs")
    suspend fun pruneOldLogs(olderThanEpochMs: Long)
}
