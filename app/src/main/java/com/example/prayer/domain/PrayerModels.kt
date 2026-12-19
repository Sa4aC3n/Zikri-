package com.example.prayer.domain

import java.time.Duration
import java.time.LocalDate
import java.time.ZonedDateTime
import java.time.chrono.HijrahChronology
import java.time.chrono.HijrahDate
import java.time.temporal.ChronoField

enum class PrayerType(
    val titleAr: String,
    val isObligatoryPrayer: Boolean,
    val subtitleAr: String
) {
    FAJR("الفجر", true, "صلاة الفجر"),
    SUNRISE("الشروق", false, "شروق الشمس • نهاية وقت الفجر"),
    DHUHR("الظهر", true, "صلاة الظهر"),
    ASR("العصر", true, "صلاة العصر"),
    MAGHRIB("المغرب", true, "صلاة المغرب"),
    ISHA("العشاء", true, "صلاة العشاء");

    companion object {
        val OBLIGATORY_PRAYERS: List<PrayerType> = listOf(FAJR, DHUHR, ASR, MAGHRIB, ISHA)
        val DISPLAY_ORDER: List<PrayerType> = listOf(FAJR, SUNRISE, DHUHR, ASR, MAGHRIB, ISHA)
    }
}

enum class CalculationMethodOption(
    val id: String,
    val titleAr: String,
    val descriptionAr: String
) {
    EGYPTIAN(
        id = "EGYPTIAN",
        titleAr = "الهيئة المصرية العامة للمساحة",
        descriptionAr = "المعتمدة رسميًا في مصر (الفجر 19.5° • العشاء 17.5°)"
    ),
    UMM_AL_QURA(
        id = "UMM_AL_QURA",
        titleAr = "تقويم أم القرى (مكة المكرمة)",
        descriptionAr = "الفجر 18.5° • العشاء 90 دقيقة بعد المغرب"
    ),
    MUSLIM_WORLD_LEAGUE(
        id = "MUSLIM_WORLD_LEAGUE",
        titleAr = "رابطة العالم الإسلامي",
        descriptionAr = "الفجر 18° • العشاء 17°"
    ),
    KARACHI(
        id = "KARACHI",
        titleAr = "جامعة العلوم الإسلامية بكراتشي",
        descriptionAr = "الفجر 18° • العشاء 18°"
    ),
    DUBAI(
        id = "DUBAI",
        titleAr = "دبي (الإمارات)",
        descriptionAr = "الفجر 18.2° • العشاء 18.2°"
    ),
    KUWAIT(
        id = "KUWAIT",
        titleAr = "الكويت",
        descriptionAr = "الفجر 18° • العشاء 17.5°"
    ),
    QATAR(
        id = "QATAR",
        titleAr = "قطر",
        descriptionAr = "الفجر 18° • العشاء 90 دقيقة بعد المغرب"
    ),
    NORTH_AMERICA(
        id = "NORTH_AMERICA",
        titleAr = "الجمعية الإسلامية لأمريكا الشمالية (ISNA)",
        descriptionAr = "الفجر 15° • العشاء 15°"
    );

    companion object {
        fun fromId(id: String?): CalculationMethodOption {
            return entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: EGYPTIAN
        }
    }
}

enum class MadhabOption(
    val id: String,
    val titleAr: String,
    val descriptionAr: String
) {
    SHAFI(
        id = "SHAFI",
        titleAr = "الجمهور (الشافعي والمالكي والحنبلي)",
        descriptionAr = "المعتمد في مصر • ظل الشيء مثله"
    ),
    HANAFI(
        id = "HANAFI",
        titleAr = "المذهب الحنفي",
        descriptionAr = "ظل الشيء مثليه"
    );

    companion object {
        fun fromId(id: String?): MadhabOption {
            return entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: SHAFI
        }
    }
}

enum class LocationSource(val id: String, val titleAr: String) {
    MANUAL("MANUAL", "اختيار يدوي"),
    GPS("GPS", "تحديد تلقائي بالموقع (GPS)");

