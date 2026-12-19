package com.example.prayer.domain

enum class IslamicContentType(val id: String, val titleAr: String) {
    QURAN_VERSE("QURAN_VERSE", "آية قرآنية"),
    HADITH("HADITH", "حديث نبوي شريف");

    companion object {
        fun fromId(id: String?): IslamicContentType {
            return entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: HADITH
        }
    }
}

/**
 * Explicit content verification lifecycle (aligned with Section 8 policy).
 * Only VERIFIED_APPROVED items are eligible for display in notifications.
 */
enum class ContentReviewStatus(val id: String, val titleAr: String) {
    PENDING_REVIEW("PENDING_REVIEW", "قيد المراجعة"),
    VERIFIED_APPROVED("VERIFIED_APPROVED", "موثق ومعتمد"),
    REJECTED("REJECTED", "مرفوض"),
    DISPUTED("DISPUTED", "مختلف في تصحيحه");

    companion object {
        fun fromId(id: String?): ContentReviewStatus {
            return entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: PENDING_REVIEW
        }
    }
}

data class VerifiedPrayerContent(
    val id: String,
    val contentType: IslamicContentType,
    val prayerTypes: Set<PrayerType> = emptySet(),
    val sunnahSlots: Set<SunnahAlarmSlot> = emptySet(),
    val titleAr: String,
    val fullTextAr: String,
    val notificationPreviewAr: String,
    val narratorAr: String? = null,
    val muhaddithAr: String? = null,
    val sourceBookAr: String,
    val referenceNumberAr: String,
    val rulingAr: String,
    val takhrijAr: String,
    val referenceUrl: String,
    val categoryAr: String,
    val reviewStatus: ContentReviewStatus = ContentReviewStatus.PENDING_REVIEW,
    val reviewedDateIso: String = "2025-05-01"
)

/**
 * Curated offline verified Islamic content specifically for the 5 obligatory prayer notifications.
 * Every Quranic verse preserves the verbatim text with Surah & Ayah reference (quran.ksu.edu.sa).
 * Every Hadith is strictly Sahih from Sahih al-Bukhari and/or Sahih Muslim with narrator, number,
 * exact scholarly ruling, and reference to dorar.net.
 */
object VerifiedPrayerContentCatalog {

    private const val QURAN_REF_URL = "https://quran.ksu.edu.sa/"
    private const val DORAR_REF_URL = "https://dorar.net/hadith"

