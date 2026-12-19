package com.example.tracker.domain

/**
 * Default immutable catalog of 6 worship categories and 40 tasks for "محاسبتي اليومية".
 * All IDs are permanently fixed so historical daily_tracker_entries remain valid forever.
 */
object DefaultTrackerCatalog {

    // Stable category IDs
    const val CAT_PRAYER = "cat_prayer"
    const val CAT_NAWAFIL = "cat_nawafil"
    const val CAT_ADHKAR = "cat_adhkar"
    const val CAT_QURAN = "cat_quran"
    const val CAT_FASTING = "cat_fasting"
    const val CAT_GOOD_DEEDS = "cat_good_deeds"

    // Stable prayer task IDs
    const val TASK_PRAYER_FAJR = "task_prayer_fajr"
    const val TASK_PRAYER_DHUHR = "task_prayer_dhuhr"
    const val TASK_PRAYER_ASR = "task_prayer_asr"
    const val TASK_PRAYER_MAGHRIB = "task_prayer_maghrib"
    const val TASK_PRAYER_ISHA = "task_prayer_isha"

    // Stable nawafil task IDs
    const val TASK_NAFILA_RAWATIB = "task_nafila_rawatib"
    const val TASK_NAFILA_DUHA = "task_nafila_duha"
    const val TASK_NAFILA_QIYAM = "task_nafila_qiyam"
    const val TASK_NAFILA_WITR = "task_nafila_witr"
    const val TASK_NAFILA_OTHER = "task_nafila_other"

    // Stable adhkar task IDs
    const val TASK_DHIKR_MORNING = "task_dhikr_morning"
    const val TASK_DHIKR_EVENING = "task_dhikr_evening"
    const val TASK_DHIKR_AFTER_PRAYER = "task_dhikr_after_prayer"
    const val TASK_DHIKR_SLEEP = "task_dhikr_sleep"
    const val TASK_DHIKR_ISTIGHFAR = "task_dhikr_istighfar"
    const val TASK_DHIKR_TASBIH = "task_dhikr_tasbih"
    const val TASK_DHIKR_TAHMID = "task_dhikr_tahmid"
    const val TASK_DHIKR_TAHLIL = "task_dhikr_tahlil"
    const val TASK_DHIKR_SALAWAT = "task_dhikr_salawat"

    // Stable Quran task IDs
    const val TASK_QURAN_TILAWAH = "task_quran_tilawah"
    const val TASK_QURAN_TADABBUR = "task_quran_tadabbur"
    const val TASK_QURAN_HIFZ = "task_quran_hifz"
    const val TASK_QURAN_MURAJAAH = "task_quran_murajaah"
    const val TASK_QURAN_LISTEN = "task_quran_listen"

    // Stable fasting task IDs
    const val TASK_FASTING_MONDAY = "task_fasting_monday"
    const val TASK_FASTING_THURSDAY = "task_fasting_thursday"
    const val TASK_FASTING_WHITE_DAYS = "task_fasting_white_days"
    const val TASK_FASTING_VOLUNTARY = "task_fasting_voluntary"
    const val TASK_FASTING_RAMADAN = "task_fasting_ramadan"

    // Stable good deeds task IDs
    const val TASK_GOOD_PARENTS = "task_good_parents"
    const val TASK_GOOD_KINSHIP = "task_good_kinship"
    const val TASK_GOOD_CHARITY = "task_good_charity"
    const val TASK_GOOD_FEEDING = "task_good_feeding"
    const val TASK_GOOD_JOY = "task_good_joy"
    const val TASK_GOOD_NEEDY = "task_good_needy"
    const val TASK_GOOD_OTHERS = "task_good_others"
    const val TASK_GOOD_KIND_WORD = "task_good_kind_word"
    const val TASK_GOOD_VISIT_SICK = "task_good_visit_sick"
    const val TASK_GOOD_FORGIVENESS = "task_good_forgiveness"
    const val TASK_GOOD_OTHER = "task_good_other"

    private val prayerChoices = PrayerAttendanceChoice.entries.map { it.name }
    private val quranUnits = listOf("صفحة", "آية", "جزء", "مخصص")
    private val charityUnits = listOf("ج.م", "ر.س", "د.إ", "د.ك", "دولار", "مخصص")

