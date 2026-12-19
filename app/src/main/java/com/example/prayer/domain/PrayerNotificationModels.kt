package com.example.prayer.domain

import java.time.ZonedDateTime

enum class PrayerSoundMode(val id: String, val titleAr: String) {
    DEFAULT_SOUND("DEFAULT_SOUND", "صوت الإشعار"),
    SOFT_TONE("SOFT_TONE", "نغمة هادئة"),
    SILENT("SILENT", "صامت");

    companion object {
        fun fromId(id: String?): PrayerSoundMode {
            return entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: DEFAULT_SOUND
        }
    }
}

enum class PrayerContentPreference(val id: String, val titleAr: String) {
    AUTO_ROTATE("AUTO_ROTATE", "تلقائي (آيات وأحاديث)"),
    QURAN_ONLY("QURAN_ONLY", "آيات قرآنية فقط"),
    HADITH_ONLY("HADITH_ONLY", "أحاديث صحيحة فقط"),
    NONE("NONE", "تنبيه مختصر فقط");

    companion object {
        fun fromId(id: String?): PrayerContentPreference {
            return entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: AUTO_ROTATE
        }
    }
}

/**
 * Per-prayer independent notification settings for each of the 5 obligatory prayers.
 * Default: enabled at prayer time with verified faith content; pre-prayer reminder is OFF by default.
 */
data class PrayerNotificationConfig(
    val prayerType: PrayerType,
    val enabled: Boolean = true,
    val notifyAtTime: Boolean = true,
    val preReminderMinutes: Int = 0,
    val soundMode: PrayerSoundMode = PrayerSoundMode.DEFAULT_SOUND,
    val vibrate: Boolean = true,
    val contentPreference: PrayerContentPreference = PrayerContentPreference.AUTO_ROTATE,
    val updatedAtEpochMs: Long = 0L
) {
    init {
        require(prayerType.isObligatoryPrayer) {
            "Prayer notifications only apply to the 5 obligatory prayers, not $prayerType"
        }
    }

    companion object {
        val PRE_REMINDER_OPTIONS_MINUTES = listOf(0, 5, 10, 15, 20, 30)

        fun defaultForAllObligatory(): List<PrayerNotificationConfig> {
            return PrayerType.OBLIGATORY_PRAYERS.map { PrayerNotificationConfig(prayerType = it) }
        }
    }
}

enum class PrayerAlarmKind(val id: String, val labelAr: String) {
    AT_TIME("PRAYER_AT_TIME", "عند دخول الوقت"),
    PRE_REMINDER("PRAYER_PRE", "قبل الصلاة");

    companion object {
        fun fromId(id: String?): PrayerAlarmKind {
            return entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: AT_TIME
        }
    }
}

data class ScheduledPrayerAlarm(
    val prayerType: PrayerType,
    val kind: PrayerAlarmKind,
    val triggerTime: ZonedDateTime,
    val prayerDateString: String,
    val requestCode: Int,
    val dedupKey: String,
    val preReminderMinutes: Int = 0
)

data class PrayerAlarmSyncResult(
    val scheduledAlarms: List<ScheduledPrayerAlarm>,
    val cancelledCount: Int,
    val usedExactAlarms: Boolean,
    val hasNotificationPermission: Boolean,
    val cityConfigured: Boolean
)