    companion object {
        fun fromId(id: String?): LocationSource {
            return entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: MANUAL
        }
    }
}

data class PrayerAdjustments(
    val fajr: Int = 0,
    val sunrise: Int = 0,
    val dhuhr: Int = 0,
    val asr: Int = 0,
    val maghrib: Int = 0,
    val isha: Int = 0
) {
    fun forPrayer(type: PrayerType): Int = when (type) {
        PrayerType.FAJR -> fajr
        PrayerType.SUNRISE -> sunrise
        PrayerType.DHUHR -> dhuhr
        PrayerType.ASR -> asr
        PrayerType.MAGHRIB -> maghrib
        PrayerType.ISHA -> isha
    }

    fun withAdjustment(type: PrayerType, minutes: Int): PrayerAdjustments {
        val clamped = minutes.coerceIn(MIN_ADJUSTMENT_MINUTES, MAX_ADJUSTMENT_MINUTES)
        return when (type) {
            PrayerType.FAJR -> copy(fajr = clamped)
            PrayerType.SUNRISE -> copy(sunrise = clamped)
            PrayerType.DHUHR -> copy(dhuhr = clamped)
            PrayerType.ASR -> copy(asr = clamped)
            PrayerType.MAGHRIB -> copy(maghrib = clamped)
            PrayerType.ISHA -> copy(isha = clamped)
        }
    }

    fun hasAnyAdjustment(): Boolean {
        return fajr != 0 || sunrise != 0 || dhuhr != 0 || asr != 0 || maghrib != 0 || isha != 0
    }

    companion object {
        const val MIN_ADJUSTMENT_MINUTES = -30
        const val MAX_ADJUSTMENT_MINUTES = 30
    }
}

data class PrayerSettings(
    val isCitySelected: Boolean = false,
    val countryCode: String = "EG",
    val governorateId: String = "",
    val governorateNameAr: String = "",
    val cityId: String = "",
    val cityNameAr: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val timeZoneId: String = DEFAULT_EGYPT_TIMEZONE,
    val locationSource: LocationSource = LocationSource.MANUAL,
    val calculationMethod: CalculationMethodOption = CalculationMethodOption.EGYPTIAN,
    val madhab: MadhabOption = MadhabOption.SHAFI,
    val adjustments: PrayerAdjustments = PrayerAdjustments(),
    val updatedAtEpochMs: Long = 0L
) {
    val displayLocationAr: String
        get() = when {
            !isCitySelected -> "لم يتم اختيار المدينة بعد"
            governorateNameAr.isNotBlank() && governorateNameAr != cityNameAr ->
                "$cityNameAr، $governorateNameAr"
            cityNameAr.isNotBlank() -> cityNameAr
            else -> "مصر"
        }

    companion object {
        const val DEFAULT_EGYPT_TIMEZONE = "Africa/Cairo"
    }
}

data class PrayerEntry(
    val type: PrayerType,
    val time: ZonedDateTime,
    val adjustmentMinutes: Int,
    val isCurrentObligatory: Boolean,
    val isNextObligatory: Boolean
)

data class NextPrayerStatus(
    val nextPrayer: PrayerType,
    val nextPrayerTime: ZonedDateTime,
    val isTomorrow: Boolean,
    val currentObligatoryPrayer: PrayerType?,
    val lastEnteredObligatoryPrayer: PrayerType,
    val upcomingSunriseTime: ZonedDateTime? = null
) {
    init {
        require(nextPrayer.isObligatoryPrayer) {
            "Next prayer must always be one of the 5 obligatory prayers, not $nextPrayer"
        }
        require(currentObligatoryPrayer == null || currentObligatoryPrayer.isObligatoryPrayer) {
            "Current prayer cannot be a non-obligatory marker: $currentObligatoryPrayer"
        }
        require(lastEnteredObligatoryPrayer.isObligatoryPrayer) {
            "Last entered prayer must be an obligatory prayer: $lastEnteredObligatoryPrayer"
        }
    }

    fun remainingDuration(now: ZonedDateTime): Duration {
        val diff = Duration.between(now.toInstant(), nextPrayerTime.toInstant())
        return if (diff.isNegative) Duration.ZERO else diff
    }
}