    val items: List<VerifiedPrayerContent> = listOf(
        // ===== FAJR =====
        VerifiedPrayerContent(
            id = "prayer_fajr_quran_isra_78",
            contentType = IslamicContentType.QURAN_VERSE,
            prayerTypes = setOf(PrayerType.FAJR),
            titleAr = "قرآن الفجر مشهود",
            fullTextAr = "﴿أَقِمِ الصَّلَاةَ لِدُلُوكِ الشَّمْسِ إِلَىٰ غَسَقِ اللَّيْلِ وَقُرْآنَ الْفَجْرِ ۖ إِنَّ قُرْآنَ الْفَجْرِ كَانَ مَشْهُودًا﴾",
            notificationPreviewAr = "﴿وَقُرْآنَ الْفَجْرِ ۖ إِنَّ قُرْآنَ الْفَجْرِ كَانَ مَشْهُودًا﴾ — سورة الإسراء: 78",
            sourceBookAr = "القرآن الكريم — سورة الإسراء",
            referenceNumberAr = "الآية 78",
            rulingAr = "قرآن كريم",
            takhrijAr = "سورة الإسراء، الآية 78 — مراجع على مصحف جامعة الملك سعود",
            referenceUrl = QURAN_REF_URL,
            categoryAr = "فضل صلاة الفجر",
            reviewStatus = ContentReviewStatus.VERIFIED_APPROVED
        ),
        VerifiedPrayerContent(
            id = "prayer_fajr_hadith_muslim_657",
            contentType = IslamicContentType.HADITH,
            prayerTypes = setOf(PrayerType.FAJR),
            titleAr = "من صلى الصبح فهو في ذمة الله",
            fullTextAr = "عن جُندُبِ بنِ عبدِ اللهِ رضيَ اللهُ عنهُ قال: قالَ رسولُ اللهِ ﷺ: «مَن صلَّى الصُّبحَ فهو في ذِمَّةِ اللهِ».",
            notificationPreviewAr = "«مَن صلَّى الصُّبحَ فهو في ذِمَّةِ اللهِ» — صحيح مسلم",
            narratorAr = "جندب بن عبد الله رضي الله عنه",
            muhaddithAr = "الإمام مسلم",
            sourceBookAr = "صحيح مسلم",
            referenceNumberAr = "رقم 657",
            rulingAr = "صحيح",
            takhrijAr = "أخرجه مسلم في صحيحه، كتاب المساجد ومواضع الصلاة، حديث رقم 657",
            referenceUrl = DORAR_REF_URL,
            categoryAr = "فضل صلاة الفجر",
            reviewStatus = ContentReviewStatus.VERIFIED_APPROVED
        ),
        VerifiedPrayerContent(
            id = "prayer_fajr_asr_hadith_bardayn",
            contentType = IslamicContentType.HADITH,
            prayerTypes = setOf(PrayerType.FAJR, PrayerType.ASR),
            titleAr = "من صلى البردين دخل الجنة",
            fullTextAr = "عن أبي موسى الأشعريِّ رضيَ اللهُ عنهُ أنَّ رسولَ اللهِ ﷺ قال: «مَن صلَّى البَرْدَيْنِ دخَل الجنَّةَ».",
            notificationPreviewAr = "«مَن صلَّى البَرْدَيْنِ دخَل الجنَّةَ» (الفجر والعصر) — متفق عليه",
            narratorAr = "أبو موسى الأشعري رضي الله عنه",
            muhaddithAr = "البخاري ومسلم",
            sourceBookAr = "صحيح البخاري وصحيح مسلم",
            referenceNumberAr = "البخاري (574) • مسلم (635)",
            rulingAr = "صحيح (متفق عليه)",
            takhrijAr = "أخرجه البخاري (574) ومسلم (635) في باب فضل صلاتي الصبح والعصر، والبردان هما الفجر والعصر",
            referenceUrl = DORAR_REF_URL,
            categoryAr = "فضل صلاة الفجر والعصر",
            reviewStatus = ContentReviewStatus.VERIFIED_APPROVED
        ),

        // ===== DHUHR =====
        VerifiedPrayerContent(
            id = "prayer_dhuhr_asr_quran_baqarah_238",
            contentType = IslamicContentType.QURAN_VERSE,
            prayerTypes = setOf(PrayerType.DHUHR, PrayerType.ASR),
            titleAr = "المحافظة على الصلوات",
            fullTextAr = "﴿حَافِظُوا عَلَى الصَّلَوَاتِ وَالصَّلَاةِ الْوُسْطَىٰ وَقُومُوا لِلَّهِ قَانِتِينَ﴾",
            notificationPreviewAr = "﴿حَافِظُوا عَلَى الصَّلَوَاتِ وَالصَّلَاةِ الْوُسْطَىٰ وَقُومُوا لِلَّهِ قَانِتِينَ﴾ — البقرة: 238",
            sourceBookAr = "القرآن الكريم — سورة البقرة",
            referenceNumberAr = "الآية 238",
            rulingAr = "قرآن كريم",
            takhrijAr = "سورة البقرة، الآية 238 — مراجع على مصحف جامعة الملك سعود",
            referenceUrl = QURAN_REF_URL,
            categoryAr = "فضل المحافظة على الصلاة",
            reviewStatus = ContentReviewStatus.VERIFIED_APPROVED
        ),
        VerifiedPrayerContent(
            id = "prayer_dhuhr_hadith_on_time",
            contentType = IslamicContentType.HADITH,
            prayerTypes = setOf(PrayerType.DHUHR, PrayerType.MAGHRIB),
            titleAr = "أحب الأعمال إلى الله الصلاة على وقتها",
            fullTextAr = "عن عبدِ اللهِ بنِ مسعودٍ رضيَ اللهُ عنهُ قال: سألتُ النبيَّ ﷺ: أيُّ العملِ أحبُّ إلى اللهِ؟ قال: «الصَّلاةُ على وقتِها».",
            notificationPreviewAr = "أحبُّ العملِ إلى اللهِ: «الصَّلاةُ على وقتِها» — متفق عليه",
            narratorAr = "عبد الله بن مسعود رضي الله عنه",
            muhaddithAr = "البخاري ومسلم",
            sourceBookAr = "صحيح البخاري وصحيح مسلم",
            referenceNumberAr = "البخاري (527) • مسلم (85)",
            rulingAr = "صحيح (متفق عليه)",
            takhrijAr = "أخرجه البخاري في مواقيت الصلاة (527) ومسلم في الإيمان (85)",
            referenceUrl = DORAR_REF_URL,
            categoryAr = "فضل المحافظة على الصلاة",
            reviewStatus = ContentReviewStatus.VERIFIED_APPROVED
        ),
        VerifiedPrayerContent(
            id = "prayer_dhuhr_hadith_five_prayers_river",
            contentType = IslamicContentType.HADITH,
            prayerTypes = setOf(PrayerType.DHUHR),
            titleAr = "الصلوات الخمس يمحو الله بهن الخطايا",
            fullTextAr = "عن أبي هريرةَ رضيَ اللهُ عنهُ أنَّهُ سمِع رسولَ اللهِ ﷺ يقولُ: «أرأيتم لو أنَّ نهرًا ببابِ أحدِكم يغتسلُ منه كلَّ يومٍ خمسَ مرَّاتٍ، هل يبقى من درَنِه شيءٌ؟» قالوا: لا يبقى من درَنِه شيءٌ، قال: «فذلك مثلُ الصَّلواتِ الخمسِ، يمحو اللهُ بهنَّ الخطايا».",
            notificationPreviewAr = "«فذلك مثلُ الصَّلواتِ الخمسِ، يمحو اللهُ بهنَّ الخطايا» — متفق عليه",
            narratorAr = "أبو هريرة رضي الله عنه",
            muhaddithAr = "البخاري ومسلم",
            sourceBookAr = "صحيح البخاري وصحيح مسلم",
            referenceNumberAr = "البخاري (528) • مسلم (667)",
            rulingAr = "صحيح (متفق عليه)",
            takhrijAr = "أخرجه البخاري (528) ومسلم (667) في باب الصلوات الخمس كفارة",
            referenceUrl = DORAR_REF_URL,
            categoryAr = "فضل الصلاة",
            reviewStatus = ContentReviewStatus.VERIFIED_APPROVED
        ),

        // ===== ASR =====
        VerifiedPrayerContent(
            id = "prayer_asr_hadith_angels_shift",
            contentType = IslamicContentType.HADITH,
            prayerTypes = setOf(PrayerType.ASR, PrayerType.FAJR),
            titleAr = "اجتماع الملائكة في صلاة الفجر والعصر",
            fullTextAr = "عن أبي هريرةَ رضيَ اللهُ عنهُ أنَّ رسولَ اللهِ ﷺ قال: «يتعاقَبون فيكم ملائكةٌ باللَّيلِ وملائكةٌ بالنَّهارِ، ويجتمعون في صلاةِ الفجرِ وصلاةِ العصرِ».",
            notificationPreviewAr = "«ويجتمعون في صلاةِ الفجرِ وصلاةِ العصرِ» — متفق عليه",
            narratorAr = "أبو هريرة رضي الله عنه",
            muhaddithAr = "البخاري ومسلم",
            sourceBookAr = "صحيح البخاري وصحيح مسلم",
            referenceNumberAr = "البخاري (555) • مسلم (632)",
            rulingAr = "صحيح (متفق عليه)",
            takhrijAr = "أخرجه البخاري في مواقيت الصلاة (555) ومسلم في المساجد ومواضع الصلاة (632)",
            referenceUrl = DORAR_REF_URL,
            categoryAr = "فضل صلاة العصر",
            reviewStatus = ContentReviewStatus.VERIFIED_APPROVED
        ),

        // ===== MAGHRIB =====
        VerifiedPrayerContent(
            id = "prayer_maghrib_quran_taha_130",
            contentType = IslamicContentType.QURAN_VERSE,
            prayerTypes = setOf(PrayerType.MAGHRIB),
            titleAr = "التسبيح قبل غروب الشمس وآناء الليل",
            fullTextAr = "﴿فَاصْبِرْ عَلَىٰ مَا يَقُولُونَ وَسَبِّحْ بِحَمْدِ رَبِّكَ قَبْلَ طُلُوعِ الشَّمْسِ وَقَبْلَ غُرُوبِهَا ۖ وَمِنْ آنَاءِ اللَّيْلِ فَسَبِّحْ وَأَطْرَافَ النَّهَارِ لَعَلَّكَ تَرْضَىٰ﴾",
            notificationPreviewAr = "﴿وَسَبِّحْ بِحَمْدِ رَبِّكَ قَبْلَ طُلُوعِ الشَّمْسِ وَقَبْلَ غُرُوبِهَا﴾ — سورة طه: 130",
            sourceBookAr = "القرآن الكريم — سورة طه",
            referenceNumberAr = "الآية 130",
            rulingAr = "قرآن كريم",
            takhrijAr = "سورة طه، الآية 130 — مراجع على مصحف جامعة الملك سعود",
            referenceUrl = QURAN_REF_URL,
            categoryAr = "فضل الصلاة والذكر",
            reviewStatus = ContentReviewStatus.VERIFIED_APPROVED
        ),
        VerifiedPrayerContent(
            id = "prayer_maghrib_quran_rum_17_18",
            contentType = IslamicContentType.QURAN_VERSE,
            prayerTypes = setOf(PrayerType.MAGHRIB),
            titleAr = "فسبحان الله حين تمسون وحين تصبحون",
            fullTextAr = "﴿فَسُبْحَانَ اللَّهِ حِينَ تُمْسُونَ وَحِينَ تُصْبِحُونَ ۝ وَلَهُ الْحَمْدُ فِي السَّمَاوَاتِ وَالْأَرْضِ وَعَشِيًّا وَحِينَ تُظْهِرُونَ﴾",
            notificationPreviewAr = "﴿فَسُبْحَانَ اللَّهِ حِينَ تُمْسُونَ وَحِينَ تُصْبِحُونَ﴾ — سورة الروم: 17–18",
            sourceBookAr = "القرآن الكريم — سورة الروم",
            referenceNumberAr = "الآيتان 17–18",
            rulingAr = "قرآن كريم",
            takhrijAr = "سورة الروم، الآيتان 17–18 — مراجع على مصحف جامعة الملك سعود",
            referenceUrl = QURAN_REF_URL,
            categoryAr = "فضل الصلاة",
            reviewStatus = ContentReviewStatus.VERIFIED_APPROVED
        ),
        VerifiedPrayerContent(
            id = "prayer_maghrib_hadith_muslim_233",
            contentType = IslamicContentType.HADITH,
            prayerTypes = setOf(PrayerType.MAGHRIB),
            titleAr = "الصلوات الخمس كفارات لما بينهن",
            fullTextAr = "عن أبي هريرةَ رضيَ اللهُ عنهُ أنَّ رسولَ اللهِ ﷺ قال: «الصَّلواتُ الخمسُ، والجمعةُ إلى الجمعةِ، كفَّاراتٌ لما بينَهنَّ ما لم تُغشَ الكبائرُ».",
            notificationPreviewAr = "«الصَّلواتُ الخمسُ... كفَّاراتٌ لما بينَهنَّ ما لم تُغشَ الكبائرُ» — صحيح مسلم",
            narratorAr = "أبو هريرة رضي الله عنه",
            muhaddithAr = "الإمام مسلم",
            sourceBookAr = "صحيح مسلم",
            referenceNumberAr = "رقم 233",
            rulingAr = "صحيح",
            takhrijAr = "أخرجه مسلم في صحيحه، كتاب الطهارة، حديث رقم 233",
            referenceUrl = DORAR_REF_URL,
            categoryAr = "فضل المحافظة على الصلاة",
            reviewStatus = ContentReviewStatus.VERIFIED_APPROVED
        ),

        // ===== ISHA =====
        VerifiedPrayerContent(
            id = "prayer_isha_quran_muminun_1_2",
            contentType = IslamicContentType.QURAN_VERSE,
            prayerTypes = setOf(PrayerType.ISHA),
            titleAr = "الخشوع في الصلاة فلاح للمؤمنين",
            fullTextAr = "﴿قَدْ أَفْلَحَ الْمُؤْمِنُونَ ۝ الَّذِينَ هُمْ فِي صَلَاتِهِمْ خَاشِعُونَ﴾",
            notificationPreviewAr = "﴿قَدْ أَفْلَحَ الْمُؤْمِنُونَ ۝ الَّذِينَ هُمْ فِي صَلَاتِهِمْ خَاشِعُونَ﴾ — المؤمنون: 1–2",
            sourceBookAr = "القرآن الكريم — سورة المؤمنون",
            referenceNumberAr = "الآيتان 1–2",
            rulingAr = "قرآن كريم",
            takhrijAr = "سورة المؤمنون، الآيتان 1–2 — مراجع على مصحف جامعة الملك سعود",
            referenceUrl = QURAN_REF_URL,
            categoryAr = "فضل الخشوع",
            reviewStatus = ContentReviewStatus.VERIFIED_APPROVED
        ),
        VerifiedPrayerContent(
            id = "prayer_isha_hadith_muslim_656",
            contentType = IslamicContentType.HADITH,
            prayerTypes = setOf(PrayerType.ISHA),
            titleAr = "فضل صلاة العشاء والفجر في جماعة",
            fullTextAr = "عن عثمانَ بنِ عفَّانَ رضيَ اللهُ عنهُ قال: سمِعتُ رسولَ اللهِ ﷺ يقولُ: «مَن صلَّى العِشاءَ في جماعةٍ فكأنَّما قام نِصفَ اللَّيلِ، ومَن صلَّى الصُّبحَ في جماعةٍ فكأنَّما صلَّى اللَّيلَ كلَّهُ».",
            notificationPreviewAr = "«مَن صلَّى العِشاءَ في جماعةٍ فكأنَّما قام نِصفَ اللَّيلِ» — صحيح مسلم",
            narratorAr = "عثمان بن عفان رضي الله عنه",
            muhaddithAr = "الإمام مسلم",
            sourceBookAr = "صحيح مسلم",
            referenceNumberAr = "رقم 656",
            rulingAr = "صحيح",
            takhrijAr = "أخرجه مسلم في صحيحه، كتاب المساجد ومواضع الصلاة، حديث رقم 656",
            referenceUrl = DORAR_REF_URL,
            categoryAr = "فضل صلاة العشاء والقيام",
            reviewStatus = ContentReviewStatus.VERIFIED_APPROVED
        ),
        VerifiedPrayerContent(
            id = "prayer_isha_hadith_atamah_subh",
            contentType = IslamicContentType.HADITH,
            prayerTypes = setOf(PrayerType.ISHA, PrayerType.FAJR),
            titleAr = "فضل العشاء والصبح",
            fullTextAr = "عن أبي هريرةَ رضيَ اللهُ عنهُ أنَّ رسولَ اللهِ ﷺ قال: «ولو يعلمونَ ما في العَتَمَةِ والصُّبحِ لأَتَوهُما ولو حَبوًا».",
            notificationPreviewAr = "«ولو يعلمونَ ما في العَتَمَةِ والصُّبحِ لأَتَوهُما ولو حَبوًا» — متفق عليه",
            narratorAr = "أبو هريرة رضي الله عنه",
            muhaddithAr = "البخاري ومسلم",
            sourceBookAr = "صحيح البخاري وصحيح مسلم",
            referenceNumberAr = "البخاري (615) • مسلم (437)",
            rulingAr = "صحيح (متفق عليه)",
            takhrijAr = "أخرجه البخاري في كتاب الأذان (615) ومسلم في كتاب الصلاة (437)",
            referenceUrl = DORAR_REF_URL,
            categoryAr = "فضل صلاة العشاء والفجر",
            reviewStatus = ContentReviewStatus.VERIFIED_APPROVED
        ),

        // ===== DUHA (صلاة الضحى) =====
        VerifiedPrayerContent(
            id = "sunnah_duha_hadith_muslim_720",
            contentType = IslamicContentType.HADITH,
            sunnahSlots = setOf(SunnahAlarmSlot.DUHA_PRIMARY, SunnahAlarmSlot.DUHA_SECONDARY),
            titleAr = "ركعتا الضحى تجزئان عن صدقة المفاصل",
            fullTextAr = "عن أبي ذرٍّ رضيَ اللهُ عنهُ عنِ النبيِّ ﷺ أنَّهُ قال: «يُصبِحُ على كلِّ سُلامَى مِن أحدِكم صدقةٌ، فكلُّ تسبيحةٍ صدقةٌ، وكلُّ تحميدةٍ صدقةٌ، وكلُّ تهليلةٍ صدقةٌ، وكلُّ تكبيرةٍ صدقةٌ، وأمرٌ بالمعروفِ صدقةٌ، ونهيٌ عنِ المنكرِ صدقةٌ، ويُجزِئُ مِن ذلك ركعتانِ يركعُهما مِن الضُّحى».",
            notificationPreviewAr = "«ويُجزِئُ مِن ذلك ركعتانِ يركعُهما مِن الضُّحى» — صحيح مسلم",
            narratorAr = "أبو ذر الغفاري رضي الله عنه",
            muhaddithAr = "الإمام مسلم",
            sourceBookAr = "صحيح مسلم",
            referenceNumberAr = "رقم 720",
            rulingAr = "صحيح",
            takhrijAr = "أخرجه مسلم في صحيحه، كتاب صلاة المسافرين وقصرها، باب استحباب صلاة الضحى، حديث رقم 720",
            referenceUrl = DORAR_REF_URL,
            categoryAr = "فضل صلاة الضحى",
            reviewStatus = ContentReviewStatus.VERIFIED_APPROVED
        ),
        VerifiedPrayerContent(
            id = "sunnah_duha_witr_hadith_bukhari_1981",
            contentType = IslamicContentType.HADITH,
            sunnahSlots = setOf(SunnahAlarmSlot.DUHA_PRIMARY, SunnahAlarmSlot.DUHA_SECONDARY, SunnahAlarmSlot.WITR),
            titleAr = "وصية النبي ﷺ بركعتي الضحى والوتر",
            fullTextAr = "عن أبي هريرةَ رضيَ اللهُ عنهُ قال: «أوصاني خليلي ﷺ بثلاثٍ: صيامِ ثلاثةِ أيَّامٍ مِن كلِّ شهرٍ، وركعتَيِ الضُّحى، وأن أوتِرَ قبلَ أن أنامَ».",
            notificationPreviewAr = "«أوصاني خليلي ﷺ بثلاثٍ... وركعتَيِ الضُّحى، وأن أوتِرَ قبلَ أن أنامَ» — متفق عليه",
            narratorAr = "أبو هريرة رضي الله عنه",
            muhaddithAr = "البخاري ومسلم",
            sourceBookAr = "صحيح البخاري وصحيح مسلم",
            referenceNumberAr = "البخاري (1981) • مسلم (721)",
            rulingAr = "صحيح (متفق عليه)",
            takhrijAr = "أخرجه البخاري (1981) ومسلم (721) في استحباب ركعتي الضحى والوتر وصيام ثلاثة أيام من كل شهر",
            referenceUrl = DORAR_REF_URL,
            categoryAr = "فضل صلاة الضحى والوتر",
            reviewStatus = ContentReviewStatus.VERIFIED_APPROVED
        ),

        // ===== QIYAM & LAST THIRD OF NIGHT (قيام الليل والثلث الأخير) =====
        VerifiedPrayerContent(
            id = "sunnah_qiyam_hadith_last_third",
            contentType = IslamicContentType.HADITH,
            sunnahSlots = setOf(SunnahAlarmSlot.QIYAM),
            titleAr = "فضل الثلث الأخير من الليل",
            fullTextAr = "عن أبي هريرةَ رضيَ اللهُ عنهُ أنَّ رسولَ اللهِ ﷺ قال: «ينزِلُ ربُّنا تباركَ وتعالى كلَّ ليلةٍ إلى السَّماءِ الدُّنيا حينَ يبقى ثلثُ اللَّيلِ الآخرُ، يقولُ: مَن يدعوني فأستجيبَ له، مَن يسألني فأُعطيَهُ، مَن يستغفرني فأغفرَ له».",
            notificationPreviewAr = "«حينَ يبقى ثلثُ اللَّيلِ الآخرُ، يقولُ: مَن يدعوني فأستجيبَ له...» — متفق عليه",
            narratorAr = "أبو هريرة رضي الله عنه",
            muhaddithAr = "البخاري ومسلم",
            sourceBookAr = "صحيح البخاري وصحيح مسلم",
            referenceNumberAr = "البخاري (1145) • مسلم (758)",
            rulingAr = "صحيح (متفق عليه)",
            takhrijAr = "أخرجه البخاري في التهجد (1145) ومسلم في صلاة المسافرين (758)",
            referenceUrl = DORAR_REF_URL,
            categoryAr = "فضل قيام الليل",
            reviewStatus = ContentReviewStatus.VERIFIED_APPROVED
        ),
        VerifiedPrayerContent(
            id = "sunnah_qiyam_hadith_muslim_1163",
            contentType = IslamicContentType.HADITH,
            sunnahSlots = setOf(SunnahAlarmSlot.QIYAM),
            titleAr = "أفضل الصلاة بعد الفريضة صلاة الليل",
            fullTextAr = "عن أبي هريرةَ رضيَ اللهُ عنهُ قال: قالَ رسولُ اللهِ ﷺ: «أفضلُ الصَّلاةِ بعدَ الفريضةِ صلاةُ اللَّيلِ».",
            notificationPreviewAr = "«أفضلُ الصَّلاةِ بعدَ الفريضةِ صلاةُ اللَّيلِ» — صحيح مسلم",
            narratorAr = "أبو هريرة رضي الله عنه",
            muhaddithAr = "الإمام مسلم",
            sourceBookAr = "صحيح مسلم",
            referenceNumberAr = "رقم 1163",
            rulingAr = "صحيح",
            takhrijAr = "أخرجه مسلم في صحيحه، كتاب الصيام، حديث رقم 1163",
            referenceUrl = DORAR_REF_URL,
            categoryAr = "فضل قيام الليل",
            reviewStatus = ContentReviewStatus.VERIFIED_APPROVED
        ),

        // ===== WITR (صلاة الوتر) =====
        VerifiedPrayerContent(
            id = "sunnah_witr_hadith_bukhari_998",
            contentType = IslamicContentType.HADITH,
            sunnahSlots = setOf(SunnahAlarmSlot.WITR),
            titleAr = "اجعلوا آخر صلاتكم بالليل وترًا",
            fullTextAr = "عن عبدِ اللهِ بنِ عمرَ رضيَ اللهُ عنهما عنِ النبيِّ ﷺ قال: «اجعَلوا آخرَ صلاتِكم باللَّيلِ وِترًا».",
            notificationPreviewAr = "«اجعَلوا آخرَ صلاتِكم باللَّيلِ وِترًا» — متفق عليه",
            narratorAr = "عبد الله بن عمر رضي الله عنهما",
            muhaddithAr = "البخاري ومسلم",
            sourceBookAr = "صحيح البخاري وصحيح مسلم",
            referenceNumberAr = "البخاري (998) • مسلم (751)",
            rulingAr = "صحيح (متفق عليه)",
            takhrijAr = "أخرجه البخاري في الوتر (998) ومسلم في صلاة المسافرين (751)",
            referenceUrl = DORAR_REF_URL,
            categoryAr = "فضل صلاة الوتر",
            reviewStatus = ContentReviewStatus.VERIFIED_APPROVED
        ),

        // ===== RAWATIB (السنن الرواتب) =====
        VerifiedPrayerContent(
            id = "sunnah_rawatib_hadith_muslim_728",
            contentType = IslamicContentType.HADITH,
            sunnahSlots = setOf(
                SunnahAlarmSlot.RAWATIB_FAJR_BEFORE,
                SunnahAlarmSlot.RAWATIB_DHUHR_BEFORE,
                SunnahAlarmSlot.RAWATIB_DHUHR_AFTER,
                SunnahAlarmSlot.RAWATIB_MAGHRIB_AFTER,
                SunnahAlarmSlot.RAWATIB_ISHA_AFTER
            ),
            titleAr = "فضل المحافظة على السنن الرواتب",
            fullTextAr = "عن أمِّ حبيبةَ رضيَ اللهُ عنها قالت: سمِعتُ رسولَ اللهِ ﷺ يقولُ: «ما مِن عبدٍ مسلمٍ يُصلِّي للهِ كلَّ يومٍ ثِنْتَيْ عشرةَ ركعةً تطوُّعًا غيرَ فريضةٍ، إلَّا بنى اللهُ له بيتًا في الجنَّةِ».",
            notificationPreviewAr = "«من صلّى اثنتي عشرة ركعة تطوعًا بنى الله له بيتًا في الجنة» — صحيح مسلم",
            narratorAr = "أم حبيبة رملة بنت أبي سفيان رضي الله عنها",
            muhaddithAr = "الإمام مسلم",
            sourceBookAr = "صحيح مسلم",
            referenceNumberAr = "رقم 728",
            rulingAr = "صحيح",
            takhrijAr = "أخرجه مسلم في صحيحه، كتاب صلاة المسافرين وقصرها، باب فضل السنن الراتبة، حديث رقم 728",
            referenceUrl = DORAR_REF_URL,
            categoryAr = "فضل السنن الرواتب",
            reviewStatus = ContentReviewStatus.VERIFIED_APPROVED
        ),

        // ===== FASTING (الصيام والاثنين والخميس والأيام البيض) =====
        VerifiedPrayerContent(
            id = "fasting_monday_muslim_1162",
            contentType = IslamicContentType.HADITH,
            titleAr = "فضل صيام يوم الاثنين",
            fullTextAr = "عن أبي قتادةَ الأنصاريِّ رضيَ اللهُ عنهُ أنَّ رسولَ اللهِ ﷺ سُئل عن صومِ يومِ الاثنينِ؟ قال: «ذاك يومٌ وُلِدتُ فيه، ويومٌ بُعِثتُ — أو أُنزِلَ عليَّ فيه —».",
            notificationPreviewAr = "سُئل ﷺ عن صوم الاثنين فقال: «ذاك يومٌ وُلِدتُ فيه، ويومٌ بُعِثتُ» — صحيح مسلم",
            narratorAr = "أبو قتادة الأنصاري رضي الله عنه",
            muhaddithAr = "الإمام مسلم",
            sourceBookAr = "صحيح مسلم",
            referenceNumberAr = "رقم 1162",
            rulingAr = "صحيح",
            takhrijAr = "أخرجه مسلم في صحيحه، كتاب الصيام، باب استحباب صيام ثلاثة أيام من كل شهر وصوم يوم الاثنين، حديث رقم 1162",
            referenceUrl = DORAR_REF_URL,
            categoryAr = "صيام الاثنين والخميس",
            reviewStatus = ContentReviewStatus.VERIFIED_APPROVED
        ),
        VerifiedPrayerContent(
            id = "fasting_white_days_bukhari_1979",
            contentType = IslamicContentType.HADITH,
            titleAr = "صوم ثلاثة أيام من كل شهر صوم الدهر كله",
            fullTextAr = "عن عبدِ اللهِ بنِ عَمرٍو رضيَ اللهُ عنهما قال: قالَ رسولُ اللهِ ﷺ: «صومُ ثلاثةِ أيَّامٍ مِن كلِّ شهرٍ صومُ الدَّهرِ كلِّه».",
            notificationPreviewAr = "«صومُ ثلاثةِ أيَّامٍ مِن كلِّ شهرٍ صومُ الدَّهرِ كلِّه» — متفق عليه",
            narratorAr = "عبد الله بن عمرو بن العاص رضي الله عنهما",
            muhaddithAr = "البخاري ومسلم",
            sourceBookAr = "صحيح البخاري وصحيح مسلم",
            referenceNumberAr = "البخاري (1979) • مسلم (1159)",
            rulingAr = "صحيح (متفق عليه)",
            takhrijAr = "أخرجه البخاري في الصوم (1979) ومسلم في الصيام (1159)",
            referenceUrl = DORAR_REF_URL,
            categoryAr = "الأيام البيض",
            reviewStatus = ContentReviewStatus.VERIFIED_APPROVED
        ),
        VerifiedPrayerContent(
            id = "fasting_virtue_bukhari_2840",
            contentType = IslamicContentType.HADITH,
            titleAr = "فضل الصيام في سبيل الله",
            fullTextAr = "عن أبي سعيدٍ الخُدريِّ رضيَ اللهُ عنهُ قال: سمِعتُ النبيَّ ﷺ يقولُ: «مَن صامَ يومًا في سبيلِ اللهِ، بعَّد اللهُ وجهَهُ عنِ النَّارِ سبعينَ خريفًا».",
            notificationPreviewAr = "«مَن صامَ يومًا في سبيلِ اللهِ، بعَّد اللهُ وجهَهُ عنِ النَّارِ سبعينَ خريفًا» — متفق عليه",
            narratorAr = "أبو سعيد الخدري رضي الله عنه",
            muhaddithAr = "البخاري ومسلم",
            sourceBookAr = "صحيح البخاري وصحيح مسلم",
            referenceNumberAr = "البخاري (2840) • مسلم (1153)",
            rulingAr = "صحيح (متفق عليه)",
            takhrijAr = "أخرجه البخاري في الجهاد والسير (2840) ومسلم في الصيام (1153)",
            referenceUrl = DORAR_REF_URL,
            categoryAr = "فضل الصيام",
            reviewStatus = ContentReviewStatus.VERIFIED_APPROVED
        )
    )