    val defaultCategories: List<TrackerCategory> = listOf(
        TrackerCategory(
            id = CAT_PRAYER,
            nameAr = "الصلاة",
            iconName = "mosque",
            colorHex = "#0F766E",
            sortOrder = 1,
            isDefault = true
        ),
        TrackerCategory(
            id = CAT_NAWAFIL,
            nameAr = "النوافل",
            iconName = "auto_awesome",
            colorHex = "#0D9488",
            sortOrder = 2,
            isDefault = true
        ),
        TrackerCategory(
            id = CAT_ADHKAR,
            nameAr = "الأذكار",
            iconName = "spa",
            colorHex = "#BE185D",
            sortOrder = 3,
            isDefault = true
        ),
        TrackerCategory(
            id = CAT_QURAN,
            nameAr = "القرآن الكريم",
            iconName = "menu_book",
            colorHex = "#6366F1",
            sortOrder = 4,
            isDefault = true
        ),
        TrackerCategory(
            id = CAT_FASTING,
            nameAr = "الصيام",
            iconName = "nights_stay",
            colorHex = "#D97706",
            sortOrder = 5,
            isDefault = true
        ),
        TrackerCategory(
            id = CAT_GOOD_DEEDS,
            nameAr = "الأعمال الصالحة",
            iconName = "volunteer_activism",
            colorHex = "#EA580C",
            sortOrder = 6,
            isDefault = true
        )
    )

