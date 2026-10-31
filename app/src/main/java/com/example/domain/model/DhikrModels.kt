package com.example.domain.model

enum class SourceType(val titleAr: String) {
    QURAN("قرآن كريم"),
    HADITH("حديث نبوي"),
    ATHAR("أثر مأثور"),
    GENERAL_DUA("دعاء عام مباح")
}

enum class Authenticity(val titleAr: String, val descriptionAr: String) {
    SAHIH("صحيح", "حديث ثابت وصحيح الإسناد"),
    HASAN("حسن", "حديث حسن مقبول للعمل به"),
    DAIF("ضعيف", "يحتاج إلى بيان ولا يثبت عن النبي ﷺ"),
    QURANIC("قرآن كريم", "آية من كتاب الله العزيز"),
    MUTHAR("مأثور عن السلف", "وارد عن الصحابة أو التابعين رضوان الله عليهم"),
    GENERAL("دعاء عام", "دعاء صالح المعنى ليس بحديث ولا آية")
}

enum class HadithCollection(val displayNameAr: String) {
    BUKHARI("صحيح البخاري"),
    MUSLIM("صحيح مسلم"),
    ABU_DAWOOD("سنن أبي داود"),
    TIRMIDHI("جامع الترمذي"),
    NASAI("سنن النسائي"),
    IBN_MAJA("سنن ابن ماجه"),
    AHMAD("مسند الإمام أحمد"),
    OTHER("مصادر أخرى معتبرة"),
    NONE("لا ينطبق")
}

data class DhikrCategory(
    val id: String,
    val title: String,
    val subtitle: String,
    val iconName: String,
    val isPrimaryWird: Boolean = false,
    val count: Int = 0
)

data class DhikrItem(
    val id: Long,
    val categoryId: String,
    val title: String,
    val arabicText: String,
    val transliteration: String? = null,
    val meaning: String? = null,
    val repeatCount: Int = 1,
    val sourceType: SourceType = SourceType.HADITH,
    val sourceName: String,
    val bookName: String? = null,
    val chapterName: String? = null,
    val hadithNumber: String? = null,
    val narrator: String? = null,
    val authenticity: Authenticity = Authenticity.SAHIH,
    val quranSurah: String? = null,
    val quranVerse: String? = null,
    val explanation: String? = null,
    val benefit: String? = null,
    val tags: List<String> = emptyList(),
    val isVerified: Boolean = true,
    val verificationNotes: String? = null,
    val isFavorite: Boolean = false,
    val completedTodayCount: Int = 0
)

data class DailyWirdGoal(
    val morningCompleted: Boolean = false,
    val eveningCompleted: Boolean = false,
    val sleepCompleted: Boolean = false,
    val istighfarCount: Int = 0,
    val istighfarTarget: Int = 100,
    val salawatCount: Int = 0,
    val salawatTarget: Int = 100,
    val totalDhikrToday: Int = 0,
    val streakDays: Int = 1
)

data class UserStats(
    val totalRecitations: Int = 0,
    val morningSessionsCount: Int = 0,
    val eveningSessionsCount: Int = 0,
    val streakDays: Int = 1,
    val favoritesCount: Int = 0,
    val activeDaysCount: Int = 1
)
