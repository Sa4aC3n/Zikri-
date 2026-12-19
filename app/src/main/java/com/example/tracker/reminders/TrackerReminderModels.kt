package com.example.tracker.reminders

import com.example.tracker.domain.TrackerSettings

/**
 * Independent optional gentle reminders for "محاسبتي اليومية".
 * Completely separate from Prayer Times notifications (own channel, own request codes, own receiver).
 * All 5 reminders are OFF by default and use calm, non-judgmental Arabic phrasing.
 */
enum class TrackerReminderType(
    val requestCode: Int,
    val notificationId: Int,
    val titleAr: String,
    val subtitleAr: String,
    val notificationTitleAr: String,
    val notificationBodyAr: String,
    val defaultTimeHHmm: String
) {
    DAILY_REVIEW(
        requestCode = 5101,
        notificationId = 5101,
        titleAr = "مراجعة محاسبة اليوم",
        subtitleAr = "تذكير هادئ في ختام اليوم لمراجعة ما دوّنته",
        notificationTitleAr = "محاسبتي اليومية",
        notificationBodyAr = "حان وقت مراجعة إنجازاتك اليومية في محاسبتي.",
        defaultTimeHHmm = "21:30"
    ),
    MORNING_ADHKAR(
        requestCode = 5102,
        notificationId = 5102,
        titleAr = "تسجيل أذكار الصباح",
        subtitleAr = "تذكير اختياري لتسجيل ورد أذكار الصباح في جدولك",
        notificationTitleAr = "أذكار الصباح — محاسبتي",
        notificationBodyAr = "يمكنك تسجيل أذكار الصباح ومتابعة يومك في محاسبتي متى شئت.",
        defaultTimeHHmm = "06:30"
    ),
    EVENING_ADHKAR(
        requestCode = 5103,
        notificationId = 5103,
        titleAr = "تسجيل أذكار المساء",
        subtitleAr = "تذكير اختياري لتسجيل ورد أذكار المساء في جدولك",
        notificationTitleAr = "أذكار المساء — محاسبتي",
        notificationBodyAr = "يمكنك تسجيل أذكار المساء في جدول محاسبتي متى كان وقتك مناسبًا.",
        defaultTimeHHmm = "17:30"
    ),
    QURAN_WIRD(
        requestCode = 5104,
        notificationId = 5104,
        titleAr = "تذكير ورد القرآن الكريم",
        subtitleAr = "تذكير لطيف لمتابعة وتدوين ورد التلاوة أو التدبر أو الحفظ",
        notificationTitleAr = "ورد القرآن — محاسبتي",
        notificationBodyAr = "وقت هادئ لمتابعة وردك القرآني وتسجيل ما تيسر لك اليوم.",
        defaultTimeHHmm = "20:00"
    ),
    DAILY_DEEDS(
        requestCode = 5105,
        notificationId = 5105,
        titleAr = "تسجيل الأعمال اليومية",
        subtitleAr = "تذكير مسائي لتدوين الأعمال الصالحة اليومية",
        notificationTitleAr = "الأعمال الصالحة — محاسبتي",
        notificationBodyAr = "فرصة لطيفة لتدوين ما يسّره الله لك من الأعمال الصالحة اليوم.",
        defaultTimeHHmm = "19:00"
    );

    fun isEnabledIn(settings: TrackerSettings): Boolean = when (this) {
        DAILY_REVIEW -> settings.dailyReviewReminderEnabled
        MORNING_ADHKAR -> settings.morningAdhkarReminderEnabled
        EVENING_ADHKAR -> settings.eveningAdhkarReminderEnabled
        QURAN_WIRD -> settings.quranWirdReminderEnabled
        DAILY_DEEDS -> settings.dailyDeedsReminderEnabled
    }

    fun timeIn(settings: TrackerSettings): String = when (this) {
        DAILY_REVIEW -> settings.dailyReviewReminderTime
        MORNING_ADHKAR -> settings.morningAdhkarReminderTime
        EVENING_ADHKAR -> settings.eveningAdhkarReminderTime
        QURAN_WIRD -> settings.quranWirdReminderTime
        DAILY_DEEDS -> settings.dailyDeedsReminderTime
    }

    fun updateEnabledIn(settings: TrackerSettings, enabled: Boolean): TrackerSettings = when (this) {
        DAILY_REVIEW -> settings.copy(dailyReviewReminderEnabled = enabled)
        MORNING_ADHKAR -> settings.copy(morningAdhkarReminderEnabled = enabled)
        EVENING_ADHKAR -> settings.copy(eveningAdhkarReminderEnabled = enabled)
        QURAN_WIRD -> settings.copy(quranWirdReminderEnabled = enabled)
        DAILY_DEEDS -> settings.copy(dailyDeedsReminderEnabled = enabled)
    }

    fun updateTimeIn(settings: TrackerSettings, timeHHmm: String): TrackerSettings = when (this) {
        DAILY_REVIEW -> settings.copy(dailyReviewReminderTime = timeHHmm)
        MORNING_ADHKAR -> settings.copy(morningAdhkarReminderTime = timeHHmm)
        EVENING_ADHKAR -> settings.copy(eveningAdhkarReminderTime = timeHHmm)
        QURAN_WIRD -> settings.copy(quranWirdReminderTime = timeHHmm)
        DAILY_DEEDS -> settings.copy(dailyDeedsReminderTime = timeHHmm)
    }

    companion object {
        fun fromName(name: String?): TrackerReminderType? {
            return entries.firstOrNull { it.name.equals(name, ignoreCase = true) }
        }
    }
}

data class ReminderSyncResult(
    val scheduledCount: Int,
    val cancelledCount: Int,
    val usedExactAlarms: Boolean,
    val hasNotificationPermission: Boolean
)
