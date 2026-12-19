package com.example.fasting.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.fasting.domain.FastingSettings
import com.example.prayer.domain.PrayerSoundMode

@Entity(tableName = "fasting_settings")
data class FastingSettingsEntity(
    @PrimaryKey
    val id: Int = SINGLETON_ID,
    val hijriDayOffset: Int = 0,
    val mondayThursdayEnabled: Boolean = false,
    val mondayEveningEnabled: Boolean = true,
    val thursdayEveningEnabled: Boolean = true,
    val whiteDaysEnabled: Boolean = false,
    val whiteDaysDay12EveningEnabled: Boolean = true,
    val whiteDaysEachEveEnabled: Boolean = false,
    val fajrDayReminderEnabled: Boolean = false,
    val eveningReminderTimeHHmm: String = "20:00",
    val fajrFallbackTimeHHmm: String = "04:30",
    val soundMode: String = PrayerSoundMode.SOFT_TONE.id,
    val vibrate: Boolean = true,
    val updatedAtEpochMs: Long = 0L
) {
    fun toDomainModel(): FastingSettings = FastingSettings(
        hijriDayOffset = hijriDayOffset.coerceIn(-2, 2),
        mondayThursdayEnabled = mondayThursdayEnabled,
        mondayEveningEnabled = mondayEveningEnabled,
        thursdayEveningEnabled = thursdayEveningEnabled,
        whiteDaysEnabled = whiteDaysEnabled,
        whiteDaysDay12EveningEnabled = whiteDaysDay12EveningEnabled,
        whiteDaysEachEveEnabled = whiteDaysEachEveEnabled,
        fajrDayReminderEnabled = fajrDayReminderEnabled,
        eveningReminderTimeHHmm = eveningReminderTimeHHmm,
        fajrFallbackTimeHHmm = fajrFallbackTimeHHmm,
        soundMode = PrayerSoundMode.fromId(soundMode),
        vibrate = vibrate,
        updatedAtEpochMs = updatedAtEpochMs
    )

    companion object {
        const val SINGLETON_ID = 1

        fun fromDomainModel(model: FastingSettings): FastingSettingsEntity = FastingSettingsEntity(
            id = SINGLETON_ID,
            hijriDayOffset = model.hijriDayOffset.coerceIn(-2, 2),
            mondayThursdayEnabled = model.mondayThursdayEnabled,
            mondayEveningEnabled = model.mondayEveningEnabled,
            thursdayEveningEnabled = model.thursdayEveningEnabled,
            whiteDaysEnabled = model.whiteDaysEnabled,
            whiteDaysDay12EveningEnabled = model.whiteDaysDay12EveningEnabled,
            whiteDaysEachEveEnabled = model.whiteDaysEachEveEnabled,
            fajrDayReminderEnabled = model.fajrDayReminderEnabled,
            eveningReminderTimeHHmm = model.eveningReminderTimeHHmm,
            fajrFallbackTimeHHmm = model.fajrFallbackTimeHHmm,
            soundMode = model.soundMode.id,
            vibrate = model.vibrate,
            updatedAtEpochMs = model.updatedAtEpochMs
        )
    }
}