data class PrayerDaySchedule(
    val date: LocalDate,
    val timeZoneId: String,
    val gregorianDateAr: String,
    val hijriDateAr: String,
    val fajr: ZonedDateTime,
    val sunrise: ZonedDateTime,
    val dhuhr: ZonedDateTime,
    val asr: ZonedDateTime,
    val maghrib: ZonedDateTime,
    val isha: ZonedDateTime,
    val entries: List<PrayerEntry>,
    val nextPrayerStatus: NextPrayerStatus
) {
    fun timeFor(type: PrayerType): ZonedDateTime = when (type) {
        PrayerType.FAJR -> fajr
        PrayerType.SUNRISE -> sunrise
        PrayerType.DHUHR -> dhuhr
        PrayerType.ASR -> asr
        PrayerType.MAGHRIB -> maghrib
        PrayerType.ISHA -> isha
    }
}

object ArabicPrayerFormatter {

    private val arabicDayNames = mapOf(
        1 to "الاثنين",
        2 to "الثلاثاء",
        3 to "الأربعاء",
        4 to "الخميس",
        5 to "الجمعة",
        6 to "السبت",
        7 to "الأحد"
    )

    private val gregorianMonthsAr = listOf(
        "يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
        "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"
    )

    private val hijriMonthsAr = listOf(
        "محرم", "صفر", "ربيع الأول", "ربيع الآخر", "جمادى الأولى", "جمادى الآخرة",
        "رجب", "شعبان", "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
    )

    fun formatGregorianDateAr(date: LocalDate): String {
        val dayName = arabicDayNames[date.dayOfWeek.value] ?: ""
        val monthName = gregorianMonthsAr[(date.monthValue - 1).coerceIn(0, 11)]
        return "$dayName، ${date.dayOfMonth} $monthName ${date.year} م"
    }

    fun formatHijriDateAr(date: LocalDate, dayOffset: Int = 0): String {
        val adjustedGregorian = date.plusDays(dayOffset.toLong())
        val hijri: HijrahDate = HijrahChronology.INSTANCE.date(adjustedGregorian)
        val day = hijri.get(ChronoField.DAY_OF_MONTH)
        val monthIdx = (hijri.get(ChronoField.MONTH_OF_YEAR) - 1).coerceIn(0, 11)
        val year = hijri.get(ChronoField.YEAR)
        return "$day ${hijriMonthsAr[monthIdx]} $year هـ"
    }

    fun formatTime12HourAr(time: ZonedDateTime): String {
        val hour24 = time.hour
        val minute = time.minute
        val period = if (hour24 < 12) "ص" else "م"
        val hour12 = when {
            hour24 == 0 -> 12
            hour24 > 12 -> hour24 - 12
            else -> hour24
        }
        return "%02d:%02d %s".format(java.util.Locale.US, hour12, minute, period)
    }

    fun formatCountdown(duration: Duration): String {
        val totalSeconds = duration.seconds.coerceAtLeast(0L)
        val hours = totalSeconds / 3600
        val minutes = (totalSeconds % 3600) / 60
        val seconds = totalSeconds % 60
        return "%02d:%02d:%02d".format(java.util.Locale.US, hours, minutes, seconds)
    }

    fun formatRemainingReadableAr(duration: Duration): String {
        val totalMinutes = (duration.seconds.coerceAtLeast(0L) + 59) / 60
        val hours = totalMinutes / 60
        val minutes = totalMinutes % 60
        return when {
            hours > 0 && minutes > 0 -> "بعد $hours س و$minutes د"
            hours > 0 -> "بعد $hours ساعة"
            minutes > 0 -> "بعد $minutes دقيقة"
            else -> "الآن"
        }
    }
}
