package com.example.data.local

import com.example.data.local.entities.DhikrItemEntity
import com.example.domain.model.Authenticity
import com.example.domain.model.DhikrCategory
import com.example.domain.model.SourceType

object PrepopulatedData {

    val categories = listOf(
        DhikrCategory("morning", "أذكار الصباح", "حصن المسلم في نهاره", "wb_sunny", isPrimaryWird = true),
        DhikrCategory("evening", "أذكار المساء", "طمأنينة وبركة في مسائك", "nights_stay", isPrimaryWird = true),
        DhikrCategory("sleep", "أذكار النوم", "حفظ وسكينة قبل النوم", "bedtime", isPrimaryWird = true),
        DhikrCategory("wake_up", "أذكار الاستيقاظ", "استفتاح اليوم بالحمد والتوحيد", "alarm"),
        DhikrCategory("after_prayer", "أذكار بعد الصلاة", "الأدعية والأذكار عقب الصلوات المفروضة", "mosque", isPrimaryWird = true),
        DhikrCategory("ablution", "أذكار الوضوء", "ما يقال قبل الوضوء وبعده", "water_drop"),
        DhikrCategory("home", "دخول المنزل والخروج منه", "التوكل والبركة في البيت", "home"),
        DhikrCategory("restroom", "دخول الخلاء والخروج منه", "الاستعاذة وطلب المغفرة", "meeting_room"),
        DhikrCategory("mosque", "دخول المسجد والخروج منه", "آداب بيوت الله تعالى", "location_city"),
        DhikrCategory("travel", "السفر والركوب", "دعاء الركوب وتيسير السفر", "directions_car"),
        DhikrCategory("quran_duas", "أدعية القرآن الكريم", "جوامع الدعاء من كتاب الله تعالى", "menu_book", isPrimaryWird = true),
        DhikrCategory("prophets_duas", "أدعية الأنبياء والمرسلين", "أدعية الصفوة الواردة في التنزيل", "auto_awesome"),
        DhikrCategory("distress", "الكرب والهم والحزن", "تفريج الهموم وراحة البال", "healing"),
        DhikrCategory("forgiveness", "الاستغفار والتوبة", "سيد الاستغفار وطلب المغفرة", "cleaning_services", isPrimaryWird = true),
        DhikrCategory("provision", "الرزق وقضاء الدين", "طلب البركة والوفاء", "account_balance_wallet"),
        DhikrCategory("family", "الوالدان والأبناء", "بر الوالدين وصلاح الذرية", "family_restroom"),
        DhikrCategory("protection", "الحفظ والتحصين", "الاستعاذة والرقية الشرعية", "shield"),
        DhikrCategory("illness", "المرض وعيادة المريض", "الشفاء والعافية بإذن الله", "local_hospital"),
        DhikrCategory("rain", "المطر والرياح والرعد", "طلب الغيث النافع والرحمة", "cloud"),
        DhikrCategory("gratitude", "الشكر والحمد", "الاعتراف بنعم الله تعالى", "favorite"),
        DhikrCategory("istikhara", "دعاء الاستخارة", "طلب الخيرة في سائر الأمور", "explore"),
        DhikrCategory("hajj", "الحج والعمرة", "التلبية وأذكار الطواف والسعي", "flag"),
        DhikrCategory("friday", "أذكار يوم الجمعة", "الصلاة على النبي ﷺ وساعة الإجابة", "star")
    )

