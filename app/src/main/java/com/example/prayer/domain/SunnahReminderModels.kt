package com.example.prayer.domain

import java.time.Duration
import java.time.ZonedDateTime

enum class QiyamReminderMode(val id: String, val titleAr: String) {
    AT_LAST_THIRD_START("AT_LAST_THIRD_START", "عند بداية الثلث الأخير"),
    BEFORE_LAST_THIRD("BEFORE_LAST_THIRD", "قبل بداية الثلث الأخير"),
    CUSTOM_TIME("CUSTOM_TIME", "وقت مخصص داخل الليل");

    companion object {
        fun fromId(id: String?): QiyamReminderMode {
            return entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: AT_LAST_THIRD_START
        }
    }
}

enum class SunnahAlarmSlot(
    val id: String,
    val requestCode: Int,
    val titleAr: String,
    val categoryAr: String
) {
    DUHA_PRIMARY("DUHA_PRIMARY", 6401, "تذكير صلاة الضحى", "فضل صلاة الضحى"),
    DUHA_SECONDARY("DUHA_SECONDARY", 6402, "تذكير صلاة الضحى (ثانٍ)", "فضل صلاة الضحى"),
    QIYAM("QIYAM", 6403, "تذكير قيام الليل والثلث الأخير", "فضل قيام الليل"),
    WITR("WITR", 6404, "تذكير صلاة الوتر", "فضل صلاة الوتر"),
    RAWATIB_FAJR_BEFORE("RAWATIB_FAJR_BEFORE", 6411, "سنة الفجر القبلية", "فضل السنن الرواتب"),
    RAWATIB_DHUHR_BEFORE("RAWATIB_DHUHR_BEFORE", 6412, "سنة الظهر القبلية", "فضل السنن الرواتب"),
    RAWATIB_DHUHR_AFTER("RAWATIB_DHUHR_AFTER", 6413, "سنة الظهر البعدية", "فضل السنن الرواتب"),
    RAWATIB_MAGHRIB_AFTER("RAWATIB_MAGHRIB_AFTER", 6414, "سنة المغرب البعدية", "فضل السنن الرواتب"),
    RAWATIB_ISHA_AFTER("RAWATIB_ISHA_AFTER", 6415, "سنة العشاء البعدية", "فضل السنن الرواتب");

    companion object {
        fun fromId(id: String?): SunnahAlarmSlot? {
            return entries.firstOrNull { it.id.equals(id, ignoreCase = true) }
        }
    }
}

/**
 * Custom user settings for Duha, Qiyam (Last Third), Witr, and Rawatib.
 * ALL reminders default to OFF (false) so no voluntary alert is enabled without explicit user choice.
 */
data class SunnahReminderSettings(
    // 1. Duha
    val duhaEnabled: Boolean = false,
    val duhaPrimaryTimeHHmm: String = "09:00",
    val duhaSecondEnabled: Boolean = false,
    val duhaSecondTimeHHmm: String = "10:30",
    val duhaSoundMode: PrayerSoundMode = PrayerSoundMode.DEFAULT_SOUND,
    val duhaVibrate: Boolean = true,

    // 2. Qiyam & Last Third of Night
    val qiyamEnabled: Boolean = false,
    val qiyamMode: QiyamReminderMode = QiyamReminderMode.AT_LAST_THIRD_START,
    val qiyamMinutesBeforeLastThird: Int = 15,
    val qiyamCustomTimeHHmm: String = "02:30",
    val qiyamSoundMode: PrayerSoundMode = PrayerSoundMode.SOFT_TONE,
    val qiyamVibrate: Boolean = true,

    // 3. Witr
    val witrEnabled: Boolean = false,
    val witrTimeHHmm: String = "22:30",
    val witrSoundMode: PrayerSoundMode = PrayerSoundMode.SOFT_TONE,
    val witrVibrate: Boolean = true,

    // 4. Rawatib (Sunnah prayers around obligatory prayers)
    val rawatibEnabled: Boolean = false,
    val rawatibFajrBefore: Boolean = true,
    val rawatibDhuhrBefore: Boolean = true,
    val rawatibDhuhrAfter: Boolean = true,
    val rawatibMaghribAfter: Boolean = true,
    val rawatibIshaAfter: Boolean = true,
    val rawatibSoundMode: PrayerSoundMode = PrayerSoundMode.SOFT_TONE,
    val rawatibVibrate: Boolean = true,

    val updatedAtEpochMs: Long = 0L
) {
    fun soundModeFor(slot: SunnahAlarmSlot): PrayerSoundMode = when (slot) {
        SunnahAlarmSlot.DUHA_PRIMARY, SunnahAlarmSlot.DUHA_SECONDARY -> duhaSoundMode
        SunnahAlarmSlot.QIYAM -> qiyamSoundMode
        SunnahAlarmSlot.WITR -> witrSoundMode
        else -> rawatibSoundMode
    }

    fun vibrateFor(slot: SunnahAlarmSlot): Boolean = when (slot) {
        SunnahAlarmSlot.DUHA_PRIMARY, SunnahAlarmSlot.DUHA_SECONDARY -> duhaVibrate
        SunnahAlarmSlot.QIYAM -> qiyamVibrate
        SunnahAlarmSlot.WITR -> witrVibrate
        else -> rawatibVibrate
    }

    companion object {
        val QIYAM_BEFORE_OPTIONS_MINUTES = listOf(10, 15, 30, 45, 60)
    }
}

data class DuhaLegalWindow(
    val start: ZonedDateTime,
    val end: ZonedDateTime,
    val recommendedMidTime: ZonedDateTime
) {
    fun contains(candidate: ZonedDateTime): Boolean {
        val inst = candidate.toInstant()
        return !inst.isBefore(start.toInstant()) && !inst.isAfter(end.toInstant())
    }
}

data class NightQiyamWindow(
    val nightStartMaghrib: ZonedDateTime,
    val nightEndFajr: ZonedDateTime,
    val totalNightDuration: Duration,
    val islamicMidnight: ZonedDateTime,
    val lastThirdStart: ZonedDateTime
) {
    fun contains(candidate: ZonedDateTime): Boolean {
        val inst = candidate.toInstant()
        return !inst.isBefore(nightStartMaghrib.toInstant()) && !inst.isAfter(nightEndFajr.toInstant())
    }
}

data class WitrLegalWindow(
    val startIsha: ZonedDateTime,
    val endFajr: ZonedDateTime
) {
    fun contains(candidate: ZonedDateTime): Boolean {
        val inst = candidate.toInstant()
        return !inst.isBefore(startIsha.toInstant()) && !inst.isAfter(endFajr.toInstant())
    }
}

data class DailySunnahWindows(
    val duhaWindow: DuhaLegalWindow,
    val nightQiyamWindow: NightQiyamWindow,
    val witrWindow: WitrLegalWindow
)

data class ScheduledSunnahAlarm(
    val slot: SunnahAlarmSlot,
    val triggerTime: ZonedDateTime,
    val dateString: String,
    val requestCode: Int,
    val dedupKey: String
)

data class SunnahTimeValidation(
    val isValid: Boolean,
    val candidateTime: ZonedDateTime?,
    val reasonAr: String? = null
)
