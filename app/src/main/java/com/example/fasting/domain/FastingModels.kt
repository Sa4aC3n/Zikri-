package com.example.fasting.domain

import com.example.prayer.domain.PrayerSoundMode
import java.time.LocalDate
import java.time.ZonedDateTime

enum class FastingOccasion(val id: String, val titleAr: String, val isVoluntaryRecommended: Boolean) {
    MONDAY("MONDAY", "صيام الاثنين", true),
    THURSDAY("THURSDAY", "صيام الخميس", true),
    WHITE_DAY("WHITE_DAY", "الأيام البيض", true),
    RAMADAN("RAMADAN", "شهر رمضان المبارك", false),
    EID_OR_TASHRIQ("EID_OR_TASHRIQ", "يوم عيد أو تشريق (لا يُصام تطوعًا)", false);
}

data class HijriMonthYear(
    val hijriYear: Int,
    val hijriMonth: Int,
    val monthNameAr: String
)

data class FastingCalendarDay(
    val gregorianDate: LocalDate,
    val hijriYear: Int,
    val hijriMonth: Int,
    val hijriDay: Int,
    val hijriMonthNameAr: String,
    val dayOfWeekAr: String,
    val isToday: Boolean,
    val isMonday: Boolean,
    val isThursday: Boolean,
    val isWhiteDay: Boolean,
    val isRamadan: Boolean,
    val isForbiddenFastingDay: Boolean,
    val occasions: Set<FastingOccasion>
) {
    val hasOverlapMondayOrThursdayWithWhiteDay: Boolean
        get() = (FastingOccasion.MONDAY in occasions || FastingOccasion.THURSDAY in occasions) &&
            FastingOccasion.WHITE_DAY in occasions

    val isRecommendedVoluntaryFastingDay: Boolean
        get() = !isRamadan && !isForbiddenFastingDay &&
            (FastingOccasion.MONDAY in occasions ||
                FastingOccasion.THURSDAY in occasions ||
                FastingOccasion.WHITE_DAY in occasions)

    val occasionSummaryAr: String
        get() = when {
            isForbiddenFastingDay -> "عيد / تشريق"
            isRamadan -> "رمضان"
            hasOverlapMondayOrThursdayWithWhiteDay -> {
                val weekday = if (isMonday) "الاثنين" else "الخميس"
                "$weekday + أبيض ($hijriDay)"
            }
            FastingOccasion.WHITE_DAY in occasions -> "الأيام البيض ($hijriDay)"
            FastingOccasion.MONDAY in occasions -> "الاثنين"
            FastingOccasion.THURSDAY in occasions -> "الخميس"
            else -> ""
        }
}

/**
 * Local settings for Fasting Calendar & Voluntary Fasting Reminders.
 * All reminder toggles default to OFF until enabled by the user.
 */
data class FastingSettings(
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
    val soundMode: PrayerSoundMode = PrayerSoundMode.SOFT_TONE,
    val vibrate: Boolean = true,
    val updatedAtEpochMs: Long = 0L
)

enum class FastingReminderTiming(val id: String, val requestCode: Int) {
    EVE_BEFORE("FASTING_EVE", 6501),
    FAJR_OF_DAY("FASTING_FAJR", 6502);

    companion object {
        fun fromId(id: String?): FastingReminderTiming {
            return entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: EVE_BEFORE
        }
    }
}

data class ScheduledFastingReminder(
    val timing: FastingReminderTiming,
    val targetFastingDate: LocalDate,
    val triggerTime: ZonedDateTime,
    val occasions: Set<FastingOccasion>,
    val hijriDay: Int,
    val hijriMonthNameAr: String,
    val titleAr: String,
    val bodyAr: String,
    val dedupKey: String,
    val requestCode: Int
) {
    val isMergedOverlap: Boolean
        get() = (FastingOccasion.MONDAY in occasions || FastingOccasion.THURSDAY in occasions) &&
            FastingOccasion.WHITE_DAY in occasions
}
