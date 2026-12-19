package com.example.prayer.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.prayer.domain.PrayerContentPreference
import com.example.prayer.domain.PrayerNotificationConfig
import com.example.prayer.domain.PrayerSoundMode
import com.example.prayer.domain.PrayerType

@Entity(tableName = "prayer_notification_configs")
data class PrayerNotificationConfigEntity(
    @PrimaryKey
    val prayerType: String,
    val enabled: Boolean = true,
    val notifyAtTime: Boolean = true,
    val preReminderMinutes: Int = 0,
    val soundMode: String = PrayerSoundMode.DEFAULT_SOUND.id,
    val vibrate: Boolean = true,
    val contentPreference: String = PrayerContentPreference.AUTO_ROTATE.id,
    val updatedAtEpochMs: Long = 0L
) {
    fun toDomainModel(): PrayerNotificationConfig {
        val type = PrayerType.OBLIGATORY_PRAYERS.firstOrNull {
            it.name.equals(prayerType, ignoreCase = true)
        } ?: PrayerType.FAJR
        return PrayerNotificationConfig(
            prayerType = type,
            enabled = enabled,
            notifyAtTime = notifyAtTime,
            preReminderMinutes = preReminderMinutes.coerceIn(0, 60),
            soundMode = PrayerSoundMode.fromId(soundMode),
            vibrate = vibrate,
            contentPreference = PrayerContentPreference.fromId(contentPreference),
            updatedAtEpochMs = updatedAtEpochMs
        )
    }

    companion object {
        fun fromDomainModel(config: PrayerNotificationConfig): PrayerNotificationConfigEntity {
            return PrayerNotificationConfigEntity(
                prayerType = config.prayerType.name,
                enabled = config.enabled,
                notifyAtTime = config.notifyAtTime,
                preReminderMinutes = config.preReminderMinutes.coerceIn(0, 60),
                soundMode = config.soundMode.id,
                vibrate = config.vibrate,
                contentPreference = config.contentPreference.id,
                updatedAtEpochMs = config.updatedAtEpochMs
            )
        }
    }
}

@Entity(
    tableName = "notification_delivery_log",
    indices = [
        Index(value = ["dedupKey"], unique = true),
        Index(value = ["category", "deliveredAtEpochMs"])
    ]
)
data class NotificationDeliveryLogEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val dedupKey: String,
    val category: String,
    val prayerType: String? = null,
    val contentId: String? = null,
    val dateString: String,
    val deliveredAtEpochMs: Long
)
