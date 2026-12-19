package com.example.prayer.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.prayer.domain.PrayerSoundMode
import com.example.prayer.domain.QiyamReminderMode
import com.example.prayer.domain.SunnahReminderSettings

@Entity(tableName = "sunnah_reminder_settings")
data class SunnahReminderSettingsEntity(
    @PrimaryKey
    val id: Int = SINGLETON_ID,
    val duhaEnabled: Boolean = false,
    val duhaPrimaryTimeHHmm: String = "09:00",
    val duhaSecondEnabled: Boolean = false,
    val duhaSecondTimeHHmm: String = "10:30",
    val duhaSoundMode: String = PrayerSoundMode.DEFAULT_SOUND.id,
    val duhaVibrate: Boolean = true,
    val qiyamEnabled: Boolean = false,
    val qiyamMode: String = QiyamReminderMode.AT_LAST_THIRD_START.id,
    val qiyamMinutesBeforeLastThird: Int = 15,
    val qiyamCustomTimeHHmm: String = "02:30",
    val qiyamSoundMode: String = PrayerSoundMode.SOFT_TONE.id,
    val qiyamVibrate: Boolean = true,
    val witrEnabled: Boolean = false,
    val witrTimeHHmm: String = "22:30",
    val witrSoundMode: String = PrayerSoundMode.SOFT_TONE.id,
    val witrVibrate: Boolean = true,
    val rawatibEnabled: Boolean = false,
    val rawatibFajrBefore: Boolean = true,
    val rawatibDhuhrBefore: Boolean = true,
    val rawatibDhuhrAfter: Boolean = true,
    val rawatibMaghribAfter: Boolean = true,
    val rawatibIshaAfter: Boolean = true,
    val rawatibSoundMode: String = PrayerSoundMode.SOFT_TONE.id,
    val rawatibVibrate: Boolean = true,
    val updatedAtEpochMs: Long = 0L
) {
    fun toDomainModel(): SunnahReminderSettings = SunnahReminderSettings(
        duhaEnabled = duhaEnabled,
        duhaPrimaryTimeHHmm = duhaPrimaryTimeHHmm,
        duhaSecondEnabled = duhaSecondEnabled,
        duhaSecondTimeHHmm = duhaSecondTimeHHmm,
        duhaSoundMode = PrayerSoundMode.fromId(duhaSoundMode),
        duhaVibrate = duhaVibrate,
        qiyamEnabled = qiyamEnabled,
        qiyamMode = QiyamReminderMode.fromId(qiyamMode),
        qiyamMinutesBeforeLastThird = qiyamMinutesBeforeLastThird.coerceIn(5, 120),
        qiyamCustomTimeHHmm = qiyamCustomTimeHHmm,
        qiyamSoundMode = PrayerSoundMode.fromId(qiyamSoundMode),
        qiyamVibrate = qiyamVibrate,
        witrEnabled = witrEnabled,
        witrTimeHHmm = witrTimeHHmm,
        witrSoundMode = PrayerSoundMode.fromId(witrSoundMode),
        witrVibrate = witrVibrate,
        rawatibEnabled = rawatibEnabled,
        rawatibFajrBefore = rawatibFajrBefore,
        rawatibDhuhrBefore = rawatibDhuhrBefore,
        rawatibDhuhrAfter = rawatibDhuhrAfter,
        rawatibMaghribAfter = rawatibMaghribAfter,
        rawatibIshaAfter = rawatibIshaAfter,
        rawatibSoundMode = PrayerSoundMode.fromId(rawatibSoundMode),
        rawatibVibrate = rawatibVibrate,
        updatedAtEpochMs = updatedAtEpochMs
    )

    companion object {
        const val SINGLETON_ID = 1

        fun fromDomainModel(model: SunnahReminderSettings): SunnahReminderSettingsEntity {
            return SunnahReminderSettingsEntity(
                id = SINGLETON_ID,
                duhaEnabled = model.duhaEnabled,
                duhaPrimaryTimeHHmm = model.duhaPrimaryTimeHHmm,
                duhaSecondEnabled = model.duhaSecondEnabled,
                duhaSecondTimeHHmm = model.duhaSecondTimeHHmm,
                duhaSoundMode = model.duhaSoundMode.id,
                duhaVibrate = model.duhaVibrate,
                qiyamEnabled = model.qiyamEnabled,
                qiyamMode = model.qiyamMode.id,
                qiyamMinutesBeforeLastThird = model.qiyamMinutesBeforeLastThird.coerceIn(5, 120),
                qiyamCustomTimeHHmm = model.qiyamCustomTimeHHmm,
                qiyamSoundMode = model.qiyamSoundMode.id,
                qiyamVibrate = model.qiyamVibrate,
                witrEnabled = model.witrEnabled,
                witrTimeHHmm = model.witrTimeHHmm,
                witrSoundMode = model.witrSoundMode.id,
                witrVibrate = model.witrVibrate,
                rawatibEnabled = model.rawatibEnabled,
                rawatibFajrBefore = model.rawatibFajrBefore,
                rawatibDhuhrBefore = model.rawatibDhuhrBefore,
                rawatibDhuhrAfter = model.rawatibDhuhrAfter,
                rawatibMaghribAfter = model.rawatibMaghribAfter,
                rawatibIshaAfter = model.rawatibIshaAfter,
                rawatibSoundMode = model.rawatibSoundMode.id,
                rawatibVibrate = model.rawatibVibrate,
                updatedAtEpochMs = model.updatedAtEpochMs
            )
        }
    }
}
