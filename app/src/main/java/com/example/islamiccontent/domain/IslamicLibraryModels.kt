package com.example.islamiccontent.domain

import com.example.prayer.domain.ContentReviewStatus

/**
 * Strictly separates Quranic verses, Prophetic Hadiths, Sahaba Athar, Tabi'in Athar,
 * and Scholars' quotes so NO Athar or scholarly saying is ever misattributed to the Prophet ﷺ.
 */
enum class LibraryContentType(val id: String, val titleAr: String, val badgeAr: String) {
    QURAN_VERSE("QURAN_VERSE", "آيات القرآن الكريم", "آية قرآنية"),
    PROPHETIC_HADITH("PROPHETIC_HADITH", "الأحاديث النبوية", "حديث نبوي"),
    SAHABA_ATHAR("SAHABA_ATHAR", "آثار الصحابة", "أثر صحابي"),
    TABIIN_ATHAR("TABIIN_ATHAR", "آثار التابعين", "أثر تابعي"),
    SCHOLAR_QUOTE("SCHOLAR_QUOTE", "أقوال العلماء", "قول عالم");

    companion object {
        fun fromId(id: String?): LibraryContentType {
            return entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: PROPHETIC_HADITH
        }
    }
}

/**
 * All 17 thematic categories specified in Section 8.
 */
enum class LibraryCategory(val id: String, val titleAr: String) {
    VIRTUE_OF_PRAYER("virtue_of_prayer", "فضل الصلاة"),
    VIRTUE_OF_FAJR("virtue_of_fajr", "فضل صلاة الفجر"),
    VIRTUE_OF_ASR("virtue_of_asr", "فضل صلاة العصر"),
    GUARDING_PRAYERS("guarding_prayers", "فضل المحافظة على الصلاة"),
    VIRTUE_OF_DUHA("virtue_of_duha", "فضل صلاة الضحى"),
    VIRTUE_OF_QIYAM("virtue_of_qiyam", "فضل قيام الليل"),
    VIRTUE_OF_RAWATIB("virtue_of_rawatib", "فضل السنن الرواتب"),
    VIRTUE_OF_KHUSHU("virtue_of_khushu", "فضل الخشوع"),
    WARNING_NEGLECTING_PRAYER("warning_neglecting_prayer", "التحذير من تضييع الصلاة"),
    VIRTUE_OF_FASTING("virtue_of_fasting", "فضل الصيام"),
    FASTING_MONDAY_THURSDAY("fasting_monday_thursday", "صيام الاثنين والخميس"),
    WHITE_DAYS("white_days", "الأيام البيض"),
    VIRTUE_OF_DHIKR("virtue_of_dhikr", "فضل الذكر"),
    VIRTUE_OF_ISTIGHFAR("virtue_of_istighfar", "فضل الاستغفار"),
    SAHABA_ATHAR("sahaba_athar", "آثار الصحابة"),
    TABIIN_ATHAR("tabiin_athar", "آثار التابعين"),
    SCHOLAR_QUOTES("scholar_quotes", "أقوال العلماء");

    companion object {
        fun fromId(id: String?): LibraryCategory {
            return entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: VIRTUE_OF_PRAYER
        }
    }
}

/**
 * Verified Islamic Library entry with strict provenance & explicit review lifecycle.
 * Default reviewStatus is strictly PENDING_REVIEW — new content is NEVER auto-approved!
 */
data class IslamicLibraryItem(
    val id: String,
    val contentType: LibraryContentType,
    val category: LibraryCategory,
    val titleAr: String,
    val fullTextAr: String,
    val notificationPreviewAr: String,
    val narratorAr: String? = null,
    val muhaddithAr: String? = null,
    val speakerNameAr: String? = null,
    val sourceBookAr: String,
    val volumeOrNumberAr: String,
    val rulingAr: String,
    val takhrijAr: String,
    val referenceUrl: String,
    val reviewStatus: ContentReviewStatus = ContentReviewStatus.PENDING_REVIEW,
    val reviewedDateIso: String = "",
    val reviewerId: String = "",
    val prayerTags: Set<String> = emptySet(),
    val isBookmarked: Boolean = false
) {
    val isApprovedForDisplay: Boolean
        get() = reviewStatus == ContentReviewStatus.VERIFIED_APPROVED
}