    val defaultTasks: List<TrackerTask> = listOf(
        // 1. الصلاة (5 فروض - اختيار الحالة الشخصية دون أحكام)
        TrackerTask(
            id = TASK_PRAYER_FAJR,
            categoryId = CAT_PRAYER,
            titleAr = "صلاة الفجر",
            iconName = "wb_twilight",
            inputType = TrackerInputType.CHOICE,
            choiceOptions = prayerChoices,
            applicabilityRule = TaskApplicabilityRule.DAILY,
            countsTowardDenominator = true,
            sortOrder = 1,
            isDefault = true
        ),
        TrackerTask(
            id = TASK_PRAYER_DHUHR,
            categoryId = CAT_PRAYER,
            titleAr = "صلاة الظهر",
            iconName = "wb_sunny",
            inputType = TrackerInputType.CHOICE,
            choiceOptions = prayerChoices,
            applicabilityRule = TaskApplicabilityRule.DAILY,
            countsTowardDenominator = true,
            sortOrder = 2,
            isDefault = true
        ),
        TrackerTask(
            id = TASK_PRAYER_ASR,
            categoryId = CAT_PRAYER,
            titleAr = "صلاة العصر",
            iconName = "light_mode",
            inputType = TrackerInputType.CHOICE,
            choiceOptions = prayerChoices,
            applicabilityRule = TaskApplicabilityRule.DAILY,
            countsTowardDenominator = true,
            sortOrder = 3,
            isDefault = true
        ),
        TrackerTask(
            id = TASK_PRAYER_MAGHRIB,
            categoryId = CAT_PRAYER,
            titleAr = "صلاة المغرب",
            iconName = "wb_twilight",
            inputType = TrackerInputType.CHOICE,
            choiceOptions = prayerChoices,
            applicabilityRule = TaskApplicabilityRule.DAILY,
            countsTowardDenominator = true,
            sortOrder = 4,
            isDefault = true
        ),
        TrackerTask(
            id = TASK_PRAYER_ISHA,
            categoryId = CAT_PRAYER,
            titleAr = "صلاة العشاء",
            iconName = "nights_stay",
            inputType = TrackerInputType.CHOICE,
            choiceOptions = prayerChoices,
            applicabilityRule = TaskApplicabilityRule.DAILY,
            countsTowardDenominator = true,
            sortOrder = 5,
            isDefault = true
        ),

        // 2. النوافل (5 مهام مستقلة مع عدد ركعات اختياري)
        TrackerTask(
            id = TASK_NAFILA_RAWATIB,
            categoryId = CAT_NAWAFIL,
            titleAr = "السنن الرواتب",
            subtitleAr = "عدد الركعات اختياري",
            iconName = "star",
            inputType = TrackerInputType.COUNTER,
            defaultUnitAr = "ركعة",
            applicabilityRule = TaskApplicabilityRule.DAILY,
            countsTowardDenominator = true,
            sortOrder = 1,
            isDefault = true
        ),
        TrackerTask(
            id = TASK_NAFILA_DUHA,
            categoryId = CAT_NAWAFIL,
            titleAr = "صلاة الضحى",
            subtitleAr = "عدد الركعات اختياري",
            iconName = "wb_sunny",
            inputType = TrackerInputType.COUNTER,
            defaultUnitAr = "ركعة",
            applicabilityRule = TaskApplicabilityRule.DAILY,
            countsTowardDenominator = true,
            sortOrder = 2,
            isDefault = true
        ),
        TrackerTask(
            id = TASK_NAFILA_QIYAM,
            categoryId = CAT_NAWAFIL,
            titleAr = "قيام الليل",
            subtitleAr = "عدد الركعات اختياري",
            iconName = "nights_stay",
            inputType = TrackerInputType.COUNTER,
            defaultUnitAr = "ركعة",
            applicabilityRule = TaskApplicabilityRule.DAILY,
            countsTowardDenominator = true,
            sortOrder = 3,
            isDefault = true
        ),
        TrackerTask(
            id = TASK_NAFILA_WITR,
            categoryId = CAT_NAWAFIL,
            titleAr = "صلاة الوتر",
            subtitleAr = "عدد الركعات اختياري",
            iconName = "bedtime",
            inputType = TrackerInputType.COUNTER,
            defaultUnitAr = "ركعة",
            applicabilityRule = TaskApplicabilityRule.DAILY,
            countsTowardDenominator = true,
            sortOrder = 4,
            isDefault = true
        ),
        TrackerTask(
            id = TASK_NAFILA_OTHER,
            categoryId = CAT_NAWAFIL,
            titleAr = "صلاة نافلة أخرى",
            subtitleAr = "تحية المسجد، سنة الوضوء، أو غيرها",
            iconName = "auto_awesome",
            inputType = TrackerInputType.COUNTER,
            defaultUnitAr = "ركعة",
            applicabilityRule = TaskApplicabilityRule.OPTIONAL_VOLUNTARY,
            countsTowardDenominator = false,
            sortOrder = 5,
            isDefault = true
        ),

        // 3. الأذكار (9 مهام - الأعداد الافتراضية للموثق فقط)
        TrackerTask(
            id = TASK_DHIKR_MORNING,
            categoryId = CAT_ADHKAR,
            titleAr = "أذكار الصباح",
            iconName = "wb_sunny",
            inputType = TrackerInputType.CHECKBOX,
            applicabilityRule = TaskApplicabilityRule.DAILY,
            countsTowardDenominator = true,
            sortOrder = 1,
            isDefault = true
        ),
        TrackerTask(
            id = TASK_DHIKR_EVENING,
            categoryId = CAT_ADHKAR,
            titleAr = "أذكار المساء",
            iconName = "wb_twilight",
            inputType = TrackerInputType.CHECKBOX,
            applicabilityRule = TaskApplicabilityRule.DAILY,
            countsTowardDenominator = true,
            sortOrder = 2,
            isDefault = true
        ),
        TrackerTask(
            id = TASK_DHIKR_AFTER_PRAYER,
            categoryId = CAT_ADHKAR,
            titleAr = "أذكار ما بعد الصلاة",
            iconName = "mosque",
            inputType = TrackerInputType.CHECKBOX,
            applicabilityRule = TaskApplicabilityRule.DAILY,
            countsTowardDenominator = true,
            sortOrder = 3,
            isDefault = true
        ),
        TrackerTask(
            id = TASK_DHIKR_SLEEP,
            categoryId = CAT_ADHKAR,
            titleAr = "أذكار النوم",
            iconName = "bedtime",
            inputType = TrackerInputType.CHECKBOX,
            applicabilityRule = TaskApplicabilityRule.DAILY,
            countsTowardDenominator = true,
            sortOrder = 4,
            isDefault = true
        ),
        TrackerTask(
            id = TASK_DHIKR_ISTIGHFAR,
            categoryId = CAT_ADHKAR,
            titleAr = "الاستغفار",
            subtitleAr = "ورد في صحيح مسلم (2702): 100 مرة في اليوم",
            iconName = "spa",
            inputType = TrackerInputType.COUNTER,
            defaultUnitAr = "مرة",
            defaultTargetCount = 100,
            applicabilityRule = TaskApplicabilityRule.DAILY,
            countsTowardDenominator = true,
            sortOrder = 5,
            isDefault = true
        ),
        TrackerTask(
            id = TASK_DHIKR_TASBIH,
            categoryId = CAT_ADHKAR,
            titleAr = "التسبيح",
            subtitleAr = "سبحان الله وبحمده",
            iconName = "blur_on",
            inputType = TrackerInputType.COUNTER,
            defaultUnitAr = "مرة",
            defaultTargetCount = 33,
            applicabilityRule = TaskApplicabilityRule.DAILY,
            countsTowardDenominator = true,
            sortOrder = 6,
            isDefault = true
        ),
        TrackerTask(
            id = TASK_DHIKR_TAHMID,
            categoryId = CAT_ADHKAR,
            titleAr = "التحميد",
            subtitleAr = "الحمد لله",
            iconName = "favorite",
            inputType = TrackerInputType.COUNTER,
            defaultUnitAr = "مرة",
            defaultTargetCount = 33,
            applicabilityRule = TaskApplicabilityRule.DAILY,
            countsTowardDenominator = true,
            sortOrder = 7,
            isDefault = true
        ),
        TrackerTask(
            id = TASK_DHIKR_TAHLIL,
            categoryId = CAT_ADHKAR,
            titleAr = "التهليل",
            subtitleAr = "لا إله إلا الله وحده لا شريك له",
            iconName = "star",
            inputType = TrackerInputType.COUNTER,
            defaultUnitAr = "مرة",
            defaultTargetCount = 100,
            applicabilityRule = TaskApplicabilityRule.DAILY,
            countsTowardDenominator = true,
            sortOrder = 8,
            isDefault = true
        ),
        TrackerTask(
            id = TASK_DHIKR_SALAWAT,
            categoryId = CAT_ADHKAR,
            titleAr = "الصلاة على النبي ﷺ",
            subtitleAr = "بالعدد الذي تيسر لك",
            iconName = "auto_awesome",
            inputType = TrackerInputType.COUNTER,
            defaultUnitAr = "مرة",
            defaultTargetCount = null,
            applicabilityRule = TaskApplicabilityRule.DAILY,
            countsTowardDenominator = true,
            sortOrder = 9,
            isDefault = true
        ),

        // 4. القرآن الكريم (5 مهام مع مقدار اختياري: صفحات / آيات / أجزاء / مخصص)
        TrackerTask(
            id = TASK_QURAN_TILAWAH,
            categoryId = CAT_QURAN,
            titleAr = "ورد التلاوة",
            iconName = "menu_book",
            inputType = TrackerInputType.QUANTITY,
            defaultUnitAr = "صفحة",
            allowedUnits = quranUnits,
            applicabilityRule = TaskApplicabilityRule.DAILY,
            countsTowardDenominator = true,
            sortOrder = 1,
            isDefault = true
        ),
        TrackerTask(
            id = TASK_QURAN_TADABBUR,
            categoryId = CAT_QURAN,
            titleAr = "ورد التدبر",
            iconName = "psychology",
            inputType = TrackerInputType.QUANTITY,
            defaultUnitAr = "آية",
            allowedUnits = quranUnits,
            applicabilityRule = TaskApplicabilityRule.DAILY,
            countsTowardDenominator = true,
            sortOrder = 2,
            isDefault = true
        ),
        TrackerTask(
            id = TASK_QURAN_HIFZ,
            categoryId = CAT_QURAN,
            titleAr = "حفظ آيات جديدة",
            iconName = "bookmark_add",
            inputType = TrackerInputType.QUANTITY,
            defaultUnitAr = "آية",
            allowedUnits = quranUnits,
            applicabilityRule = TaskApplicabilityRule.DAILY,
            countsTowardDenominator = true,
            sortOrder = 3,
            isDefault = true
        ),
        TrackerTask(
            id = TASK_QURAN_MURAJAAH,
            categoryId = CAT_QURAN,
            titleAr = "مراجعة الحفظ",
            iconName = "history_edu",
            inputType = TrackerInputType.QUANTITY,
            defaultUnitAr = "صفحة",
            allowedUnits = quranUnits,
            applicabilityRule = TaskApplicabilityRule.DAILY,
            countsTowardDenominator = true,
            sortOrder = 4,
            isDefault = true
        ),
        TrackerTask(
            id = TASK_QURAN_LISTEN,
            categoryId = CAT_QURAN,
            titleAr = "الاستماع إلى القرآن",
            iconName = "headphones",
            inputType = TrackerInputType.CHECKBOX,
            applicabilityRule = TaskApplicabilityRule.DAILY,
            countsTowardDenominator = true,
            sortOrder = 5,
            isDefault = true
        ),

        // 5. الصيام (5 مهام اختيارية تظهر حسب المناسبة ولا تدخل في المقام الحسابي أبدًا)
        TrackerTask(
            id = TASK_FASTING_MONDAY,
            categoryId = CAT_FASTING,
            titleAr = "صيام الاثنين",
            iconName = "nights_stay",
            inputType = TrackerInputType.CHECKBOX,
            applicabilityRule = TaskApplicabilityRule.MONDAY_ONLY,
            countsTowardDenominator = false,
            sortOrder = 1,
            isDefault = true
        ),
        TrackerTask(
            id = TASK_FASTING_THURSDAY,
            categoryId = CAT_FASTING,
            titleAr = "صيام الخميس",
            iconName = "nights_stay",
            inputType = TrackerInputType.CHECKBOX,
            applicabilityRule = TaskApplicabilityRule.THURSDAY_ONLY,
            countsTowardDenominator = false,
            sortOrder = 2,
            isDefault = true
        ),
        TrackerTask(
            id = TASK_FASTING_WHITE_DAYS,
            categoryId = CAT_FASTING,
            titleAr = "الأيام البيض",
            subtitleAr = "أيام 13 و14 و15 من الشهر الهجري",
            iconName = "brightness_3",
            inputType = TrackerInputType.CHECKBOX,
            applicabilityRule = TaskApplicabilityRule.WHITE_DAYS_ONLY,
            countsTowardDenominator = false,
            sortOrder = 3,
            isDefault = true
        ),
        TrackerTask(
            id = TASK_FASTING_VOLUNTARY,
            categoryId = CAT_FASTING,
            titleAr = "صيام نافلة آخر",
            iconName = "star_outline",
            inputType = TrackerInputType.CHECKBOX,
            applicabilityRule = TaskApplicabilityRule.OPTIONAL_VOLUNTARY,
            countsTowardDenominator = false,
            sortOrder = 4,
            isDefault = true
        ),
        TrackerTask(
            id = TASK_FASTING_RAMADAN,
            categoryId = CAT_FASTING,
            titleAr = "صيام رمضان",
            iconName = "dark_mode",
            inputType = TrackerInputType.CHECKBOX,
            applicabilityRule = TaskApplicabilityRule.RAMADAN_ONLY,
            countsTowardDenominator = false,
            sortOrder = 5,
            isDefault = true
        ),

        // 6. الأعمال الصالحة (11 مهمة مع خصوصية تامة لمبلغ الصدقة)
        TrackerTask(
            id = TASK_GOOD_PARENTS,
            categoryId = CAT_GOOD_DEEDS,
            titleAr = "بر الوالدين",
            iconName = "family_restroom",
            inputType = TrackerInputType.CHECKBOX,
            applicabilityRule = TaskApplicabilityRule.DAILY,
            countsTowardDenominator = true,
            sortOrder = 1,
            isDefault = true
        ),
        TrackerTask(
            id = TASK_GOOD_KINSHIP,
            categoryId = CAT_GOOD_DEEDS,
            titleAr = "صلة الرحم",
            iconName = "groups",
            inputType = TrackerInputType.CHECKBOX,
            applicabilityRule = TaskApplicabilityRule.DAILY,
            countsTowardDenominator = true,
            sortOrder = 2,
            isDefault = true
        ),
        TrackerTask(
            id = TASK_GOOD_CHARITY,
            categoryId = CAT_GOOD_DEEDS,
            titleAr = "الصدقة بالمال",
            subtitleAr = "المبلغ اختياري ومحفوظ بخصوصية تامة",
            iconName = "volunteer_activism",
            inputType = TrackerInputType.QUANTITY,
            defaultUnitAr = "ج.م",
            allowedUnits = charityUnits,
            applicabilityRule = TaskApplicabilityRule.DAILY,
            countsTowardDenominator = true,
            isPrivateAmount = true,
            sortOrder = 3,
            isDefault = true
        ),
        TrackerTask(
            id = TASK_GOOD_FEEDING,
            categoryId = CAT_GOOD_DEEDS,
            titleAr = "إطعام الطعام",
            iconName = "restaurant",
            inputType = TrackerInputType.CHECKBOX,
            applicabilityRule = TaskApplicabilityRule.DAILY,
            countsTowardDenominator = true,
            sortOrder = 4,
            isDefault = true
        ),
        TrackerTask(
            id = TASK_GOOD_JOY,
            categoryId = CAT_GOOD_DEEDS,
            titleAr = "إدخال السرور على مسلم",
            iconName = "sentiment_satisfied",
            inputType = TrackerInputType.CHECKBOX,
            applicabilityRule = TaskApplicabilityRule.DAILY,
            countsTowardDenominator = true,
            sortOrder = 5,
            isDefault = true
        ),
        TrackerTask(
            id = TASK_GOOD_NEEDY,
            categoryId = CAT_GOOD_DEEDS,
            titleAr = "مساعدة محتاج",
            iconName = "handshake",
            inputType = TrackerInputType.CHECKBOX,
            applicabilityRule = TaskApplicabilityRule.DAILY,
            countsTowardDenominator = true,
            sortOrder = 6,
            isDefault = true
        ),
        TrackerTask(
            id = TASK_GOOD_OTHERS,
            categoryId = CAT_GOOD_DEEDS,
            titleAr = "مساعدة الآخرين",
            iconName = "diversity_1",
            inputType = TrackerInputType.CHECKBOX,
            applicabilityRule = TaskApplicabilityRule.DAILY,
            countsTowardDenominator = true,
            sortOrder = 7,
            isDefault = true
        ),
        TrackerTask(
            id = TASK_GOOD_KIND_WORD,
            categoryId = CAT_GOOD_DEEDS,
            titleAr = "الكلمة الطيبة",
            iconName = "chat_bubble",
            inputType = TrackerInputType.CHECKBOX,
            applicabilityRule = TaskApplicabilityRule.DAILY,
            countsTowardDenominator = true,
            sortOrder = 8,
            isDefault = true
        ),
        TrackerTask(
            id = TASK_GOOD_VISIT_SICK,
            categoryId = CAT_GOOD_DEEDS,
            titleAr = "زيارة مريض",
            iconName = "local_hospital",
            inputType = TrackerInputType.CHECKBOX,
            applicabilityRule = TaskApplicabilityRule.OPTIONAL_VOLUNTARY,
            countsTowardDenominator = false,
            sortOrder = 9,
            isDefault = true
        ),
        TrackerTask(
            id = TASK_GOOD_FORGIVENESS,
            categoryId = CAT_GOOD_DEEDS,
            titleAr = "العفو والتسامح",
            iconName = "favorite",
            inputType = TrackerInputType.CHECKBOX,
            applicabilityRule = TaskApplicabilityRule.DAILY,
            countsTowardDenominator = true,
            sortOrder = 10,
            isDefault = true
        ),
        TrackerTask(
            id = TASK_GOOD_OTHER,
            categoryId = CAT_GOOD_DEEDS,
            titleAr = "عمل خير آخر",
            subtitleAr = "يمكنك كتابة ملاحظة خاصة",
            iconName = "edit_note",
            inputType = TrackerInputType.NOTE,
            applicabilityRule = TaskApplicabilityRule.OPTIONAL_VOLUNTARY,
            countsTowardDenominator = false,
            sortOrder = 11,
            isDefault = true
        )
    )
}