    fun getInitialDhikrItems(): List<DhikrItemEntity> {
        val list = mutableListOf<DhikrItemEntity>()
        var idCounter = 1L

        fun add(
            category: String,
            title: String,
            text: String,
            repeat: Int = 1,
            sourceType: SourceType = SourceType.HADITH,
            sourceName: String,
            bookName: String? = null,
            chapterName: String? = null,
            hadithNumber: String? = null,
            narrator: String? = null,
            authenticity: Authenticity = Authenticity.SAHIH,
            surah: String? = null,
            verse: String? = null,
            benefit: String? = null,
            explanation: String? = null,
            tags: String = ""
        ) {
            list.add(
                DhikrItemEntity(
                    id = idCounter,
                    categoryId = category,
                    title = title,
                    arabicText = text,
                    repeatCount = repeat,
                    sourceType = sourceType.name,
                    sourceName = sourceName,
                    bookName = bookName,
                    chapterName = chapterName,
                    hadithNumber = hadithNumber,
                    narrator = narrator,
                    authenticity = authenticity.name,
                    quranSurah = surah,
                    quranVerse = verse,
                    benefit = benefit,
                    explanation = explanation,
                    tags = tags,
                    isVerified = true,
                    isFavorite = false,
                    orderIndex = list.size + 1
                )
            )
            idCounter++
        }

        // ==================== 1. أذكار الصباح ====================
        add(
            category = "morning",
            title = "آية الكرسي",
            text = "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ ۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ ۚ لَّهُ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ ۗ مَن ذَا الَّذِي يَشْفَعُ عِندَهُ إِلَّا بِإِذْنِهِ ۚ يَعْلَمُ مَا بَيْنَ أَيْدِيهِمْ وَمَا خَلْفَهُمْ ۖ وَلَا يُحِيطُونَ بِشَيْءٍ مِّنْ عِلْمِهِ إِلَّا بِمَا شَاءَ ۚ وَسِعَ كُرْسِيُّهُ السَّمَاوَاتِ وَالْأَرْضَ ۖ وَلَا يَئُودُهُ حِفْظُهُمَا ۚ وَهُوَ الْعَلِيُّ الْعَظِيمُ",
            repeat = 1,
            sourceType = SourceType.QURAN,
            sourceName = "القرآن الكريم",
            surah = "سورة البقرة",
            verse = "255",
            authenticity = Authenticity.QURANIC,
            benefit = "من قالها حين يصبح أُجير من الجن حتى يمسي، ومن قالها حين يمسي أُجير منهم حتى يصبح.",
            tags = "صباح, حماية, آية الكرسي, تحصين"
        )

        add(
            category = "morning",
            title = "المعوذات (الإخلاص والفلق والناس)",
            text = "قُلْ هُوَ اللَّهُ أَحَدٌ ۝ اللَّهُ الصَّمَدُ ۝ لَمْ يَلِدْ وَلَمْ يُولَدْ ۝ وَلَمْ يَكُن لَّهُ كُفُوًا أَحَدٌ ۝\n\nقُلْ أَعُوذُ بِرَبِّ الْفَلَقِ ۝ مِن شَرِّ مَا خَلَقَ ۝ وَمِن شَرِّ غَاسِقٍ إِذَا وَقَبَ ۝ وَمِن شَرِّ النَّفَّاثَاتِ فِي الْعُقَدِ ۝ وَمِن شَرِّ حَاسِدٍ إِذَا حَسَدَ ۝\n\nقُلْ أَعُوذُ بِرَبِّ النَّاسِ ۝ مَلِكِ النَّاسِ ۝ إِلَٰهِ النَّاسِ ۝ مِن شَرِّ الْوَسْوَاسِ الْخَنَّاسِ ۝ الَّذِي يُوَسْوِسُ فِي صُدُورِ النَّاسِ ۝ مِنَ الْجِنَّةِ وَالنَّاسِ",
            repeat = 3,
            sourceType = SourceType.HADITH,
            sourceName = "سنن أبي داود وجامع الترمذي",
            bookName = "كتاب الأدب",
            chapterName = "ما يقول إذا أصبح",
            hadithNumber = "5082",
            narrator = "عبد الله بن خبيب رضي الله عنه",
            authenticity = Authenticity.HASAN,
            benefit = "قال ﷺ: «قُلْ: قُلْ هُوَ اللَّهُ أَحَدٌ، وَالمُعَوِّذَتَيْنِ، حِينَ تُمْسِي وَحِينَ تُصْبِحُ ثَلاَثَ مَرَّاتٍ، تَكْفِيكَ مِنْ كُلِّ شَيْءٍ».",
            tags = "صباح, المعوذات, الإخلاص, الفلق, الناس, حماية"
        )

        add(
            category = "morning",
            title = "أصبحنا وأصبح الملك لله",
            text = "أَصْبَحْنَا وَأَصْبَحَ المُلْكُ لِلَّهِ، وَالحَمْدُ لِلَّهِ، لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ المُلْكُ وَلَهُ الحَمْدُ، وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ، رَبِّ أَسْأَلُكَ خَيْرَ مَا فِي هَذَا اليَوْمِ وَخَيْرَ مَا بَعْدَهُ، وَأَعُوذُ بِكَ مِنْ شَرِّ مَا فِي هَذَا اليَوْمِ وَشَرِّ مَا بَعْدَهُ، رَبِّ أَعُوذُ بِكَ مِنَ الكَسَلِ وَسُوءِ الكِبَرِ، رَبِّ أَعُوذُ بِكَ مِنْ عَذَابٍ فِي النَّارِ وَعَذَابٍ فِي القَبْرِ",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "صحيح مسلم",
            bookName = "كتاب الذكر والدعاء والتوبة والاستغفار",
            chapterName = "باب التعوذ من شر ما عمل ومن شر ما لم يعمل",
            hadithNumber = "2723",
            narrator = "عبد الله بن مسعود رضي الله عنه",
            authenticity = Authenticity.SAHIH,
            benefit = "دعاء التوحيد والاستعاذة من الكسل وعذاب القبر والنار في مفتتح اليوم.",
            tags = "صباح, التوحيد, الاستعاذة"
        )

        add(
            category = "morning",
            title = "سيد الاستغفار",
            text = "اللَّهُمَّ أَنْتَ رَبِّي لَا إِلَهَ إِلَّا أَنْتَ، خَلَقْتَنِي وَأَنَا عَبْدُكَ، وَأَنَا عَلَى عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ، أَعُوذُ بِكَ مِنْ شَرِّ مَا صَنَعْتُ، أَبُوءُ لَكَ بِنِعْمَتِكَ عَلَيَّ، وَأَبُوءُ لَكَ بِذَنْبِي فَاغْفِرْ لِي فَإِنَّهُ لَا يَغْفِرُ الذُّنُوبَ إِلَّا أَنْتَ",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "صحيح البخاري",
            bookName = "كتاب الدعوات",
            chapterName = "باب أفضل الاستغفار",
            hadithNumber = "6306",
            narrator = "شداد بن أوس رضي الله عنه",
            authenticity = Authenticity.SAHIH,
            benefit = "من قالها موقنًا بها حين يمسي فمات من ليلته دخل الجنة، وكذلك إذا أصبح فمات من يومه دخل الجنة.",
            tags = "صباح, مساء, استغفار, سيد الاستغفار, توبة"
        )

        add(
            category = "morning",
            title = "اللهم بك أصبحنا وبك أمسينا",
            text = "اللَّهُمَّ بِكَ أَصْبَحْنَا، وَبِكَ أَمْسَيْنَا، وَبِكَ نَحْيَا، وَبِكَ نَمُوتُ، وَإِلَيْكَ النُّشُورُ",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "جامع الترمذي وسنن أبي داود",
            bookName = "كتاب الدعوات",
            chapterName = "ما يقول إذا أصبح",
            hadithNumber = "3391",
            narrator = "أبو هريرة رضي الله عنه",
            authenticity = Authenticity.SAHIH,
            benefit = "إقرار بنعمة الحياة والنشور وبداية اليوم بتسليم الأمر لله.",
            tags = "صباح, توكل"
        )

        add(
            category = "morning",
            title = "رضيت بالله رباً وبالإسلام ديناً",
            text = "رَضِيتُ بِاللَّهِ رَبًّا، وَبِالإِسْلَامِ دِينًا، وَبِمُحَمَّدٍ صَلَّى اللَّهُ عَلَيْهِ وَسَلَّمَ نَبِيًّا",
            repeat = 3,
            sourceType = SourceType.HADITH,
            sourceName = "سنن أبي داود ومسند أحمد",
            bookName = "كتاب الأدب",
            chapterName = "ما يقول إذا أصبح",
            hadithNumber = "5072",
            narrator = "ثوبان رضي الله عنه",
            authenticity = Authenticity.HASAN,
            benefit = "من قالها ثلاثًا حين يصبح وثلاثًا حين يمسي كان حقًا على الله أن يرضيه يوم القيامة.",
            tags = "صباح, مساء, الرضا, الإيمان"
        )

        add(
            category = "morning",
            title = "بسم الله الذي لا يضر مع اسمه شيء",
            text = "بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ العَلِيمُ",
            repeat = 3,
            sourceType = SourceType.HADITH,
            sourceName = "جامع الترمذي وسنن أبي داود",
            bookName = "كتاب الدعوات",
            chapterName = "ما يقول إذا أصبح",
            hadithNumber = "3388",
            narrator = "عثمان بن عفان رضي الله عنه",
            authenticity = Authenticity.SAHIH,
            benefit = "من قالها ثلاثًا إذا أصبح وثلاثًا إذا أمسى لم يضره شيء.",
            tags = "صباح, مساء, حماية, تحصين, ضرر"
        )

        add(
            category = "morning",
            title = "يا حي يا قيوم برحمتك أستغيث",
            text = "يَا حَيُّ يَا قَيُّومُ بِرَحْمَتِكَ أَسْتَغِيثُ، أَصْلِحْ لِي شَأْنِي كُلَّهُ، وَلَا تَكِلْنِي إِلَى نَفْسِي طَرْفَةَ عَيْنٍ",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "سنن النسائي الكبرى والمستدرك",
            bookName = "عمل اليوم والليلة",
            chapterName = "باب ما يقول إذا أصبح",
            hadithNumber = "10405",
            narrator = "أنس بن مالك رضي الله عنه",
            authenticity = Authenticity.HASAN,
            benefit = "وصية النبي ﷺ لابنته فاطمة رضي الله عنها أن تقولها صباحًا ومساءً.",
            tags = "صباح, مساء, توكل, استغاثة"
        )

        add(
            category = "morning",
            title = "سبحان الله وبحمده عدد خلقه",
            text = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، عَدَدَ خَلْقِهِ، وَرِضَا نَفْسِهِ، وَزِنَةَ عَرْشِهِ، وَمِدَادَ كَلِمَاتِهِ",
            repeat = 3,
            sourceType = SourceType.HADITH,
            sourceName = "صحيح مسلم",
            bookName = "كتاب الذكر والدعاء",
            chapterName = "باب التسبيح أول النهار وعند النوم",
            hadithNumber = "2726",
            narrator = "جويرية أم المؤمنين رضي الله عنها",
            authenticity = Authenticity.SAHIH,
            benefit = "قال النبي ﷺ: «لَقَدْ قُلْتُ بَعْدَكِ أَرْبَعَ كَلِمَاتٍ ثَلاَثَ مَرَّاتٍ، لَوْ وُزِنَتْ بِمَا قُلْتِ مُنْذُ الْيَوْمِ لَوَزَنَتْهُنَّ».",
            tags = "صباح, تسبيح, أجر عظيم"
        )

        add(
            category = "morning",
            title = "سبحان الله وبحمده (100 مرة)",
            text = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ",
            repeat = 100,
            sourceType = SourceType.HADITH,
            sourceName = "صحيح مسلم",
            bookName = "كتاب الذكر والدعاء",
            chapterName = "باب فضل التهليل والتسبيح والدعاء",
            hadithNumber = "2692",
            narrator = "أبو هريرة رضي الله عنه",
            authenticity = Authenticity.SAHIH,
            benefit = "من قالها مائة مرة لم يأت أحد يوم القيامة بأفضل مما جاء به إلا أحد قال مثل ما قال أو زاد عليه، وحُطت خطاياه وإن كانت مثل زبد البحر.",
            tags = "صباح, مساء, مغفرة, تسبيح"
        )

        // ==================== 2. أذكار المساء ====================
        add(
            category = "evening",
            title = "أمسينا وأمسى الملك لله",
            text = "أَمْسَيْنَا وَأَمْسَى المُلْكُ لِلَّهِ، وَالحَمْدُ لِلَّهِ، لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ المُلْكُ وَلَهُ الحَمْدُ، وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ، رَبِّ أَسْأَلُكَ خَيْرَ مَا فِي هَذِهِ اللَّيْلَةِ وَخَيْرَ مَا بَعْدَهَا، وَأَعُوذُ بِكَ مِنْ شَرِّ مَا فِي هَذِهِ اللَّيْلَةِ وَشَرِّ مَا بَعْدَهَا، رَبِّ أَعُوذُ بِكَ مِنَ الكَسَلِ وَسُوءِ الكِبَرِ، رَبِّ أَعُوذُ بِكَ مِنْ عَذَابٍ فِي النَّارِ وَعَذَابٍ فِي القَبْرِ",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "صحيح مسلم",
            bookName = "كتاب الذكر والدعاء",
            chapterName = "باب ما يقول عند الصباح والمساء",
            hadithNumber = "2723",
            narrator = "عبد الله بن مسعود رضي الله عنه",
            authenticity = Authenticity.SAHIH,
            benefit = "دعاء التوحيد والاستعاذة عند استقبال المساء.",
            tags = "مساء, استعاذة, توحيد"
        )

        add(
            category = "evening",
            title = "اللهم بك أمسينا وبك أصبحنا",
            text = "اللَّهُمَّ بِكَ أَمْسَيْنَا، وَبِكَ أَصْبَحْنَا، وَبِكَ نَحْيَا، وَبِكَ نَمُوتُ، وَإِلَيْكَ المَصِيرُ",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "جامع الترمذي",
            bookName = "كتاب الدعوات",
            chapterName = "ما يقول إذا أمسى",
            hadithNumber = "3391",
            narrator = "أبو هريرة رضي الله عنه",
            authenticity = Authenticity.SAHIH,
            tags = "مساء, تسليم"
        )

        add(
            category = "evening",
            title = "أعوذ بكلمات الله التامات من شر ما خلق",
            text = "أَعُوذُ بِكَلِمَاتِ اللَّهِ التَّامَّاتِ مِنْ شَرِّ مَا خَلَقَ",
            repeat = 3,
            sourceType = SourceType.HADITH,
            sourceName = "صحيح مسلم",
            bookName = "كتاب الذكر والدعاء",
            chapterName = "باب في التعوذ من سوء القضاء",
            hadithNumber = "2709",
            narrator = "أبو هريرة رضي الله عنه",
            authenticity = Authenticity.SAHIH,
            benefit = "من قالها ثلاث مرات حين يمسي لم تضره حُمَة (لدغة عقرب أو حية أو سوء) تلك الليلة.",
            tags = "مساء, حفظ, تحصين, لدغ"
        )

        // ==================== 3. أذكار النوم ====================
        add(
            category = "sleep",
            title = "باسمك ربي وضعت جنبي",
            text = "بِاسْمِكَ رَبِّي وَضَعْتُ جَنْبِي وَبِكَ أَرْفَعُهُ، إِنْ أَمْسَكْتَ نَفْسِي فَارْحَمْهَا، وَإِنْ أَرْسَلْتَهَا فَاحْفَظْهَا بِمَا تَحْفَظُ بِهِ عِبَادَكَ الصَّالِحِينَ",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "صحيح البخاري",
            bookName = "كتاب الدعوات",
            chapterName = "باب ما يقول إذا نام",
            hadithNumber = "6320",
            narrator = "أبو هريرة رضي الله عنه",
            authenticity = Authenticity.SAHIH,
            benefit = "تفويض الروح لله تعالى وحفظ النفس أثناء النوم.",
            tags = "نوم, حفظ, تسليم"
        )

        add(
            category = "sleep",
            title = "اللهم قني عذابك يوم تبعث عبادك",
            text = "اللَّهُمَّ قِنِي عَذَابَكَ يَوْمَ تَبْعَثُ عِبَادَكَ",
            repeat = 3,
            sourceType = SourceType.HADITH,
            sourceName = "جامع الترمذي وسنن أبي داود",
            bookName = "كتاب الأدب",
            chapterName = "ما يقول عند النوم",
            hadithNumber = "5045",
            narrator = "حذيفة بن اليمان والبراء بن عازب رضي الله عنهما",
            authenticity = Authenticity.SAHIH,
            benefit = "كان رسول الله ﷺ إذا أراد أن يرقد وضع يده اليمنى تحت خده ثم قالها ثلاث مرات.",
            tags = "نوم, وقاية, الآخرة"
        )

        add(
            category = "sleep",
            title = "تسبيح النوم (33 سبحان الله، 33 الحمد لله، 34 الله أكبر)",
            text = "سُبْحَانَ اللَّهِ (33 مَرَّةً)، الحَمْدُ لِلَّهِ (33 مَرَّةً)، اللَّهُ أَكْبَرُ (34 مَرَّةً)",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "صحيح البخاري وصحيح مسلم",
            bookName = "كتاب فرض الخمس",
            chapterName = "باب الدليل على أن الخمس لنوائب المسلمين",
            hadithNumber = "3113",
            narrator = "علي بن أبي طالب رضي الله عنه",
            authenticity = Authenticity.SAHIH,
            benefit = "علّمه النبي ﷺ لعلي وفاطمة رضي الله عنهما وقال: «خَيْرٌ لَكُمَا مِنْ خَادِمٍ».",
            tags = "نوم, قوة, تسبيح, تحميد, تكبير"
        )

        add(
            category = "sleep",
            title = "خواتيم سورة البقرة (الآيتان 285-286)",
            text = "آمَنَ الرَّسُولُ بِمَا أُنزِلَ إِلَيْهِ مِن رَّبِّهِ وَالْمُؤْمِنُونَ ۚ كُلٌّ آمَنَ بِاللَّهِ وَمَلَائِكَتِهِ وَكُتُبِهِ وَرُسُلِهِ لَا نُفَرِّقُ بَيْنَ أَحَدٍ مِّن رُّسُلِهِ ۚ وَقَالُوا سَمِعْنَا وَأَطَعْنَا ۖ غُفْرَانَكَ رَبَّنَا وَإِلَيْكَ الْمَصِيرُ ۝ لَا يُكَلِّفُ اللَّهُ نَفْسًا إِلَّا وُسْعَهَا ۚ لَهَا مَا كَسَبَتْ وَعَلَيْهَا مَا اكْتَسَبَتْ ۗ رَبَّنَا لَا تُؤَاخِذْنَا إِن نَّسِينَا أَوْ أَخْطَأْنَا ۚ رَبَّنَا وَلَا تَحْمِلْ عَلَيْنَا إِصْرًا كَمَا حَمَلْتَهُ عَلَى الَّذِينَ مِن قَبْلِنَا ۚ رَبَّنَا وَلَا تُحَمِّلْنَا مَا لَا طَاقَةَ لَنَا بِهِ ۖ وَاعْفُ عَنَّا وَاغْفِرْ لَنَا وَارْحَمْنَا ۚ أَنتَ مَوْلَانَا فَانصُرْنَا عَلَى الْقَوْمِ الْكَافِرِينَ",
            repeat = 1,
            sourceType = SourceType.QURAN,
            sourceName = "صحيح البخاري والقرآن الكريم",
            bookName = "كتاب فضائل القرآن",
            chapterName = "باب فضل سورة البقرة",
            hadithNumber = "5009",
            surah = "سورة البقرة",
            verse = "285-286",
            authenticity = Authenticity.QURANIC,
            benefit = "قال رسول الله ﷺ: «مَنْ قَرَأَ بِالْآيَتَيْنِ مِنْ آخِرِ سُورَةِ الْبَقَرَةِ فِي لَيْلَةٍ كَفَتَاهُ».",
            tags = "نوم, سورة البقرة, كفاية, حماية"
        )

        // ==================== 4. أذكار الاستيقاظ ====================
        add(
            category = "wake_up",
            title = "الحمد لله الذي أحيانا بعد ما أماتنا",
            text = "الحَمْدُ لِلَّهِ الَّذِي أَحْيَانَا بَعْدَ مَا أَمَاتَنَا وَإِلَيْهِ النُّشُورُ",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "صحيح البخاري",
            bookName = "كتاب الدعوات",
            chapterName = "باب ما يقول إذا أصبح",
            hadithNumber = "6312",
            narrator = "حذيفة بن اليمان رضي الله عنه",
            authenticity = Authenticity.SAHIH,
            benefit = "أول ما يستفتح به المسلم يومه بحمد الله على رد روحه.",
            tags = "استيقاظ, شكر, حياة"
        )

        // ==================== 5. أذكار بعد الصلاة ====================
        add(
            category = "after_prayer",
            title = "الاستغفار وقول اللهم أنت السلام",
            text = "أَسْتَغْفِرُ اللَّهَ، أَسْتَغْفِرُ اللَّهَ، أَسْتَغْفِرُ اللَّهَ، اللَّهُمَّ أَنْتَ السَّلَامُ وَمِنْكَ السَّلَامُ، تَبَارَكْتَ يَا ذَا الجَلَالِ وَالإِكْرَامِ",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "صحيح مسلم",
            bookName = "كتاب المساجد ومواضع الصلاة",
            chapterName = "باب استحباب الذكر بعد الصلاة وبيان صفته",
            hadithNumber = "591",
            narrator = "ثوبان رضي الله عنه",
            authenticity = Authenticity.SAHIH,
            benefit = "كان رسول الله ﷺ إذا انصرف من صلاته استغفر ثلاثًا وقال هذا الدعاء.",
            tags = "صلاة, استغفار, سلام"
        )

        add(
            category = "after_prayer",
            title = "التسبيح والتحميد والتكبير بعد الفريضة",
            text = "سُبْحَانَ اللَّهِ (33 مَرَّةً)، الحَمْدُ لِلَّهِ (33 مَرَّةً)، اللَّهُ أَكْبَرُ (33 مَرَّةً)\nثُمَّ تَمَامَ المِائَةِ:\nلَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ المُلْكُ وَلَهُ الحَمْدُ، وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "صحيح مسلم",
            bookName = "كتاب المساجد ومواضع الصلاة",
            chapterName = "باب استحباب الذكر بعد الصلاة",
            hadithNumber = "597",
            narrator = "أبو هريرة رضي الله عنه",
            authenticity = Authenticity.SAHIH,
            benefit = "من سبح الله في دبر كل صلاة ثلاثًا وثلاثين، وحمد ثلاثًا وثلاثين، وكبر ثلاثًا وثلاثين، وقال تمام المائة: لا إله إلا الله... غُفرت خطاياه وإن كانت مثل زبد البحر.",
            tags = "صلاة, تسبيح, مغفرة"
        )

        add(
            category = "after_prayer",
            title = "اللهم أعني على ذكرك وشكرك وحسن عبادتك",
            text = "اللَّهُمَّ أَعِنِّي عَلَى ذِكْرِكَ، وَشُكْرِكَ، وَحُسْنِ عِبَادَتِكَ",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "سنن أبي داود وسنن النسائي",
            bookName = "كتاب الصلاة",
            chapterName = "باب في الدعاء في الصلاة",
            hadithNumber = "1522",
            narrator = "معاذ بن جبل رضي الله عنه",
            authenticity = Authenticity.SAHIH,
            benefit = "أوصى به النبي ﷺ معاذ بن جبل قائلاً: «يا معاذ، والله إني لأحبك، فلا تدعنّ في دبر كل صلاة أن تقول...».",
            tags = "صلاة, عون, شكر, عبادة"
        )

        // ==================== 6. أذكار الخلاء ====================
        add(
            category = "restroom",
            title = "دعاء دخول الخلاء",
            text = "اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنَ الخُبُثِ وَالخَبَائِثِ",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "صحيح البخاري",
            bookName = "كتاب الوضوء",
            chapterName = "باب ما يقول عند الخلاء",
            hadithNumber = "142",
            narrator = "أنس بن مالك رضي الله عنه",
            authenticity = Authenticity.SAHIH,
            benefit = "ستر ما بين أعين الجن وعورات بني آدم والاستعاذة من ذكور الشياطين وإناثهم.",
            tags = "خلاء, دخول, استعاذة"
        )

        add(
            category = "restroom",
            title = "دعاء الخروج من الخلاء",
            text = "غُفْرَانَكَ",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "جامع الترمذي وسنن أبي داود",
            bookName = "كتاب الطهارة",
            chapterName = "ما يقول إذا خرج من الخلاء",
            hadithNumber = "7",
            narrator = "عائشة أم المؤمنين رضي الله عنها",
            authenticity = Authenticity.SAHIH,
            benefit = "طلب المغفرة شكراً لله على تيسير خروج الأذى وعافية البدن.",
            tags = "خلاء, خروج, مغفرة"
        )

        // ==================== 7. المنزل ====================
        add(
            category = "home",
            title = "دعاء الخروج من المنزل",
            text = "بِسْمِ اللَّهِ، تَوَكَّلْتُ عَلَى اللَّهِ، وَلَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "سنن أبي داود وجامع الترمذي",
            bookName = "كتاب الأدب",
            chapterName = "ما يقول إذا خرج من بيته",
            hadithNumber = "5095",
            narrator = "أنس بن مالك رضي الله عنه",
            authenticity = Authenticity.SAHIH,
            benefit = "يُقال له حينئذ: «هُدِيتَ، وَكُفِيتَ، وَوُقِيتَ»، وتتنحى عنه الشياطين.",
            tags = "منزل, خروج, توكل, وقاية"
        )

        add(
            category = "home",
            title = "دعاء دخول المنزل",
            text = "بِسْمِ اللَّهِ وَلَجْنَا، وَبِسْمِ اللَّهِ خَرَجْنَا، وَعَلَى رَبِّنَا تَوَكَّلْنَا، ثُمَّ لْيُسَلِّمْ عَلَى أَهْلِهِ",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "سنن أبي داود ومسند أحمد",
            bookName = "كتاب الأدب",
            chapterName = "ما يقول الرجل إذا دخل بيته",
            hadithNumber = "5096",
            narrator = "أبو مالك الأشعري رضي الله عنه",
            authenticity = Authenticity.HASAN,
            benefit = "من ذكر اسم الله عند دخوله قال الشيطان لأصحابه: «لا مبيت لكم ولا عشاء».",
            tags = "منزل, دخول, بركة, سلام"
        )

        // ==================== 8. المسجد ====================
        add(
            category = "mosque",
            title = "دعاء دخول المسجد",
            text = "بِسْمِ اللَّهِ، وَالصَّلَاةُ وَالسَّلَامُ عَلَى رَسُولِ اللَّهِ، اللَّهُمَّ افْتَحْ لِي أَبْوَابَ رَحْمَتِكَ",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "صحيح مسلم وسنن أبي داود",
            bookName = "كتاب صلاة المسافرين وقصرها",
            chapterName = "باب ما يقول إذا دخل المسجد",
            hadithNumber = "713",
            narrator = "أبو حميد أو أبو أسيد الساعدي رضي الله عنهما",
            authenticity = Authenticity.SAHIH,
            benefit = "استفتاح بيوت الله بطلب أبواب رحمته وفضله.",
            tags = "مسجد, دخول, رحمة"
        )

        add(
            category = "mosque",
            title = "دعاء الخروج من المسجد",
            text = "بِسْمِ اللَّهِ، وَالصَّلَاةُ وَالسَّلَامُ عَلَى رَسُولِ اللَّهِ، اللَّهُمَّ إِنِّي أَسْأَلُكَ مِنْ فَضْلِكَ",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "صحيح مسلم",
            bookName = "كتاب صلاة المسافرين وقصرها",
            chapterName = "باب ما يقول إذا خرج من المسجد",
            hadithNumber = "713",
            narrator = "أبو أسيد رضي الله عنه",
            authenticity = Authenticity.SAHIH,
            tags = "مسجد, خروج, فضل"
        )

        // ==================== 9. السفر والركوب ====================
        add(
            category = "travel",
            title = "دعاء الركوب والسفر",
            text = "بِسْمِ اللَّهِ، الحَمْدُ لِلَّهِ، ﴿سُبْحَانَ الَّذِي سَخَّرَ لَنَا هَٰذَا وَمَا كُنَّا لَهُ مُقْرِنِينَ * وَإِنَّا إِلَىٰ رَبِّنَا لَمُنقَلِبُونَ﴾، الحَمْدُ لِلَّهِ، الحَمْدُ لِلَّهِ، الحَمْدُ لِلَّهِ، اللَّهُ أَكْبَرُ، اللَّهُ أَكْبَرُ، اللَّهُ أَكْبَرُ، سُبْحَانَكَ اللَّهُمَّ إِنِّي ظَلَمْتُ نَفْسِي فَاغْفِرْ لِي، فَإِنَّهُ لَا يَغْفِرُ الذُّنُوبَ إِلَّا أَنْتَ\n\nاللَّهُمَّ إِنَّا نَسْأَلُكَ فِي سَفَرِنَا هَذَا البِرَّ وَالتَّقْوَى، وَمِنَ العَمَلِ مَا تَرْضَى، اللَّهُمَّ هَوِّنْ عَلَيْنَا سَفَرَنَا هَذَا وَاطْوِ عَنَّا بُعْدَهُ، اللَّهُمَّ أَنْتَ الصَّاحِبُ فِي السَّفَرِ، وَالخَلِيفَةُ فِي الأَهْلِ",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "صحيح مسلم وجامع الترمذي",
            bookName = "كتاب الحج",
            chapterName = "باب ما يقول إذا ركب إلى سفر الحج وغيره",
            hadithNumber = "1342",
            narrator = "عبد الله بن عمر وعلي بن أبي طالب رضي الله عنهم",
            authenticity = Authenticity.SAHIH,
            benefit = "حفظ المسافر وتيسير رحلته وحفظ أهله وماله في غيبته.",
            tags = "سفر, ركوب, سيارة, طائرة, تيسير"
        )

        // ==================== 10. أدعية القرآن الكريم ====================
        add(
            category = "quran_duas",
            title = "دعاء جوامع الخير في الدنيا والآخرة",
            text = "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ",
            repeat = 1,
            sourceType = SourceType.QURAN,
            sourceName = "القرآن الكريم",
            surah = "سورة البقرة",
            verse = "201",
            authenticity = Authenticity.QURANIC,
            benefit = "كان أكثر دعاء النبي ﷺ كما روى أنس رضي الله عنه في صحيح البخاري (6389).",
            tags = "قرآن, حسنة, دنيا, آخرة, جامع الدعاء"
        )

        add(
            category = "quran_duas",
            title = "دعاء طلب الهداية والثبات",
            text = "رَبَّنَا لَا تُزِغْ قُلُوبَنَا بَعْدَ إِذْ هَدَيْتَنَا وَهَبْ لَنَا مِن لَّدُنكَ رَحْمَةً ۚ إِنَّكَ أَنتَ الْوَهَّابُ",
            repeat = 1,
            sourceType = SourceType.QURAN,
            sourceName = "القرآن الكريم",
            surah = "سورة آل عمران",
            verse = "8",
            authenticity = Authenticity.QURANIC,
            benefit = "دعاء الراسخين في العلم لطلب الثبات على الصراط المستقيم.",
            tags = "قرآن, هداية, ثبات, قلب"
        )

        add(
            category = "quran_duas",
            title = "دعاء طلب المغفرة والعفو",
            text = "رَبَّنَا إِنَّنَا آمَنَّا فَاغْفِرْ لَنَا ذُنُوبَنَا وَقِنَا عَذَابَ النَّارِ",
            repeat = 1,
            sourceType = SourceType.QURAN,
            sourceName = "القرآن الكريم",
            surah = "سورة آل عمران",
            verse = "16",
            authenticity = Authenticity.QURANIC,
            tags = "قرآن, مغفرة, ذنوب, إيمان"
        )

        add(
            category = "quran_duas",
            title = "دعاء شرح الصدر وتيسير الأمر",
            text = "رَبِّ اشْرَحْ لِي صَدْرِي ۝ وَيَسِّرْ لِي أَمْرِي ۝ وَاحْلُلْ عُقْدَةً مِّن لِّسَانِي ۝ يَفْقَهُوا قَوْلِي",
            repeat = 1,
            sourceType = SourceType.QURAN,
            sourceName = "القرآن الكريم",
            surah = "سورة طه",
            verse = "25-28",
            authenticity = Authenticity.QURANIC,
            benefit = "دعاء نبي الله موسى عليه السلام عند تكليفه بالرسالة.",
            tags = "قرآن, موسى, تيسير, فصاحة, انشراح"
        )

        add(
            category = "quran_duas",
            title = "دعاء بر الوالدين",
            text = "رَّبِّ ارْحَمْهُمَا كَمَا رَبَّيَانِي صَغِيرًا",
            repeat = 1,
            sourceType = SourceType.QURAN,
            sourceName = "القرآن الكريم",
            surah = "سورة الإسراء",
            verse = "24",
            authenticity = Authenticity.QURANIC,
            benefit = "أمر الله تعالى بالإحسان للوالدين والدعاء لهما بالرحمة الجزاء الأوفى.",
            tags = "قرآن, والدين, رحمة, بر"
        )

        add(
            category = "quran_duas",
            title = "دعاء صلاح الزوج والذرية",
            text = "رَبَّنَا هَبْ لَنَا مِنْ أَزْوَاجِنَا وَذُرِّيَّاتِنَا قُرَّةَ أَعْيُنٍ وَاجْعَلْنَا لِلْمُتَّقِينَ إِمَامًا",
            repeat = 1,
            sourceType = SourceType.QURAN,
            sourceName = "القرآن الكريم",
            surah = "سورة الفرقان",
            verse = "74",
            authenticity = Authenticity.QURANIC,
            benefit = "دعاء عباد الرحمن لصلاح الأسرة والذرية.",
            tags = "قرآن, زواج, أبناء, ذرية, صلاح"
        )

        // ==================== 11. أدعية الأنبياء ====================
        add(
            category = "prophets_duas",
            title = "دعاء يونس عليه السلام في بطن الحوت",
            text = "لَّا إِلَٰهَ إِلَّا أَنتَ سُبْحَانَكَ إِنِّي كُنتُ مِنَ الظَّالِمِينَ",
            repeat = 1,
            sourceType = SourceType.QURAN,
            sourceName = "القرآن الكريم وجامع الترمذي",
            surah = "سورة الأنبياء",
            verse = "87",
            hadithNumber = "3505",
            authenticity = Authenticity.QURANIC,
            benefit = "قال ﷺ: «دَعْوَةُ ذِي النُّونِ إِذْ دَعَا وَهُوَ فِي بَطْنِ الحُوتِ: لَا إِلَهَ إِلَّا أَنْتَ سُبْحَانَكَ إِنِّي كُنْتُ مِنَ الظَّالِمِينَ، فَإِنَّهُ لَمْ يَدْعُ بِهَا رَجُلٌ مُسْلِمٌ فِي شَيْءٍ قَطُّ إِلَّا اسْتَجَابَ اللَّهُ لَهُ».",
            tags = "أنبياء, يونس, تفريج الكرب, استجابة"
        )

        add(
            category = "prophets_duas",
            title = "دعاء أيوب عليه السلام عند الضر والمرض",
            text = "أَنِّي مَسَّنِيَ الضُّرُّ وَأَنتَ أَرْحَمُ الرَّاحِمِينَ",
            repeat = 1,
            sourceType = SourceType.QURAN,
            sourceName = "القرآن الكريم",
            surah = "سورة الأنبياء",
            verse = "83",
            authenticity = Authenticity.QURANIC,
            benefit = "دعاء الصبر والشفاء بعد ابتلاء المرض الطويل.",
            tags = "أنبياء, أيوب, مرض, شفاء, ضر"
        )

        add(
            category = "prophets_duas",
            title = "دعاء زكريا عليه السلام لطلب الذرية الطيبة",
            text = "رَبِّ هَبْ لِي مِن لَّدُنكَ ذُرِّيَّةً طَيِّبَةً ۖ إِنَّكَ سَمِيعُ الدُّعَاءِ",
            repeat = 1,
            sourceType = SourceType.QURAN,
            sourceName = "القرآن الكريم",
            surah = "سورة آل عمران",
            verse = "38",
            authenticity = Authenticity.QURANIC,
            benefit = "دعاء نبي الله زكريا فرُزق بيحيى عليهما السلام.",
            tags = "أنبياء, زكريا, ذرية, إنجاب"
        )

        // ==================== 12. الكرب والهم ====================
        add(
            category = "distress",
            title = "دعاء الكرب العظيم",
            text = "لَا إِلَهَ إِلَّا اللَّهُ العَظِيمُ الحَلِيمُ، لَا إِلَهَ إِلَّا اللَّهُ رَبُّ العَرْشِ العَظِيمِ، لَا إِلَهَ إِلَّا اللَّهُ رَبُّ السَّمَاوَاتِ وَرَبُّ الأَرْضِ وَرَبُّ العَرْشِ الكَرِيمِ",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "صحيح البخاري وصحيح مسلم",
            bookName = "كتاب الدعوات",
            chapterName = "باب الدعاء عند الكرب",
            hadithNumber = "6345",
            narrator = "عبد الله بن عباس رضي الله عنهما",
            authenticity = Authenticity.SAHIH,
            benefit = "كان رسول الله ﷺ يدعو به عند الكرب والشدائد العظيمة.",
            tags = "كرب, هم, حزن, شدة, فرج"
        )

        add(
            category = "distress",
            title = "دعاء تفريج الهم والحزن",
            text = "اللَّهُمَّ إِنِّي عَبْدُكَ، وَابْنُ عَبْدِكَ، وَابْنُ أَمَتِكَ، نَاصِيَتِي بِيَدِكَ، مَاضٍ فِيَّ حُكْمُكَ، عَدْلٌ فِيَّ قَضَاؤُكَ، أَسْأَلُكَ بِكُلِّ اسْمٍ هُوَ لَكَ، سَمَّيْتَ بِهِ نَفْسَكَ، أَوْ أَنْزَلْتَهُ فِي كِتَابِكَ، أَوْ عَلَّمْتَهُ أَحَدًا مِنْ خَلْقِكَ، أَوِ اسْتَأْثَرْتَ بِهِ فِي عِلْمِ الغَيْبِ عِنْدَكَ، أَنْ تَجْعَلَ القُرْآنَ رَبِيعَ قَلْبِي، وَنُورَ صَدْرِي، وَجَلَاءَ حُزْنِي، وَذَهَابَ هَمِّي",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "مسند الإمام أحمد وصحيح ابن حبان",
            hadithNumber = "3712",
            narrator = "عبد الله بن مسعود رضي الله عنه",
            authenticity = Authenticity.SAHIH,
            benefit = "ما أصاب أحدًا قط همٌّ ولا حزنٌ فقال هذا الدعاء إلا أذهب الله همّه وأبدله مكانه فرحًا.",
            tags = "هم, حزن, قرآن, تفريج"
        )

        add(
            category = "distress",
            title = "دعاء المكروب والمهموم",
            text = "اللَّهُمَّ رَحْمَتَكَ أَرْجُو، فَلَا تَكِلْنِي إِلَى نَفْسِي طَرْفَةَ عَيْنٍ، وَأَصْلِحْ لِي شَأْنِي كُلَّهُ، لَا إِلَهَ إِلَّا أَنْتَ",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "سنن أبي داود ومسند أحمد",
            bookName = "كتاب الأدب",
            chapterName = "ما يقول إذا أصبح",
            hadithNumber = "5090",
            narrator = "أبو بكرة نفيع بن الحارث رضي الله عنه",
            authenticity = Authenticity.HASAN,
            benefit = "قال ﷺ: «دَعَوَاتُ الْمَكْرُوبِ: اللَّهُمَّ رَحْمَتَكَ أَرْجُو...».",
            tags = "كرب, رحمة, فرج"
        )

        // ==================== 13. الرزق والدين ====================
        add(
            category = "provision",
            title = "دعاء قضاء الدين وتفريج الغم",
            text = "اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنَ الهَمِّ وَالحَزَنِ، وَالعَجْزِ وَالكَسَلِ، وَالجُبْنِ وَالبُخْلِ، وَضَلَعِ الدَّيْنِ، وَغَلَبَةِ الرِّجَالِ",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "صحيح البخاري",
            bookName = "كتاب الدعوات",
            chapterName = "باب الاستعاذة من الجبن والكسل",
            hadithNumber = "6369",
            narrator = "أنس بن مالك رضي الله عنه",
            authenticity = Authenticity.SAHIH,
            benefit = "دعاء نبوي جامع للسلامة من أسباب ضيق العيش والدين وقهر الرجال.",
            tags = "دين, رزق, هم, كسل, غلبة"
        )

        add(
            category = "provision",
            title = "دعاء الكفاية بالحلال عن الحرام",
            text = "اللَّهُمَّ اكْفِنِي بِحَلَالِكَ عَنْ حَرَامِكَ، وَأَغْنِنِي بِفَضْلِكَ عَمَّنْ سِوَاكَ",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "جامع الترمذي ومسند أحمد",
            bookName = "كتاب الدعوات",
            chapterName = "في دعاء قضاء الدين",
            hadithNumber = "3563",
            narrator = "علي بن أبي طالب رضي الله عنه",
            authenticity = Authenticity.HASAN,
            benefit = "قال علي رضي الله عنه لمكاتب: «ألا أعلمك كلمات علمنيهن رسول الله ﷺ لو كان عليك مثل جبل ثبير ديناً أداه الله عنك؟».",
            tags = "رزق, دين, غنى, حلال"
        )

        // ==================== 14. الاستخارة ====================
        add(
            category = "istikhara",
            title = "دعاء صلاة الاستخارة",
            text = "اللَّهُمَّ إِنِّي أَسْتَخِيرُكَ بِعِلْمِكَ، وَأَسْتَقْدِرُكَ بِقُدْرَتِكَ، وَأَسْأَلُكَ مِنْ فَضْلِكَ العَظِيمِ، فَإِنَّكَ تَقْدِرُ وَلَا أَقْدِرُ، وَتَعْلَمُ وَلَا أَعْلَمُ، وَأَنْتَ عَلَّامُ الغُيُوبِ، اللَّهُمَّ إِنْ كُنْتَ تَعْلَمُ أَنَّ هَذَا الأَمْرَ خَيْرٌ لِي فِي دِينِي وَمَعَاشِي وَعَاقِبَةِ أَمْرِي - أَوْ قَالَ: عَاجِلِ أَمْرِي وَآجِلِهِ - فَاقْدُرْهُ لِي وَيَسِّرْهُ لِي ثُمَّ بَارِكْ لِي فِيهِ، وَإِنْ كُنْتَ تَعْلَمُ أَنَّ هَذَا الأَمْرَ شَرٌّ لِي فِي دِينِي وَمَعَاشِي وَعَاقِبَةِ أَمْرِي فَاصْرِفْهُ عَنِّي وَاصْرِفْنِي عَنْهُ، وَاقْدُرْ لِيَ الخَيْرَ حَيْثُ كَانَ ثُمَّ أَرْضِنِي بِهِ",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "صحيح البخاري",
            bookName = "كتاب التهجد",
            chapterName = "باب ما جاء في التطوع مثنى مثنى وصلاة الاستخارة",
            hadithNumber = "1162",
            narrator = "جابر بن عبد الله رضي الله عنهما",
            authenticity = Authenticity.SAHIH,
            benefit = "كان رسول الله ﷺ يعلمنا الاستخارة في الأمور كلها كما يعلمنا السورة من القرآن.",
            tags = "استخارة, قرار, توفيق, خير"
        )

        // ==================== 15. الصلاة على النبي ﷺ ====================
        add(
            category = "friday",
            title = "الصلاة الإبراهيمية",
            text = "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ وَعَلَى آلِ مُحَمَّدٍ، كَمَا صَلَّيْتَ عَلَى إِبْرَاهِيمَ، وَعَلَى آلِ إِبْرَاهِيمَ، إِنَّكَ حَمِيدٌ مَجِيدٌ، اللَّهُمَّ بَارِكْ عَلَى مُحَمَّدٍ وَعَلَى آلِ مُحَمَّدٍ، كَمَا بَارَكْتَ عَلَى إِبْرَاهِيمَ، وَعَلَى آلِ إِبْرَاهِيمَ، إِنَّكَ حَمِيدٌ مَجِيدٌ",
            repeat = 10,
            sourceType = SourceType.HADITH,
            sourceName = "صحيح البخاري",
            bookName = "كتاب أحاديث الأنبياء",
            chapterName = "باب يزفون: النسلان في المشي",
            hadithNumber = "3370",
            narrator = "كعب بن عجرة رضي الله عنه",
            authenticity = Authenticity.SAHIH,
            benefit = "قال ﷺ: «مَنْ صَلَّى عَلَيَّ صَلَاةً صَلَّى اللَّهُ عَلَيْهِ بِهَا عَشْرًا».",
            tags = "جمعة, صلاة على النبي, أجر, بركة"
        )

        return list
    }
}