    fun findById(id: String?): VerifiedPrayerContent? {
        if (id.isNullOrBlank()) return null
        return items.firstOrNull { it.id == id }
    }

    /**
     * Selects the next approved verified content for [prayerType] respecting [preference]
     * and avoiding the most recently delivered IDs in [recentContentIds] for smooth rotation.
     * STRICTLY excludes any item whose reviewStatus != VERIFIED_APPROVED.
     */
    fun selectNextVerifiedContent(
        prayerType: PrayerType,
        preference: PrayerContentPreference,
        recentContentIds: List<String>,
        catalogOverride: List<VerifiedPrayerContent> = items
    ): VerifiedPrayerContent? {
        if (preference == PrayerContentPreference.NONE) return null

        val approvedOnly = catalogOverride.filter { it.reviewStatus == ContentReviewStatus.VERIFIED_APPROVED }
        val prayerMatched = approvedOnly.filter { prayerType in it.prayerTypes }
        val poolByType = when (preference) {
            PrayerContentPreference.AUTO_ROTATE -> prayerMatched
            PrayerContentPreference.QURAN_ONLY -> prayerMatched.filter { it.contentType == IslamicContentType.QURAN_VERSE }
            PrayerContentPreference.HADITH_ONLY -> prayerMatched.filter { it.contentType == IslamicContentType.HADITH }
            PrayerContentPreference.NONE -> emptyList()
        }.ifEmpty { prayerMatched }

        if (poolByType.isEmpty()) return null

        // Prefer items NOT in recent history first; if all were shown, pick the least recently used!
        val unseen = poolByType.firstOrNull { it.id !in recentContentIds }
        if (unseen != null) return unseen

        // recentContentIds is ordered most-recent first -> highest index = oldest shown
        return poolByType.maxByOrNull { item ->
            val idx = recentContentIds.indexOf(item.id)
            if (idx == -1) Int.MAX_VALUE else idx
        }
    }

    /**
     * Selects the next approved verified content for a Sunnah / Nawafil reminder slot.
     * STRICTLY filters to VERIFIED_APPROVED items only.
     */
    fun selectNextVerifiedSunnahContent(
        slot: SunnahAlarmSlot,
        recentContentIds: List<String> = emptyList(),
        catalogOverride: List<VerifiedPrayerContent> = items
    ): VerifiedPrayerContent? {
        val pool = catalogOverride.filter {
            it.reviewStatus == ContentReviewStatus.VERIFIED_APPROVED && slot in it.sunnahSlots
        }
        if (pool.isEmpty()) return null
        val unseen = pool.firstOrNull { it.id !in recentContentIds }
        if (unseen != null) return unseen
        return pool.maxByOrNull { item ->
            val idx = recentContentIds.indexOf(item.id)
            if (idx == -1) Int.MAX_VALUE else idx
        }
    }
}
