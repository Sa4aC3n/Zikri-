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
        DhikrCategory("wake_up", "أذكار الاستيقاظ والليل", "استفتاح اليوم بالحمد ومن تعارّ بالليل", "alarm"),
        DhikrCategory("food", "أذكار الطعام والشراب", "التسمية والحمد ودعاء الضيف", "restaurant"),
        DhikrCategory("sneezing", "العطاس وتشميت العاطس", "حمد الله وتشميت المسلم ودعاؤه", "sentiment_satisfied"),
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
        DhikrCategory("friday", "أذكار يوم الجمعة", "الصلاة على النبي ﷺ وساعة الإجابة", "star"),
        DhikrCategory("jawami_duas", "جوامع الدعاء النبوي", "أدعية نبوية جامعة ومخرجة في الصحيحين والسنن", "auto_awesome", isPrimaryWird = true),
        DhikrCategory("praise_salawat", "الحمد والثناء ومفاتيح الدعاء", "آداب الدعاء والثناء والصلاة على النبي ﷺ", "favorite"),
        DhikrCategory("guidance_heart", "الهداية وصلاح القلب والإيمان", "الثبات على الدين وسؤال التقى والعفاف", "explore"),
        DhikrCategory("knowledge_goodness", "العلم النافع وحسن الخاتمة", "طلب العلم والبركة والفوز بالجنة", "menu_book"),
        DhikrCategory("arafah", "أدعية يوم عرفة", "خلوة مع الله ومختارات يوم عرفة", "flag"),
        DhikrCategory("laylat_alqadr", "ليلة القدر ورمضان وختم القرآن", "العفو والمناجاة في الليالي المباركة", "nights_stay"),
        DhikrCategory("deceased", "الدعاء للميت والجنائز", "الأدعية النبوية والمأثورة للمتوفى", "healing"),
        DhikrCategory("salaf_munajat", "المناجاة والمأثور والدعاء الجامع", "توسلات الأسماء الحسنى ومأثورات السلف", "star")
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

        add(
            category = "morning",
            title = "آية الكرسي",
            text = "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ ۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ ۚ لَّهُ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ ۗ مَن ذَا الَّذِي يَشْفَعُ عِندَهُ إِلَّا بِإِذْنِهِ ۚ يَعْلَمُ مَا بَيْنَ أَيْدِيهِمْ وَمَا خَلْفَهُمْ ۖ وَلَا يُحِيطُونَ بِشَيْءٍ مِّنْ عِلْمِهِ إِلَّا بِمَا شَاءَ ۚ وَسِعَ كُرْسِيُّهُ السَّمَاوَاتِ وَالْأَرْضَ ۖ وَلَا يَئُودُهُ حِفْظُهُمَا ۚ وَهُوَ الْعَلِيُّ الْعَظِيمُ",
            repeat = 1,
            sourceType = SourceType.QURAN,
            sourceName = "القرآن الكريم",
            bookName = null,
            chapterName = null,
            hadithNumber = null,
            narrator = null,
            authenticity = Authenticity.QURANIC,
            surah = "سورة البقرة",
            verse = "255",
            benefit = "من قالها حين يصبح أُجير من الجن حتى يمسي، ومن قالها حين يمسي أُجير منهم حتى يصبح.",
            explanation = null,
            tags = "صباح, حماية, آية الكرسي, تحصين"
        )

        add(
            category = "morning",
            title = "المعوذات (سورة الإخلاص، الفلق، الناس)",
            text = "﴿قُلْ هُوَ اللَّهُ أَحَدٌ...﴾، ﴿قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ...﴾، ﴿قُلْ أَعُوذُ بِرَبِّ النَّاسِ...﴾ (قراءة السور الثلاث كاملة)",
            repeat = 3,
            sourceType = SourceType.HADITH,
            sourceName = "سنن أبي داود وجامع الترمذي",
            bookName = "كتاب الأدب",
            chapterName = "ما يقول إذا أصبح",
            hadithNumber = "أبو داود (5082)، الترمذي (3575)",
            narrator = "عبد الله بن خبيب رضي الله عنه",
            authenticity = Authenticity.HASAN,
            surah = null,
            verse = null,
            benefit = "قال رسول الله ﷺ: «قل هو الله أحد، والمعوذتين، حين تمسي وحين تصبح ثلاث مرات، تكفيك من كل شيء».",
            explanation = null,
            tags = "صباح, المعوذات, الإخلاص, الفلق, الناس, حماية"
        )

        add(
            category = "morning",
            title = "أصبحنا وأصبح الملك لله",
            text = "أَصْبَحْنَا وَأَصْبَحَ الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ، رَبِّ أَسْأَلُكَ خَيْرَ مَا فِي هَذَا الْيَوْمِ وَخَيْرَ مَا بَعْدَهُ، وَأَعُوذُ بِكَ مِنْ شَرِّ مَا فِي هَذَا الْيَوْمِ وَشَرِّ مَا بَعْدَهُ، رَبِّ أَعُوذُ بِكَ مِنَ الْكَسَلِ وَسُوءِ الْكِبَرِ، رَبِّ أَعُوذُ بِكَ مِنْ عَذَابٍ فِي النَّارِ وَعَذَابٍ فِي الْقَبْرِ",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "صحيح مسلم",
            bookName = "كتاب الذكر والدعاء والتوبة والاستغفار",
            chapterName = "باب التعوذ من شر ما عمل ومن شر ما لم يعمل",
            hadithNumber = "2723",
            narrator = "عبد الله بن مسعود رضي الله عنه",
            authenticity = Authenticity.SAHIH,
            surah = null,
            verse = null,
            benefit = "سؤال الله خير اليوم والاستعاذة من شره والكسل وعذاب النار والقبر.",
            explanation = null,
            tags = "صباح, توحيد, استعاذة, حماية"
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
            surah = null,
            verse = null,
            benefit = "من قالها موقناً بها حين يصبح فمات من يومه دخل الجنة، ومن قالها موقناً بها حين يمسي فمات من ليلته دخل الجنة.",
            explanation = null,
            tags = "صباح, مساء, استغفار, توبة, سيد الاستغفار, جنة"
        )

        add(
            category = "morning",
            title = "أصبحنا على فطرة الإسلام",
            text = "أَصْبَحْنَا عَلَى فِطْرَةِ الْإِسْلَامِ، وَعَلَى كَلِمَةِ الْإِخْلَاصِ، وَعَلَى دِينِ نَبِيِّنَا مُحَمَّدٍ صَلَّى اللهُ عَلَيْهِ وَسَلَّمَ، وَعَلَى مِلَّةِ أَبِينَا إِبْرَاهِيمَ حَنِيفًا مُسْلِمًا وَمَا كَانَ مِنَ الْمُشْرِكِينَ",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "مسند الإمام أحمد وسنن الدارمي",
            bookName = null,
            chapterName = null,
            hadithNumber = "مسند أحمد (15360)، وصححه الألباني والنووي",
            narrator = "عبد الرحمن بن أبزى رضي الله عنه",
            authenticity = Authenticity.SAHIH,
            surah = null,
            verse = null,
            benefit = "تجديد التمسك بالفطرة والتوحيد والاتباع للنبي ﷺ والملة الحنيفية كل صباح.",
            explanation = null,
            tags = "صباح, فطرة, توحيد, اتباع"
        )

        add(
            category = "morning",
            title = "اللهم بك أصبحنا",
            text = "اللَّهُمَّ بِكَ أَصْبَحْنَا، وَبِكَ أَمْسَيْنَا، وَبِكَ نَحْيَا، وَبِكَ نَمُوتُ، وَإِلَيْكَ النُّشُورُ",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "سنن أبي داود وجامع الترمذي",
            bookName = "كتاب الأدب",
            chapterName = null,
            hadithNumber = "أبو داود (5068)، الترمذي (3391)",
            narrator = "أبو هريرة رضي الله عنه",
            authenticity = Authenticity.SAHIH,
            surah = null,
            verse = null,
            benefit = "تفويض الأمر لله تعالى وإعلان الافتقار إليه في الصباح والمساء والحياة والموت.",
            explanation = null,
            tags = "صباح, توكل, حمد"
        )

        add(
            category = "morning",
            title = "سؤال العفو والعافية والأمن من الروع",
            text = "اللَّهُمَّ إِنِّي أَسْأَلُكَ الْعَافِيَةَ فِي الدُّنْيَا وَالْآخِرَةِ، اللَّهُمَّ إِنِّي أَسْأَلُكَ الْعَفْوَ وَالْعَافِيَةَ فِي دِينِي وَدُنْيَايَ وَأَهْلِي وَمَالِي، اللَّهُمَّ اسْتُرْ عَوْرَاتِي وَآمِنْ رَوْعَاتِي، اللَّهُمَّ احْفَظْنِي مِنْ بَيْنِ يَدَيَّ، وَمِنْ خَلْفِي، وَعَنْ يَمِينِي، وَعَنْ شِمَالِي، وَمِنْ فَوْقِي، وَأَعُوذُ بِعَظَمَتِكَ أَنْ أُغْتَالَ مِنْ تَحْتِي",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "سنن أبي داود وسنن النسائي",
            bookName = "كتاب الأدب",
            chapterName = null,
            hadithNumber = "أبو داود (5074)، النسائي (5530)، صححه الألباني",
            narrator = "عبد الله بن عمر رضي الله عنهما",
            authenticity = Authenticity.SAHIH,
            surah = null,
            verse = null,
            benefit = "لم يكن رسول الله ﷺ يدع هؤلاء الكلمات حين يمسي وحين يصبح؛ حياطة كاملة للعبد من الجهات الست.",
            explanation = null,
            tags = "صباح, مساء, عافية, حفظ, أمان"
        )

        add(
            category = "morning",
            title = "اللهم عالم الغيب والشهادة",
            text = "اللَّهُمَّ عَالِمَ الْغَيْبِ وَالشَّهَادَةِ، فَاطِرَ السَّمَاوَاتِ وَالْأَرْضِ، رَبَّ كُلِّ شَيْءٍ وَمَلِيكَهُ، أَشْهَدُ أَنْ لَا إِلَهَ إِلَّا أَنْتَ، أَعُوذُ بِكَ مِنْ شَرِّ نَفْسِي، وَمِنْ شَرِّ الشَّيْطَانِ وَشِرْكِهِ، وَأَنْ أَقْتَرِفَ عَلَى نَفْسِي سُوءًا أَوْ أَجُرَّهُ إِلَى مُسْلِمٍ",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "جامع الترمذي وسنن أبي داود",
            bookName = null,
            chapterName = null,
            hadithNumber = "الترمذي (3392)، أبو داود (5067)، وصححه الترمذي والألباني",
            narrator = "أبو بكر الصديق رضي الله عنه",
            authenticity = Authenticity.SAHIH,
            surah = null,
            verse = null,
            benefit = "أوصى به النبي ﷺ أبا بكر الصديق أن يقوله إذا أصبح وإذا أمسى وإذا أخذ مضجعه.",
            explanation = null,
            tags = "صباح, مساء, استعاذة, حماية من الشيطان"
        )

        add(
            category = "morning",
            title = "بسم الله الذي لا يضر مع اسمه شيء",
            text = "بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ",
            repeat = 3,
            sourceType = SourceType.HADITH,
            sourceName = "سنن أبي داود وجامع الترمذي",
            bookName = "كتاب الأدب",
            chapterName = null,
            hadithNumber = "أبو داود (5088)، الترمذي (3388)، وصححه الألباني",
            narrator = "عثمان بن عفان رضي الله عنه",
            authenticity = Authenticity.SAHIH,
            surah = null,
            verse = null,
            benefit = "من قالها ثلاثاً إذا أصبح وثلاثاً إذا أمسى لم يضره شيء ولم تصبه فجأة بلاء.",
            explanation = null,
            tags = "صباح, مساء, وقاية, أمان, حفظ"
        )

        add(
            category = "morning",
            title = "الرضا بالله رباً وبالإسلام ديناً وبمحمد ﷺ نبياً",
            text = "رَضِيتُ بِاللَّهِ رَبًّا، وَبِالْإِسْلَامِ دِينًا، وَبِمُحَمَّدٍ صَلَّى اللهُ عَلَيْهِ وَسَلَّمَ نَبِيًّا",
            repeat = 3,
            sourceType = SourceType.HADITH,
            sourceName = "سنن أبي داود وجامع الترمذي ومسند أحمد",
            bookName = null,
            chapterName = null,
            hadithNumber = "أبو داود (5072)، الترمذي (3389)، وحسنه الألباني",
            narrator = "ثوبان رضي الله عنه",
            authenticity = Authenticity.HASAN,
            surah = null,
            verse = null,
            benefit = "من قالها حين يصبح وحين يمسي ثلاث مرات كان حقاً على الله أن يرضيه يوم القيامة.",
            explanation = null,
            tags = "صباح, مساء, رضا, إيمان, بشارة"
        )

        add(
            category = "morning",
            title = "يا حي يا قيوم برحمتك أستغيث",
            text = "يَا حَيُّ يَا قَيُّومُ بِرَحْمَتِكَ أَسْتَغِيثُ، أَصْلِحْ لِي شَأْنِي كُلَّهُ، وَلَا تَكِلْنِي إِلَى نَفْسِي طَرْفَةَ عَيْنٍ",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "السنن الكبرى للنسائي والمستدرك للحاكم",
            bookName = null,
            chapterName = null,
            hadithNumber = "النسائي (10405)، الحاكم (1/545)، حسنه الألباني في صحيح الترغيب (661)",
            narrator = "أنس بن مالك رضي الله عنه",
            authenticity = Authenticity.HASAN,
            surah = null,
            verse = null,
            benefit = "وصية النبي ﷺ لفاطمة رضي الله عنها أن تقوله كل صباح ومساء لصلاح الشأن كله.",
            explanation = null,
            tags = "صباح, مساء, استغاثة, توكل, تفويض"
        )

        add(
            category = "morning",
            title = "سبحان الله وبحمده (100 مرة)",
            text = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ",
            repeat = 100,
            sourceType = SourceType.HADITH,
            sourceName = "صحيح مسلم",
            bookName = "كتاب الذكر والدعاء والتوبة والاستغفار",
            chapterName = "باب فضل التهليل والتسبيح والدعاء",
            hadithNumber = "2692",
            narrator = "أبو هريرة رضي الله عنه",
            authenticity = Authenticity.SAHIH,
            surah = null,
            verse = null,
            benefit = "من قال حين يصبح وحين يمسي: سبحان الله وبحمده، مائة مرة، لم يأت أحد يوم القيامة بأفضل مما جاء به، إلا أحد قال مثل ما قال أو زاد عليه.",
            explanation = null,
            tags = "صباح, مساء, تسبيح, أجر عظيم, مغفرة"
        )

        add(
            category = "morning",
            title = "لا إله إلا الله وحده لا شريك له (100 مرة)",
            text = "لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ، وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ",
            repeat = 100,
            sourceType = SourceType.HADITH,
            sourceName = "صحيح البخاري وصحيح مسلم",
            bookName = "كتاب بدء الخلق / كتاب الذكر",
            chapterName = null,
            hadithNumber = "البخاري (3293)، مسلم (2691)",
            narrator = "أبو هريرة رضي الله عنه",
            authenticity = Authenticity.SAHIH,
            surah = null,
            verse = null,
            benefit = "كانت له عدل عشر رقاب، وكتبت له مائة حسنة، ومحيت عنه مائة سيئة، وكانت له حرزاً من الشيطان يومه ذلك حتى يمسي.",
            explanation = null,
            tags = "صباح, توحيد, حرز, عتق, مائة حسنة"
        )

        add(
            category = "morning",
            title = "سبحان الله وبحمده عدد خلقه",
            text = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، عَدَدَ خَلْقِهِ، وَرِضَا نَفْسِهِ، وَزِنَةَ عَرْشِهِ، وَمِدَادَ كَلِمَاتِهِ",
            repeat = 3,
            sourceType = SourceType.HADITH,
            sourceName = "صحيح مسلم",
            bookName = "كتاب الذكر والدعاء",
            chapterName = null,
            hadithNumber = "2726",
            narrator = "جويرية أم المؤمنين رضي الله عنها",
            authenticity = Authenticity.SAHIH,
            surah = null,
            verse = null,
            benefit = "قال النبي ﷺ لجويرية: «لقد قلت بعدك أربع كلمات ثلاث مرات، لو وزنت بما قلت منذ اليوم لوزنتهن».",
            explanation = null,
            tags = "صباح, تسبيح مضاعف, أجر عظيم"
        )

        add(
            category = "evening",
            title = "آية الكرسي في المساء",
            text = "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ ۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ ۚ لَّهُ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ ۗ مَن ذَا الَّذِي يَشْفَعُ عِندَهُ إِلَّا بِإِذْنِهِ ۚ يَعْلَمُ مَا بَيْنَ أَيْدِيهِمْ وَمَا خَلْفَهُمْ ۖ وَلَا يُحِيطُونَ بِشَيْءٍ مِّنْ عِلْمِهِ إِلَّا بِمَا شَاءَ ۚ وَسِعَ كُرْسِيُّهُ السَّمَاوَاتِ وَالْأَرْضَ ۖ وَلَا يَئُودُهُ حِفْظُهُمَا ۚ وَهُوَ الْعَلِيُّ الْعَظِيمُ",
            repeat = 1,
            sourceType = SourceType.QURAN,
            sourceName = "القرآن الكريم",
            bookName = null,
            chapterName = null,
            hadithNumber = null,
            narrator = null,
            authenticity = Authenticity.QURANIC,
            surah = "سورة البقرة",
            verse = "255",
            benefit = "من قالها حين يمسي أُجير من الشياطين حتى يصبح.",
            explanation = null,
            tags = "مساء, حماية, آية الكرسي, تحصين"
        )

        add(
            category = "evening",
            title = "المعوذات في المساء",
            text = "﴿قُلْ هُوَ اللَّهُ أَحَدٌ...﴾، ﴿قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ...﴾، ﴿قُلْ أَعُوذُ بِرَبِّ النَّاسِ...﴾ (قراءة السور الثلاث كاملة)",
            repeat = 3,
            sourceType = SourceType.HADITH,
            sourceName = "سنن أبي داود وجامع الترمذي",
            bookName = null,
            chapterName = null,
            hadithNumber = "أبو داود (5082)، الترمذي (3575)",
            narrator = "عبد الله بن خبيب رضي الله عنه",
            authenticity = Authenticity.HASAN,
            surah = null,
            verse = null,
            benefit = "تكفيك من كل شيء حين تمسي وحين تصبح.",
            explanation = null,
            tags = "مساء, المعوذات, الإخلاص, الفلق, الناس, حماية"
        )

        add(
            category = "evening",
            title = "أمسينا وأمسى الملك لله",
            text = "أَمْسَيْنَا وَأَمْسَى الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ، رَبِّ أَسْأَلُكَ خَيْرَ مَا فِي هَذِهِ اللَّيْلَةِ وَخَيْرَ مَا بَعْدَهَا، وَأَعُوذُ بِكَ مِنْ شَرِّ مَا فِي هَذِهِ اللَّيْلَةِ وَشَرِّ مَا بَعْدَهَا، رَبِّ أَعُوذُ بِكَ مِنَ الْكَسَلِ وَسُوءِ الْكِبَرِ، رَبِّ أَعُوذُ بِكَ مِنْ عَذَابٍ فِي النَّارِ وَعَذَابٍ فِي الْقَبْرِ",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "صحيح مسلم",
            bookName = "كتاب الذكر والدعاء",
            chapterName = null,
            hadithNumber = "2723",
            narrator = "عبد الله بن مسعود رضي الله عنه",
            authenticity = Authenticity.SAHIH,
            surah = null,
            verse = null,
            benefit = "سؤال الله خير الليلة والاستعاذة من شرها والكسل وعذاب النار والقبر.",
            explanation = null,
            tags = "مساء, توحيد, استعاذة, حماية"
        )

        add(
            category = "evening",
            title = "سيد الاستغفار في المساء",
            text = "اللَّهُمَّ أَنْتَ رَبِّي لَا إِلَهَ إِلَّا أَنْتَ، خَلَقْتَنِي وَأَنَا عَبْدُكَ، وَأَنَا عَلَى عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ، أَعُوذُ بِكَ مِنْ شَرِّ مَا صَنَعْتُ، أَبُوءُ لَكَ بِنِعْمَتِكَ عَلَيَّ، وَأَبُوءُ لَكَ بِذَنْبِي فَاغْفِرْ لِي فَإِنَّهُ لَا يَغْفِرُ الذُّنُوبَ إِلَّا أَنْتَ",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "صحيح البخاري",
            bookName = "كتاب الدعوات",
            chapterName = null,
            hadithNumber = "6306",
            narrator = "شداد بن أوس رضي الله عنه",
            authenticity = Authenticity.SAHIH,
            surah = null,
            verse = null,
            benefit = "من قالها موقناً بها حين يمسي فمات من ليلته دخل الجنة.",
            explanation = null,
            tags = "مساء, استغفار, سيد الاستغفار, جنة"
        )

        add(
            category = "evening",
            title = "اللهم بك أمسينا",
            text = "اللَّهُمَّ بِكَ أَمْسَيْنَا، وَبِكَ أَصْبَحْنَا، وَبِكَ نَحْيَا، وَبِكَ نَمُوتُ، وَإِلَيْكَ الْمَصِيرُ",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "سنن أبي داود وجامع الترمذي",
            bookName = null,
            chapterName = null,
            hadithNumber = "أبو داود (5068)، الترمذي (3391)",
            narrator = "أبو هريرة رضي الله عنه",
            authenticity = Authenticity.SAHIH,
            surah = null,
            verse = null,
            benefit = "إعلان التوكل والافتقار لله تعالى في المساء وإليه المصير.",
            explanation = null,
            tags = "مساء, توكل, حمد"
        )

        add(
            category = "evening",
            title = "الاستعاذة بكلمات الله التامات من شر ما خلق",
            text = "أَعُوذُ بِكَلِمَاتِ اللَّهِ التَّامَّاتِ مِنْ شَرِّ مَا خَلَقَ",
            repeat = 3,
            sourceType = SourceType.HADITH,
            sourceName = "صحيح مسلم",
            bookName = "كتاب الذكر والدعاء",
            chapterName = null,
            hadithNumber = "2709",
            narrator = "أبو هريرة رضي الله عنه",
            authenticity = Authenticity.SAHIH,
            surah = null,
            verse = null,
            benefit = "من قالها حين يمسي ثلاث مرات لم تضره حُمة (لدغة عقرب أو سم) تلك الليلة.",
            explanation = null,
            tags = "مساء, حماية, تحصين, استعاذة"
        )

        add(
            category = "evening",
            title = "بسم الله الذي لا يضر مع اسمه شيء في المساء",
            text = "بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ",
            repeat = 3,
            sourceType = SourceType.HADITH,
            sourceName = "سنن أبي داود وجامع الترمذي",
            bookName = null,
            chapterName = null,
            hadithNumber = "أبو داود (5088)، الترمذي (3388)",
            narrator = "عثمان بن عفان رضي الله عنه",
            authenticity = Authenticity.SAHIH,
            surah = null,
            verse = null,
            benefit = "لم تصبه فجأة بلاء حتى يصبح.",
            explanation = null,
            tags = "مساء, وقاية, أمان, حفظ"
        )

        add(
            category = "evening",
            title = "الرضا بالله رباً في المساء",
            text = "رَضِيتُ بِاللَّهِ رَبًّا، وَبِالْإِسْلَامِ دِينًا، وَبِمُحَمَّدٍ صَلَّى اللهُ عَلَيْهِ وَسَلَّمَ نَبِيًّا",
            repeat = 3,
            sourceType = SourceType.HADITH,
            sourceName = "سنن أبي داود وجامع الترمذي",
            bookName = null,
            chapterName = null,
            hadithNumber = "أبو داود (5072)، الترمذي (3389)",
            narrator = "ثوبان رضي الله عنه",
            authenticity = Authenticity.HASAN,
            surah = null,
            verse = null,
            benefit = "كان حقاً على الله أن يرضيه يوم القيامة.",
            explanation = null,
            tags = "مساء, رضا, إيمان, بشارة"
        )

        add(
            category = "evening",
            title = "أمسينا على فطرة الإسلام",
            text = "أَمْسَيْنَا عَلَى فِطْرَةِ الْإِسْلَامِ، وَعَلَى كَلِمَةِ الْإِخْلَاصِ، وَعَلَى دِينِ نَبِيِّنَا مُحَمَّدٍ صَلَّى اللهُ عَلَيْهِ وَسَلَّمَ، وَعَلَى مِلَّةِ أَبِينَا إِبْرَاهِيمَ حَنِيفًا مُسْلِمًا وَمَا كَانَ مِنَ الْمُشْرِكِينَ",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "مسند الإمام أحمد",
            bookName = null,
            chapterName = null,
            hadithNumber = "15360، وصححه الألباني",
            narrator = "عبد الرحمن بن أبزى رضي الله عنه",
            authenticity = Authenticity.SAHIH,
            surah = null,
            verse = null,
            benefit = "المداومة على التوحيد والشكر على نعمة الإسلام كل مساء.",
            explanation = null,
            tags = "مساء, فطرة, توحيد"
        )

        add(
            category = "sleep",
            title = "آية الكرسي قبل النوم",
            text = "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ ۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ ۚ لَّهُ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ ۗ مَن ذَا الَّذِي يَشْفَعُ عِندَهُ إِلَّا بِإِذْنِهِ ۚ يَعْلَمُ مَا بَيْنَ أَيْدِيهِمْ وَمَا خَلْفَهُمْ ۖ وَلَا يُحِيطُونَ بِشَيْءٍ مِّنْ عِلْمِهِ إِلَّا بِمَا شَاءَ ۚ وَسِعَ كُرْسِيُّهُ السَّمَاوَاتِ وَالْأَرْضَ ۖ وَلَا يَئُودُهُ حِفْظُهُمَا ۚ وَهُوَ الْعَلِيُّ الْعَظِيمُ",
            repeat = 1,
            sourceType = SourceType.QURAN,
            sourceName = "صحيح البخاري والقرآن الكريم",
            bookName = "كتاب الوكالة / فضائل القرآن",
            chapterName = null,
            hadithNumber = "2311",
            narrator = "أبو هريرة رضي الله عنه",
            authenticity = Authenticity.QURANIC,
            surah = "سورة البقرة",
            verse = "255",
            benefit = "إذا أويت إلى فراشك فاقرأ آية الكرسي، لن يزال عليك من الله حافظ، ولا يقربك شيطان حتى تصبح.",
            explanation = null,
            tags = "نوم, آية الكرسي, حماية, حفظ"
        )

        add(
            category = "sleep",
            title = "آخر آيتين من سورة البقرة",
            text = "﴿آمَنَ الرَّسُولُ بِمَا أُنزِلَ إِلَيْهِ مِن رَّبِّهِ وَالْمُؤْمِنُونَ ۚ كُلٌّ آمَنَ بِاللَّهِ وَمَلَائِكَتِهِ وَكُتُبِهِ وَرُسُلِهِ لَا نُفَرِّقُ بَيْنَ أَحَدٍ مِّن رُّسُلِهِ ۚ وَقَالُوا سَمِعْنَا وَأَطَعْنَا ۖ غُفْرَانَكَ رَبَّنَا وَإِلَيْكَ الْمَصِيرُ * لَا يُكَلِّفُ اللَّهُ نَفْسًا إِلَّا وُسْعَهَا ۚ لَهَا مَا كَسَبَتْ وَعَلَيْهَا مَا اكْتَسَبَتْ ۗ رَبَّنَا لَا تُؤَاخِذْنَا إِن نَّسِينَا أَوْ أَخْطَأْنَا ۚ رَبَّنَا وَلَا تَحْمِلْ عَلَيْنَا إِصْرًا كَمَا حَمَلْتَهُ عَلَى الَّذِينَ مِن قَبْلِنَا ۚ رَبَّنَا وَلَا تُحَمِّلْنَا مَا لَا طَاقَةَ لَنَا بِهِ ۖ وَاعْفُ عَنَّا وَاغْفِرْ لَنَا وَارْحَمْنَا ۚ أَنتَ مَوْلَانَا فَانصُرْنَا عَلَى الْقَوْمِ الْكَافِرِينَ﴾",
            repeat = 1,
            sourceType = SourceType.QURAN,
            sourceName = "صحيح البخاري وصحيح مسلم والقرآن الكريم",
            bookName = "كتاب فضائل القرآن / كتاب صلاة المسافرين",
            chapterName = null,
            hadithNumber = "البخاري (5009)، مسلم (808)",
            narrator = "أبو مسعود البدري رضي الله عنه",
            authenticity = Authenticity.QURANIC,
            surah = "سورة البقرة",
            verse = "285-286",
            benefit = "قال رسول الله ﷺ: «من قرأ بالآيتين من آخر سورة البقرة في ليلة كفتاه».",
            explanation = null,
            tags = "نوم, سورة البقرة, كفاية, حفظ"
        )

        add(
            category = "sleep",
            title = "النفث بالمعوذات والمسح على الجسد",
            text = "يجمع كفيه ثم ينفث فيهما فيقرأ: ﴿قُلْ هُوَ اللَّهُ أَحَدٌ﴾ و﴿قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ﴾ و﴿قُلْ أَعُوذُ بِرَبِّ النَّاسِ﴾، ثم يمسح بهما ما استطاع من جسده، يبدأ بهما على رأسه ووجهه وما أقبل من جسده (يفعل ذلك ثلاث مرات)",
            repeat = 3,
            sourceType = SourceType.HADITH,
            sourceName = "صحيح البخاري وصحيح مسلم",
            bookName = null,
            chapterName = null,
            hadithNumber = "البخاري (5017)، مسلم (2192)",
            narrator = "عائشة أم المؤمنين رضي الله عنها",
            authenticity = Authenticity.SAHIH,
            surah = null,
            verse = null,
            benefit = "كان النبي ﷺ إذا أوى إلى فراشه كل ليلة فعل ذلك لحفظ بدنه وروحه.",
            explanation = null,
            tags = "نوم, معوذات, رقية, سنة نبوية"
        )

        add(
            category = "sleep",
            title = "باسمك ربي وضعت جنبي وبك أرفعه",
            text = "بِاسْمِكَ رَبِّي وَضَعْتُ جَنْبِي وَبِكَ أَرْفَعُهُ، إِنْ أَمْسَكْتَ نَفْسِي فَارْحَمْهَا، وَإِنْ أَرْسَلْتَهَا فَاحْفَظْهَا بِمَا تَحْفَظُ بِهِ عِبَادَكَ الصَّالِحِينَ",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "صحيح البخاري وصحيح مسلم",
            bookName = null,
            chapterName = null,
            hadithNumber = "البخاري (6320)، مسلم (2714)",
            narrator = "أبو هريرة رضي الله عنه",
            authenticity = Authenticity.SAHIH,
            surah = null,
            verse = null,
            benefit = "دعاء الاستسلام لحفظ الله عند النوم وسؤال الرحمة للروح.",
            explanation = null,
            tags = "نوم, توكل, حفظ النفس"
        )

        add(
            category = "sleep",
            title = "اللهم أسلمت نفسي إليك (دعاء الفطرة)",
            text = "اللَّهُمَّ أَسْلَمْتُ نَفْسِي إِلَيْكَ، وَفَوَّضْتُ أَمْرِي إِلَيْكَ، وَوَجَّهْتُ وَجْهِي إِلَيْكَ، وَأَلْجَأْتُ ظَهْرِي إِلَيْكَ، رَغْبَةً وَرَهْبَةً إِلَيْكَ، لَا مَلْجَأَ وَلَا مَنْجَا مِنْكَ إِلَّا إِلَيْكَ، آمَنْتُ بِكِتَابِكَ الَّذِي أَنْزَلْتَ، وَبِنَبِيِّكَ الَّذِي أَرْسَلْتَ",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "صحيح البخاري وصحيح مسلم",
            bookName = null,
            chapterName = null,
            hadithNumber = "البخاري (247)، مسلم (2710)",
            narrator = "البراء بن عازب رضي الله عنه",
            authenticity = Authenticity.SAHIH,
            surah = null,
            verse = null,
            benefit = "قال النبي ﷺ: «إذا أخذت مضجعك فتوضأ وضوءك للصلاة، ثم اضطجع على شقك الأيمن وقل هذا، فإن متَّ من ليلتك متَّ على الفطرة».",
            explanation = null,
            tags = "نوم, فطرة, توكل, خاتمة حسنة"
        )

        add(
            category = "sleep",
            title = "التسبيح والتحميد والتكبير عند النوم (وصية علي وفاطمة)",
            text = "سُبْحَانَ اللَّهِ (33 مرة)، وَالْحَمْدُ لِلَّهِ (33 مرة)، وَاللَّهُ أَكْبَرُ (34 مرة)",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "صحيح البخاري وصحيح مسلم",
            bookName = null,
            chapterName = null,
            hadithNumber = "البخاري (3705)، مسلم (2727)",
            narrator = "علي بن أبي طالب رضي الله عنه",
            authenticity = Authenticity.SAHIH,
            surah = null,
            verse = null,
            benefit = "علمها النبي ﷺ لعلي وفاطمة رضي الله عنهما وقال: «هو خير لكما من خادم» تعطي قوة ونشاطاً للبدن.",
            explanation = null,
            tags = "نوم, تسبيح, قوة, راحة"
        )

        add(
            category = "sleep",
            title = "اللهم قني عذابك يوم تبعث عبادك",
            text = "اللَّهُمَّ قِنِي عَذَابَكَ يَوْمَ تَبْعَثُ عِبَادَكَ",
            repeat = 3,
            sourceType = SourceType.HADITH,
            sourceName = "سنن أبي داود وجامع الترمذي",
            bookName = null,
            chapterName = null,
            hadithNumber = "أبو داود (5045)، الترمذي (3398)، وصححه الألباني",
            narrator = "حذيفة بن اليمان والبراء بن عازب رضي الله عنهما",
            authenticity = Authenticity.SAHIH,
            surah = null,
            verse = null,
            benefit = "كان رسول الله ﷺ إذا أراد أن يرقد وضع يده اليمنى تحت خده ثم قال ذلك ثلاث مرات.",
            explanation = null,
            tags = "نوم, نجاة, وقاية من العذاب"
        )

        add(
            category = "wake_up",
            title = "الحمد لله الذي أحيانا بعد ما أماتنا",
            text = "الْحَمْدُ لِلَّهِ الَّذِي أَحْيَانَا بَعْدَ مَا أَمَاتَنَا وَإِلَيْهِ النُّشُورُ",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "صحيح البخاري وصحيح مسلم",
            bookName = "كتاب الدعوات",
            chapterName = null,
            hadithNumber = "البخاري (6312)، مسلم (2711)",
            narrator = "حذيفة بن اليمان وأبو ذر رضي الله عنهما",
            authenticity = Authenticity.SAHIH,
            surah = null,
            verse = null,
            benefit = "شكر الله على نعمة الحياة واليقظة وتذكر البعث والنشور.",
            explanation = null,
            tags = "استيقاظ, شكر, بعث"
        )

        add(
            category = "wake_up",
            title = "ذكر وفضل من تَعَارَّ (استيقظ) من الليل",
            text = "لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ، وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ، الْحَمْدُ لِلَّهِ، وَسُبْحَانَ اللَّهِ، وَلَا إِلَهَ إِلَّا اللَّهُ، وَاللَّهُ أَكْبَرُ، وَلَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ، ثم يقول: «اللَّهُمَّ اغْفِرْ لِي» أو يدعو بما شاء فيستجاب له، فإن توضأ وصلى قبلت صلاته",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "صحيح البخاري",
            bookName = "كتاب التهجد",
            chapterName = "باب فضل من تعار من الليل فصلى",
            hadithNumber = "1154",
            narrator = "عبادة بن الصامت رضي الله عنه",
            authenticity = Authenticity.SAHIH,
            surah = null,
            verse = null,
            benefit = "من تعارّ (استيقظ وانتبه) من الليل فقال هذا الذكر ثم قال: اللهم اغفر لي، أو دعا استجيب له، فإن توضأ وصلى قُبلت صلاته.",
            explanation = null,
            tags = "ليل, استيقاظ, استجابة الدعاء, مغفرة, قيام الليل"
        )

        add(
            category = "wake_up",
            title = "الحمد لله الذي عافاني في جسدي",
            text = "الْحَمْدُ لِلَّهِ الَّذِي عَافَانِي فِي جَسَدِي، وَرَدَّ عَلَيَّ رُوحِي، وَأَذِنَ لِي بِذِكْرِهِ",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "جامع الترمذي",
            bookName = "كتاب الدعوات",
            chapterName = null,
            hadithNumber = "3401، وحسنه الألباني",
            narrator = "أبو هريرة رضي الله عنه",
            authenticity = Authenticity.HASAN,
            surah = null,
            verse = null,
            benefit = "شكر الله تعالى على العافية ورد الروح والتوفيق لذكره.",
            explanation = null,
            tags = "استيقاظ, عافية, شكر, حمد"
        )

        add(
            category = "food",
            title = "التسمية قبل الأكل والأكل باليمين",
            text = "بِسْمِ اللَّهِ (وإن قال: بسم الله الرحمن الرحيم فحسن)",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "صحيح البخاري وصحيح مسلم",
            bookName = "كتاب الأطعمة / كتاب الأشربة",
            chapterName = null,
            hadithNumber = "البخاري (5376)، مسلم (2022)",
            narrator = "عمر بن أبي سلمة رضي الله عنه",
            authenticity = Authenticity.SAHIH,
            surah = null,
            verse = null,
            benefit = "قال رسول الله ﷺ: «يا غلام، سم الله، وكل بيمينك، وكل مما يليك». والتسمية تمنع الشيطان من مشاركة الإنسان في طعامه.",
            explanation = null,
            tags = "طعام, تسمية, بركة, أدب"
        )

        add(
            category = "food",
            title = "إذا نسي التسمية في أول الطعام",
            text = "بِسْمِ اللَّهِ فِي أَوَّلِهِ وَآخِرِهِ (أو: بِسْمِ اللَّهِ أَوَّلَهُ وَآخِرَهُ)",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "سنن أبي داود وجامع الترمذي",
            bookName = "كتاب الأطعمة",
            chapterName = null,
            hadithNumber = "أبو داود (3767)، الترمذي (1858)، وصححه الألباني",
            narrator = "عائشة أم المؤمنين رضي الله عنها",
            authenticity = Authenticity.SAHIH,
            surah = null,
            verse = null,
            benefit = "إذا نسي أحدكم أن يذكر الله في أول طعامه فليقل هذا، فيسترد بركة طعامه ويطرد الشيطان.",
            explanation = null,
            tags = "طعام, نسيان التسمية, بركة"
        )

        add(
            category = "food",
            title = "الحمد بعد الفراغ من الطعام ومغفرة ما تقدم من الذنب",
            text = "الْحَمْدُ لِلَّهِ الَّذِي أَطْعَمَنِي هَذَا وَرَزَقَنِيهِ مِنْ غَيْرِ حَوْلٍ مِنِّي وَلَا قُوَّةٍ",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "سنن أبي داود وجامع الترمذي وسنن ابن ماجه",
            bookName = null,
            chapterName = null,
            hadithNumber = "أبو داود (4023)، الترمذي (3458)، وحسنه الألباني",
            narrator = "معاذ بن أنس رضي الله عنه",
            authenticity = Authenticity.HASAN,
            surah = null,
            verse = null,
            benefit = "من أكل طعاماً فقال هذا غُفر له ما تقدم من ذنبه.",
            explanation = null,
            tags = "طعام, حمد, مغفرة الذنوب, شكر"
        )

        add(
            category = "food",
            title = "الحمد لله حمداً كثيراً طيباً مباركاً فيه",
            text = "الْحَمْدُ لِلَّهِ حَمْدًا كَثِيرًا طَيِّبًا مُبَارَكًا فِيهِ، غَيْرَ مَكْفِيٍّ وَلَا مُوَدَّعٍ وَلَا مُسْتَغْنًى عَنْهُ رَبَّنَا",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "صحيح البخاري",
            bookName = "كتاب الأطعمة",
            chapterName = null,
            hadithNumber = "5458",
            narrator = "أبو أمامة الباهلي رضي الله عنه",
            authenticity = Authenticity.SAHIH,
            surah = null,
            verse = null,
            benefit = "كان النبي ﷺ إذا رفع مائدته وفرغ من طعامه قال هذا الثناء العظيم لله عز وجل.",
            explanation = null,
            tags = "طعام, ثناء, حمد عظيم"
        )

        add(
            category = "food",
            title = "دعاء الضيف لأهل الطعام",
            text = "اللَّهُمَّ بَارِكْ لَهُمْ فِي مَا رَزَقْتَهُمْ، وَاغْفِرْ لَهُمْ وَارْحَمْهُمْ",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "صحيح مسلم",
            bookName = "كتاب الأشربة",
            chapterName = null,
            hadithNumber = "2042",
            narrator = "عبد الله بن بسر رضي الله عنه",
            authenticity = Authenticity.SAHIH,
            surah = null,
            verse = null,
            benefit = "سنة النبي ﷺ إذا أكل عند قوم أن يدعو لهم بالبركة والمغفرة والرحمة.",
            explanation = null,
            tags = "طعام, ضيافة, بركة, دعاء لأهل البيت"
        )

        add(
            category = "food",
            title = "دعاء إفطار الصائم",
            text = "ذَهَبَ الظَّمَأُ، وَابْتَلَّتِ الْعُرُوقُ، وَثَبَتَ الْأَجْرُ إِنْ شَاءَ اللَّهُ",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "سنن أبي داود والسنن الكبرى للنسائي",
            bookName = null,
            chapterName = null,
            hadithNumber = "أبو داود (2357)، وحسنه الألباني والدارقطني",
            narrator = "عبد الله بن عمر رضي الله عنهما",
            authenticity = Authenticity.HASAN,
            surah = null,
            verse = null,
            benefit = "كان النبي ﷺ إذا أفطر قال هذا الدعاء المبارك استبشاراً بالأجر والشكر على إتمام الصيام.",
            explanation = null,
            tags = "صيام, إفطار, طعام, أجر وثواب"
        )

        add(
            category = "sneezing",
            title = "حمد العاطس لربه عند العطاس",
            text = "الْحَمْدُ لِلَّهِ (أو: الْحَمْدُ لِلَّهِ عَلَى كُلِّ حَالٍ)",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "صحيح البخاري",
            bookName = "كتاب الأدب",
            chapterName = "باب ما يستحب للعاطس",
            hadithNumber = "6224",
            narrator = "أبو هريرة رضي الله عنه",
            authenticity = Authenticity.SAHIH,
            surah = null,
            verse = null,
            benefit = "قال رسول الله ﷺ: «إن الله يحب العطاس ويكره التثاؤب، فإذا عطس أحدكم وحمد الله كان حقاً على كل مسلم سمعه أن يشمته».",
            explanation = null,
            tags = "عطاس, حمد, سنة"
        )

        add(
            category = "sneezing",
            title = "تشميت السامع للعاطس",
            text = "يَرْحَمُكَ اللَّهُ",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "صحيح البخاري",
            bookName = "كتاب الأدب",
            chapterName = "باب تشميت العاطس إذا حمد الله",
            hadithNumber = "6224",
            narrator = "أبو هريرة رضي الله عنه",
            authenticity = Authenticity.SAHIH,
            surah = null,
            verse = null,
            benefit = "حق المسلم على أخيه المسلم إذا عطس فحمد الله أن يقول له: يرحمك الله.",
            explanation = null,
            tags = "عطاس, تشميت, رحمة, أخوة إسلامية"
        )

        add(
            category = "sneezing",
            title = "جواب العاطس للمشمت",
            text = "يَهْدِيكُمُ اللَّهُ وَيُصْلِحُ بَالَكُمْ",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "صحيح البخاري",
            bookName = "كتاب الأدب",
            chapterName = "باب إذا عطس كيف يشمّت",
            hadithNumber = "6224",
            narrator = "أبو هريرة رضي الله عنه",
            authenticity = Authenticity.SAHIH,
            surah = null,
            verse = null,
            benefit = "دعاء جامع بالهداية وصلاح الشأن والحال لمن دعا لك بالرحمة.",
            explanation = null,
            tags = "عطاس, هداية, صلاح البال"
        )

        add(
            category = "restroom",
            title = "الاستعاذة عند دخول الخلاء",
            text = "بِسْمِ اللَّهِ، اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنَ الْخُبُثِ وَالْخَبَائِثِ",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "صحيح البخاري وصحيح مسلم وجامع الترمذي",
            bookName = "كتاب الوضوء / كتاب الطهارة",
            chapterName = null,
            hadithNumber = "البخاري (142)، مسلم (375)، والترمذي (606)",
            narrator = "أنس بن مالك وعلي بن أبي طالب رضي الله عنهما",
            authenticity = Authenticity.SAHIH,
            surah = null,
            verse = null,
            benefit = "التسمية ستر لعورات بني آدم من أعين الجن، والاستعاذة حماية من ذكور الشياطين وإناثهم.",
            explanation = null,
            tags = "خلاء, حمام, استعاذة, حماية من الشياطين"
        )

        add(
            category = "restroom",
            title = "دعاء الخروج من الخلاء",
            text = "غُفْرَانَكَ",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "سنن أبي داود وجامع الترمذي وسنن ابن ماجه",
            bookName = null,
            chapterName = null,
            hadithNumber = "أبو داود (30)، الترمذي (7)، وابن ماجه (300)، وصححه الألباني والنووي",
            narrator = "عائشة أم المؤمنين رضي الله عنها",
            authenticity = Authenticity.SAHIH,
            surah = null,
            verse = null,
            benefit = "طلب المغفرة لتقصير العبد عن شكر نعمة خروج الأذى وتيسير العافية.",
            explanation = null,
            tags = "خلاء, مغفرة, شكر النعمة"
        )

        add(
            category = "home",
            title = "دعاء الخروج من المنزل (الكفاية والوقاية)",
            text = "بِسْمِ اللَّهِ، تَوَكَّلْتُ عَلَى اللَّهِ، لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "سنن أبي داود وجامع الترمذي",
            bookName = "كتاب الأدب",
            chapterName = null,
            hadithNumber = "أبو داود (5095)، الترمذي (3426)، وصححه",
            narrator = "أنس بن مالك رضي الله عنه",
            authenticity = Authenticity.SAHIH,
            surah = null,
            verse = null,
            benefit = "يقال له حينئذ: هُديت، وكُفيت، ووُقيت، وتنحى عنه الشيطان، فيقول شيطان لآخر: كيف لك برجل قد هُدي وكُفي ووُقي!",
            explanation = null,
            tags = "منزل, خروج, توكل, هداية, كفاية, وقاية"
        )

        add(
            category = "home",
            title = "الاستعاذة عند الخروج من المنزل",
            text = "اللَّهُمَّ إِنِّي أَعُوذُ بِكَ أَنْ أَضِلَّ أَوْ أُضَلَّ، أَوْ أَزِلَّ أَوْ أُزَلَّ، أَوْ أَظْلِمَ أَوْ أُظْلَمَ، أَوْ أَجْهَلَ أَوْ يُجْهَلَ عَلَيَّ",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "سنن أبي داود وجامع الترمذي وسنن النسائي",
            bookName = null,
            chapterName = null,
            hadithNumber = "أبو داود (5094)، الترمذي (3427)، وصححه الألباني",
            narrator = "أم سلمة أم المؤمنين رضي الله عنها",
            authenticity = Authenticity.SAHIH,
            surah = null,
            verse = null,
            benefit = "ما خرج رسول الله ﷺ من بيته قط إلا رفع طرفه إلى السماء فقال هذا الدعاء العظيم للحفظ من الزلل والظلم.",
            explanation = null,
            tags = "منزل, خروج, استعاذة, عصمة من الظلم والجهل"
        )

        add(
            category = "home",
            title = "ذكر الله عند دخول المنزل وطرد الشيطان",
            text = "إذا دخل الرجل بيته فليذكر الله تعالى، وليسلّم على أهله: «السَّلَامُ عَلَيْكُمْ وَرَحْمَةُ اللَّهِ وَبَرَكَاتُهُ»",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "صحيح مسلم والقرآن الكريم",
            bookName = null,
            chapterName = null,
            hadithNumber = "صحيح مسلم (2018)، وسورة النور آية 61",
            narrator = "جابر بن عبد الله رضي الله عنه",
            authenticity = Authenticity.SAHIH,
            surah = null,
            verse = null,
            benefit = "إذا دخل الرجل بيته فذكر الله عند دخوله وعند طعامه، قال الشيطان: لا مبيت لكم ولا عشاء.",
            explanation = null,
            tags = "منزل, دخول, بركة, سلام, طرد الشيطان"
        )

        add(
            category = "after_prayer",
            title = "الاستغفار وطلب السلام عقب الصلاة",
            text = "أَسْتَغْفِرُ اللَّهَ (3 مرات)، اللَّهُمَّ أَنْتَ السَّلَامُ وَمِنْكَ السَّلَامُ، تَبَارَكْتَ يَا ذَا الْجَلَالِ وَالْإِكْرَامِ",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "صحيح مسلم",
            bookName = "كتاب المساجد ومواضع الصلاة",
            chapterName = null,
            hadithNumber = "591",
            narrator = "ثوبان رضي الله عنه",
            authenticity = Authenticity.SAHIH,
            surah = null,
            verse = null,
            benefit = "كان رسول الله ﷺ إذا انصرف من صلاته استغفر ثلاثاً وقال هذا الدعاء المبارك.",
            explanation = null,
            tags = "صلاة, استغفار, سلام, أدبار الصلوات"
        )

        add(
            category = "after_prayer",
            title = "التهليل والتوحيد ونفي المانع",
            text = "لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ، اللَّهُمَّ لَا مَانِعَ لِمَا أَعْطَيْتَ، وَلَا مُعْطِيَ لِمَا مَنَعْتَ، وَلَا يَنْفَعُ ذَا الْجَدِّ مِنْكَ الْجَدُّ",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "صحيح البخاري وصحيح مسلم",
            bookName = "كتاب الأذان / كتاب المساجد",
            chapterName = null,
            hadithNumber = "البخاري (844)، مسلم (593)",
            narrator = "المغيرة بن شعبة رضي الله عنه",
            authenticity = Authenticity.SAHIH,
            surah = null,
            verse = null,
            benefit = "كان النبي ﷺ يقوله في دبر كل صلاة مكتوبة إعلاناً للتوحيد والقدرة المطلقة لله وحده.",
            explanation = null,
            tags = "صلاة, توحيد, قدر, تسليم"
        )

        add(
            category = "after_prayer",
            title = "التسبيح والتحميد والتكبير وختام المائة (مغفرة الذنوب)",
            text = "سُبْحَانَ اللَّهِ (33)، وَالْحَمْدُ لِلَّهِ (33)، وَاللَّهُ أَكْبَرُ (33)، وتمام المائة: لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "صحيح مسلم",
            bookName = "كتاب المساجد ومواضع الصلاة",
            chapterName = "باب استحباب الذكر بعد الصلاة",
            hadithNumber = "597",
            narrator = "أبو هريرة رضي الله عنه",
            authenticity = Authenticity.SAHIH,
            surah = null,
            verse = null,
            benefit = "من سبح الله في دبر كل صلاة ثلاثاً وثلاثين، وحمد الله ثلاثاً وثلاثين، وكبر الله ثلاثاً وثلاثين، وقال تمام المائة لا إله إلا الله... غُفرت خطاياه وإن كانت مثل زبد البحر.",
            explanation = null,
            tags = "صلاة, تسبيح, مغفرة الخطايا, زبد البحر"
        )

        add(
            category = "after_prayer",
            title = "آية الكرسي دبر كل صلاة مكتوبة",
            text = "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ ۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ ۚ لَّهُ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ ۗ مَن ذَا الَّذِي يَشْفَعُ عِندَهُ إِلَّا بِإِذْنِهِ ۚ يَعْلَمُ مَا بَيْنَ أَيْدِيهِمْ وَمَا خَلْفَهُمْ ۖ وَلَا يُحِيطُونَ بِشَيْءٍ مِّنْ عِلْمِهِ إِلَّا بِمَا شَاءَ ۚ وَسِعَ كُرْسِيُّهُ السَّمَاوَاتِ وَالْأَرْضَ ۖ وَلَا يَئُودُهُ حِفْظُهُمَا ۚ وَهُوَ الْعَلِيُّ الْعَظِيمُ",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "السنن الكبرى للنسائي وصحيح ابن حبان",
            bookName = null,
            chapterName = null,
            hadithNumber = "النسائي (9848)، وصححه ابن حبان والألباني في السلسلة الصحيحة (972)",
            narrator = "أبو أمامة الباهلي رضي الله عنه",
            authenticity = Authenticity.SAHIH,
            surah = null,
            verse = null,
            benefit = "قال رسول الله ﷺ: «من قرأ آية الكرسي في دبر كل صلاة مكتوبة لم يمنعه من دخول الجنة إلا أن يموت».",
            explanation = null,
            tags = "صلاة, آية الكرسي, جنة, فضل عظيم"
        )

        add(
            category = "after_prayer",
            title = "اللهم أعني على ذكرك وشكرك وحسن عبادتك",
            text = "اللَّهُمَّ أَعِنِّي عَلَى ذِكْرِكَ، وَشُكْرِكَ، وَحُسْنِ عِبَادَتِكَ",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "سنن أبي داود وسنن النسائي",
            bookName = null,
            chapterName = null,
            hadithNumber = "أبو داود (1522)، النسائي (1303)، وصححه الألباني",
            narrator = "معاذ بن جبل رضي الله عنه",
            authenticity = Authenticity.SAHIH,
            surah = null,
            verse = null,
            benefit = "أوصى النبي ﷺ معاذ بن جبل رضي الله عنه قائلاً: «يا معاذ، والله إني لأحبك، فلا تدعنّ في دبر كل صلاة أن تقول هذا».",
            explanation = null,
            tags = "صلاة, عون, شكر, حسن عبادة"
        )

        add(
            category = "ablution",
            title = "التسمية قبل الوضوء",
            text = "بِسْمِ اللَّهِ",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "سنن أبي داود وجامع الترمذي وسنن ابن ماجه",
            bookName = null,
            chapterName = null,
            hadithNumber = "أبو داود (101)، الترمذي (25)، وصححه الألباني",
            narrator = "أبو هريرة وأبو سعيد الخدري رضي الله عنهما",
            authenticity = Authenticity.SAHIH,
            surah = null,
            verse = null,
            benefit = "قال رسول الله ﷺ: «لا وضوء لمن لم يذكر اسم الله عليه». والتسمية شرط أو سنة مؤكدة في ابتداء الطهارة.",
            explanation = null,
            tags = "وضوء, طهارة, تسمية, بركة"
        )

        add(
            category = "ablution",
            title = "الشهادة بعد الفراغ من الوضوء (فتح أبواب الجنة)",
            text = "أَشْهَدُ أَنْ لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، وَأَشْهَدُ أَنَّ مُحَمَّدًا عَبْدُهُ وَرَسُولُهُ",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "صحيح مسلم",
            bookName = "كتاب الطهارة",
            chapterName = "باب الذكر المستحب عقب الوضوء",
            hadithNumber = "234",
            narrator = "عمر بن الخطاب رضي الله عنه",
            authenticity = Authenticity.SAHIH,
            surah = null,
            verse = null,
            benefit = "قال النبي ﷺ: «ما منكم من أحد يتوضأ فيسبغ الوضوء ثم يقول هذا إلا فُتحت له أبواب الجنة الثمانية يدخل من أيها شاء».",
            explanation = null,
            tags = "وضوء, توحيد, شهادة, أبواب الجنة"
        )

        add(
            category = "ablution",
            title = "اللهم اجعلني من التوابين واجعلني من المتطهرين",
            text = "اللَّهُمَّ اجْعَلْنِي مِنَ التَّوَّابِينَ، وَاجْعَلْنِي مِنَ الْمُتَطَهِّرِينَ",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "جامع الترمذي",
            bookName = "كتاب الطهارة",
            chapterName = null,
            hadithNumber = "55، وصححه الألباني في صحيح سنن الترمذي",
            narrator = "عمر بن الخطاب رضي الله عنه",
            authenticity = Authenticity.SAHIH,
            surah = null,
            verse = null,
            benefit = "الجمع بين طهارة الباطن بالتوبة وطهارة الظاهر بالوضوء والماء.",
            explanation = null,
            tags = "وضوء, توبة, طهارة, مغفرة"
        )

        add(
            category = "ablution",
            title = "التسبيح والختم بطابع لا يكسر إلى يوم القيامة",
            text = "سُبْحَانَكَ اللَّهُمَّ وَبِحَمْدِكَ، أَشْهَدُ أَنْ لَا إِلَهَ إِلَّا أَنْتَ، أَسْتَغْفِرُكَ وَأَتُوبُ إِلَيْكَ",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "عمل اليوم والليلة للنسائي والمستدرك للحاكم",
            bookName = null,
            chapterName = null,
            hadithNumber = "النسائي (81)، الحاكم (1/564)، وصححه الألباني",
            narrator = "أبو سعيد الخدري رضي الله عنه",
            authenticity = Authenticity.SAHIH,
            surah = null,
            verse = null,
            benefit = "من توضأ فقال ذلك كُتب في رَقٍّ، ثم طُبع بطابع، فلم يُكسر إلى يوم القيامة.",
            explanation = null,
            tags = "وضوء, كفارة, أجر محفوظ"
        )

        add(
            category = "mosque",
            title = "الاستعاذة بالله العظيم عند دخول المسجد",
            text = "أَعُوذُ بِاللَّهِ الْعَظِيمِ، وَبِوَجْهِهِ الْكَرِيمِ، وَسُلْطَانِهِ الْقَدِيمِ، مِنَ الشَّيْطَانِ الرَّجِيمِ",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "سنن أبي داود",
            bookName = "كتاب الصلاة",
            chapterName = null,
            hadithNumber = "466، وصححه الألباني والنووي",
            narrator = "عبد الله بن عمرو بن العاص رضي الله عنهما",
            authenticity = Authenticity.SAHIH,
            surah = null,
            verse = null,
            benefit = "قال النبي ﷺ: «فإذا قال ذلك، قال الشيطان: حُفِظَ مِنِّي سَائِرَ الْيَوْمِ».",
            explanation = null,
            tags = "مسجد, دخول, استعاذة, حرز من الشيطان"
        )

        add(
            category = "mosque",
            title = "دعاء دخول المسجد",
            text = "بِسْمِ اللَّهِ، وَالصَّلَاةُ وَالسَّلَامُ عَلَى رَسُولِ اللَّهِ، اللَّهُمَّ افْتَحْ لِي أَبْوَابَ رَحْمَتِكَ",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "صحيح مسلم وسنن أبي داود",
            bookName = "كتاب صلاة المسافرين / كتاب الصلاة",
            chapterName = null,
            hadithNumber = "مسلم (713)، أبو داود (465)",
            narrator = "أبو حميد أو أبو أسيد رضي الله عنهما",
            authenticity = Authenticity.SAHIH,
            surah = null,
            verse = null,
            benefit = "سؤال مفاتيح رحمة الله تعالى عند ولوج بيته المعظم.",
            explanation = null,
            tags = "مسجد, دخول, رحمة, صلاة على النبي"
        )

        add(
            category = "mosque",
            title = "دعاء الخروج من المسجد",
            text = "بِسْمِ اللَّهِ، وَالصَّلَاةُ وَالسَّلَامُ عَلَى رَسُولِ اللَّهِ، اللَّهُمَّ إِنِّي أَسْأَلُكَ مِنْ فَضْلِكَ، اللَّهُمَّ اعْصِمْنِي مِنَ الشَّيْطَانِ الرَّجِيمِ",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "صحيح مسلم وسنن ابن ماجه",
            bookName = null,
            chapterName = null,
            hadithNumber = "مسلم (713)، ابن ماجه (773)، وصححه الألباني",
            narrator = "أبو هريرة وأبو أسيد رضي الله عنهما",
            authenticity = Authenticity.SAHIH,
            surah = null,
            verse = null,
            benefit = "سؤال فضل الله والرزق الحلال عند الانتشار في الأرض والعصمة من نزغات الشيطان.",
            explanation = null,
            tags = "مسجد, خروج, فضل, رزق, عصمة"
        )

        add(
            category = "travel",
            title = "دعاء ركوب السيارة والدابة",
            text = "بِسْمِ اللَّهِ، الْحَمْدُ لِلَّهِ، ﴿سُبْحَانَ الَّذِي سَخَّرَ لَنَا هَٰذَا وَمَا كُنَّا لَهُ مُقْرِنِينَ * وَإِنَّا إِلَىٰ رَبِّنَا لَمُنقَلِبُونَ﴾، الْحَمْدُ لِلَّهِ (3)، اللَّهُ أَكْبَرُ (3)، سُبْحَانَكَ إِنِّي ظَلَمْتُ نَفْسِي فَاغْفِرْ لِي فَإِنَّهُ لَا يَغْفِرُ الذُّنُوبَ إِلَّا أَنْتَ",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "سنن أبي داود وجامع الترمذي",
            bookName = "كتاب الجهاد / كتاب الدعوات",
            chapterName = null,
            hadithNumber = "أبو داود (2602)، الترمذي (3446)، وصححه الألباني",
            narrator = "علي بن أبي طالب رضي الله عنه",
            authenticity = Authenticity.SAHIH,
            surah = null,
            verse = null,
            benefit = "سنة النبي ﷺ عند وضع رجله في الركاب واستوائه على الدابة شكراً لله على تيسير وسائل النقل.",
            explanation = null,
            tags = "سفر, ركوب, سيارة, شكر النعمة, مغفرة"
        )

        add(
            category = "travel",
            title = "دعاء السفر التام",
            text = "اللَّهُ أَكْبَرُ، اللَّهُ أَكْبَرُ، اللَّهُ أَكْبَرُ، ﴿سُبْحَانَ الَّذِي سَخَّرَ لَنَا هَٰذَا وَمَا كُنَّا لَهُ مُقْرِنِينَ * وَإِنَّا إِلَىٰ رَبِّنَا لَمُنقَلِبُونَ﴾، اللَّهُمَّ إِنَّا نَسْأَلُكَ فِي سَفَرِنَا هَذَا الْبِرَّ وَالتَّقْوَى، وَمِنَ الْعَمَلِ مَا تَرْضَى، اللَّهُمَّ هَوِّنْ عَلَيْنَا سَفَرَنَا هَذَا وَاطْوِ عَنَّا بُعْدَهُ، اللَّهُمَّ أَنْتَ الصَّاحِبُ فِي السَّفَرِ، وَالْخَلِيفَةُ فِي الْأَهْلِ، اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنْ وَعْثَاءِ السَّفَرِ، وَكَآبَةِ الْمَنْظَرِ، وَسُوءِ الْمُنْقَلَبِ فِي الْمَالِ وَالْأَهْلِ",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "صحيح مسلم",
            bookName = "كتاب الحج",
            chapterName = "باب ما يقول إذا ركب إلى سفر الحج وغيره",
            hadithNumber = "1342",
            narrator = "عبد الله بن عمر رضي الله عنهما",
            authenticity = Authenticity.SAHIH,
            surah = null,
            verse = null,
            benefit = "حفظ المسافر وتيسير مشقته وحراسة أهله وماله في غيبته.",
            explanation = null,
            tags = "سفر, تيسير, حفظ الأهل والمال, استعاذة"
        )

        add(
            category = "travel",
            title = "دعاء الرجوع والعودة من السفر",
            text = "آيِبُونَ، تَائِبُونَ، عَابِدُونَ، لِرَبِّنَا حَامِدُونَ",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "صحيح مسلم",
            bookName = "كتاب الحج",
            chapterName = null,
            hadithNumber = "1342",
            narrator = "عبد الله بن عمر وأنس بن مالك رضي الله عنهما",
            authenticity = Authenticity.SAHIH,
            surah = null,
            verse = null,
            benefit = "كان النبي ﷺ إذا رجع من غزو أو حج كبّر على كل شرف ثلاث تكبيرات وقال هذا الذكر المبارك حتى دخل مدينته.",
            explanation = null,
            tags = "سفر, عودة, توبة, حمد"
        )

        add(
            category = "travel",
            title = "دعاء توديع المسافر",
            text = "أَسْتَوْدِعُ اللَّهَ دِينَكَ، وَأَمَانَتَكَ، وَخَوَاتِيمَ عَمَلِكَ",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "سنن أبي داود وجامع الترمذي",
            bookName = null,
            chapterName = null,
            hadithNumber = "أبو داود (2600)، الترمذي (3443)، وصححه الألباني",
            narrator = "عبد الله بن عمر رضي الله عنهما",
            authenticity = Authenticity.SAHIH,
            surah = null,
            verse = null,
            benefit = "كان رسول الله ﷺ يودع به المسافرين لحفظ دينهم وأمانتهم وخواتيم أعمالهم.",
            explanation = null,
            tags = "سفر, توديع, استيداع, حفظ"
        )

        add(
            category = "distress",
            title = "دعاء الكرب العظيم",
            text = "لَا إِلَهَ إِلَّا اللَّهُ الْعَظِيمُ الْحَلِيمُ، لَا إِلَهَ إِلَّا اللَّهُ رَبُّ الْعَرْشِ الْعَظِيمِ، لَا إِلَهَ إِلَّا اللَّهُ رَبُّ السَّمَاوَاتِ وَرَبُّ الْأَرْضِ وَرَبُّ الْعَرْشِ الْكَرِيمِ",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "صحيح البخاري وصحيح مسلم",
            bookName = "كتاب الدعوات / كتاب الذكر والدعاء",
            chapterName = null,
            hadithNumber = "البخاري (6345)، مسلم (2730)",
            narrator = "عبد الله بن عباس رضي الله عنهما",
            authenticity = Authenticity.SAHIH,
            surah = null,
            verse = null,
            benefit = "كان النبي ﷺ يدعو به عند الكرب والشدائد العظام.",
            explanation = null,
            tags = "كرب, هم, شدة, فرج, توحيد"
        )

        add(
            category = "distress",
            title = "دعاء ذي النون (لا إله إلا أنت سبحانك إني كنت من الظالمين)",
            text = "لَا إِلَهَ إِلَّا أَنْتَ سُبْحَانَكَ إِنِّي كُنْتُ مِنَ الظَّالِمِينَ",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "جامع الترمذي والمستدرك للحاكم",
            bookName = null,
            chapterName = null,
            hadithNumber = "الترمذي (3505)، وصححه الألباني",
            narrator = "سعد بن أبي وقاص رضي الله عنه",
            authenticity = Authenticity.SAHIH,
            surah = null,
            verse = null,
            benefit = "دعوة أخي ذي النون إذ دعا وهو في بطن الحوت: لم يدع بها رجل مسلم في شيء قط إلا استجاب الله له.",
            explanation = null,
            tags = "كرب, يونس, تفريج الهم, استجابة مؤكدة"
        )

        add(
            category = "distress",
            title = "دعاء تفريج الهم والحزن وإبداله فرحاً",
            text = "اللَّهُمَّ إِنِّي عَبْدُكَ، وَابْنُ عَبْدِكَ، وَابْنُ أَمَتِكَ، نَاصِيَتِي بِيَدِكَ، مَاضٍ فِيَّ حُكْمُكَ، عَدْلٌ فِيَّ قَضَاؤُكَ، أَسْأَلُكَ بِكُلِّ اسْمٍ هُوَ لَكَ سَمَّيْتَ بِهِ نَفْسَكَ، أَوْ أَنْزَلْتَهُ فِي كِتَابِكَ، أَوْ عَلَّمْتَهُ أَحَدًا مِنْ خَلْقِكَ، أَوِ اسْتَأْثَرْتَ بِهِ فِي عِلْمِ الْغَيْبِ عِنْدَكَ، أَنْ تَجْعَلَ الْقُرْآنَ رَبِيعَ قَلْبِي، وَنُورَ صَدْرِي، وَجَلَاءَ حُزْنِي، وَذَهَابَ هَمِّي",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "مسند الإمام أحمد وصحيح ابن حبان",
            bookName = null,
            chapterName = null,
            hadithNumber = "أحمد (3712)، ابن حبان (972)، وصححه الألباني",
            narrator = "عبد الله بن مسعود رضي الله عنه",
            authenticity = Authenticity.SAHIH,
            surah = null,
            verse = null,
            benefit = "ما أصاب أحداً قط هم ولا حزن فقال هذا الدعاء إلا أذهب الله همه وحزنه، وأبدله مكانه فرجاً وفرحاً.",
            explanation = null,
            tags = "هم, حزن, سكينة, قرآن, تفريج"
        )

        add(
            category = "distress",
            title = "دعاء المكروب والمضطر",
            text = "اللَّهُمَّ رَحْمَتَكَ أَرْجُو فَلَا تَكِلْنِي إِلَى نَفْسِي طَرْفَةَ عَيْنٍ، وَأَصْلِحْ لِي شَأْنِي كُلَّهُ، لَا إِلَهَ إِلَّا أَنْتَ",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "سنن أبي داود ومسند أحمد",
            bookName = null,
            chapterName = null,
            hadithNumber = "أبو داود (5090)، أحمد (20430)، وحسنه الألباني",
            narrator = "أبو بكرة نفيع بن الحارث رضي الله عنه",
            authenticity = Authenticity.HASAN,
            surah = null,
            verse = null,
            benefit = "دعوات المكروب التي علمها النبي ﷺ لأمته لتفريج الكروب.",
            explanation = null,
            tags = "كرب, اضطرار, رحمة, تفويض"
        )

        add(
            category = "distress",
            title = "الاستعاذة من الهم والحزن والعجز والدين",
            text = "اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنَ الْهَمِّ وَالْحَزَنِ، وَالْعَجْزِ وَالْكَسَلِ، وَالْبُخْلِ وَالْجُبْنِ، وَضَلَعِ الدَّيْنِ، وَغَلَبَةِ الرِّجَالِ",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "صحيح البخاري",
            bookName = "كتاب الدعوات / الأطعمة",
            chapterName = null,
            hadithNumber = "2893",
            narrator = "أنس بن مالك رضي الله عنه",
            authenticity = Authenticity.SAHIH,
            surah = null,
            verse = null,
            benefit = "كان النبي ﷺ يكثر من هذا الدعاء الجامع للاستعاذة من آفات النفس والمال والهموم وقهر الرجال.",
            explanation = null,
            tags = "هم, حزن, استعاذة, قضاء الدين, شجاعة"
        )

        add(
            category = "forgiveness",
            title = "سيد الاستغفار وأعظم صيغ التوبة",
            text = "اللَّهُمَّ أَنْتَ رَبِّي لَا إِلَهَ إِلَّا أَنْتَ، خَلَقْتَنِي وَأَنَا عَبْدُكَ، وَأَنَا عَلَى عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ، أَعُوذُ بِكَ مِنْ شَرِّ مَا صَنَعْتُ، أَبُوءُ لَكَ بِنِعْمَتِكَ عَلَيَّ، وَأَبُوءُ لَكَ بِذَنْبِي فَاغْفِرْ لِي فَإِنَّهُ لَا يَغْفِرُ الذُّنُوبَ إِلَّا أَنْتَ",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "صحيح البخاري",
            bookName = null,
            chapterName = null,
            hadithNumber = "6306",
            narrator = "شداد بن أوس رضي الله عنه",
            authenticity = Authenticity.SAHIH,
            surah = null,
            verse = null,
            benefit = "سيد الاستغفار وأعظم صيغه، موجبة لدخول الجنة لمن قالها موقناً بها ومات في يومه أو ليلته.",
            explanation = null,
            tags = "استغفار, توبة, سيد الاستغفار, جنة"
        )

        add(
            category = "forgiveness",
            title = "أستغفر الله العظيم الحي القيوم (مغفرة الكبائر)",
            text = "أَسْتَغْفِرُ اللَّهَ الْعَظِيمَ الَّذِي لَا إِلَهَ إِلَّا هُوَ الْحَيَّ الْقَيُّومَ وَأَتُوبُ إِلَيْهِ",
            repeat = 3,
            sourceType = SourceType.HADITH,
            sourceName = "سنن أبي داود وجامع الترمذي والمستدرك",
            bookName = null,
            chapterName = null,
            hadithNumber = "أبو داود (1517)، الترمذي (3577)، وصححه الألباني",
            narrator = "بلال بن يسار عن أبيه عن جده رضي الله عنهم",
            authenticity = Authenticity.SAHIH,
            surah = null,
            verse = null,
            benefit = "من قالها غُفر له وإن كان فرّ من الزحف.",
            explanation = null,
            tags = "استغفار, توبة, كبائر, مغفرة عظيمة"
        )

        add(
            category = "forgiveness",
            title = "رب اغفر لي وتب علي إنك أنت التواب الرحيم",
            text = "رَبِّ اغْفِرْ لِي وَتُبْ عَلَيَّ إِنَّكَ أَنْتَ التَّوَّابُ الرَّحِيمُ",
            repeat = 100,
            sourceType = SourceType.HADITH,
            sourceName = "سنن أبي داود وجامع الترمذي",
            bookName = null,
            chapterName = null,
            hadithNumber = "أبو داود (1516)، الترمذي (3434)، وصححه الألباني",
            narrator = "عبد الله بن عمر رضي الله عنهما",
            authenticity = Authenticity.SAHIH,
            surah = null,
            verse = null,
            benefit = "قال ابن عمر: إن كنا لنعد لرسول الله ﷺ في المجلس الواحد مائة مرة يقول: رب اغفر لي وتب علي...",
            explanation = null,
            tags = "استغفار, توبة, مائة مرة, سنة نبوية"
        )

        add(
            category = "forgiveness",
            title = "دعاء كفارة المجلس",
            text = "سُبْحَانَكَ اللَّهُمَّ وَبِحَمْدِكَ، أَشْهَدُ أَنْ لَا إِلَهَ إِلَّا أَنْتَ، أَسْتَغْفِرُكَ وَأَتُوبُ إِلَيْكَ",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "جامع الترمذي وسنن أبي داود",
            bookName = null,
            chapterName = null,
            hadithNumber = "الترمذي (3433)، أبو داود (4859)، وصححه الألباني",
            narrator = "أبو هريرة رضي الله عنه",
            authenticity = Authenticity.SAHIH,
            surah = null,
            verse = null,
            benefit = "من جلس في مجلس فكثر فيه لغطه، فقال قبل أن يقوم من مجلسه ذلك هذا الذكر غُفر له ما كان في مجلسه ذلك.",
            explanation = null,
            tags = "مجلس, كفارة, استغفار, تنقية اللغو"
        )

        add(
            category = "forgiveness",
            title = "دعاء أبي بكر الصديق في الصلاة والمغفرة التامة",
            text = "اللَّهُمَّ إِنِّي ظَلَمْتُ نَفْسِي ظُلْمًا كَثِيرًا، وَلَا يَغْفِرُ الذُّنُوبَ إِلَّا أَنْتَ، فَاغْفِرْ لِي مَغْفِرَةً مِنْ عِنْدِكَ، وَارْحَمْنِي إِنَّكَ أَنْتَ الْغَفُورُ الرَّحِيمُ",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "صحيح البخاري وصحيح مسلم",
            bookName = null,
            chapterName = null,
            hadithNumber = "البخاري (834)، مسلم (2705)",
            narrator = "أبو بكر الصديق رضي الله عنه",
            authenticity = Authenticity.SAHIH,
            surah = null,
            verse = null,
            benefit = "علمه النبي ﷺ للصديق رضي الله عنه حين سأله دعاء يدعو به في صلاته وفي بيته.",
            explanation = null,
            tags = "استغفار, صلاة, رحمة, توبة"
        )

        add(
            category = "provision",
            title = "دعاء قضاء الدين ولو كان مثل جبل صِير",
            text = "اللَّهُمَّ اكْفِنِي بِحَلَالِكَ عَنْ حَرَامِكَ، وَأَغْنِنِي بِفَضْلِكَ عَمَّنْ سِوَاكَ",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "جامع الترمذي ومسند أحمد",
            bookName = "كتاب الدعوات",
            chapterName = null,
            hadithNumber = "الترمذي (3563)، وحسنه الألباني",
            narrator = "علي بن أبي طالب رضي الله عنه",
            authenticity = Authenticity.HASAN,
            surah = null,
            verse = null,
            benefit = "علمها علي رضي الله عنه لمُكاتَب وقال: ألا أعلمك كلمات علمنيهن رسول الله ﷺ لو كان عليك مثل جبل صير ديناً أداه الله عنك.",
            explanation = null,
            tags = "رزق, قضاء الدين, غنى, بركة"
        )

        add(
            category = "provision",
            title = "دعاء الغنى وقضاء الدين وتفريج الفقر",
            text = "اللَّهُمَّ رَبَّ السَّمَاوَاتِ وَرَبَّ الْأَرْضِ وَرَبَّ الْعَرْشِ الْعَظِيمِ، رَبَّنَا وَرَبَّ كُلِّ شَيْءٍ، فَالِقَ الْحَبِّ وَالنَّوَى، وَمُنْزِلَ التَّوْرَاةِ وَالْإِنْجِيلِ وَالْفُرْقَانِ، أَعُوذُ بِكَ مِنْ شَرِّ كُلِّ شَيْءٍ أَنْتَ آخِذٌ بِنَاصِيَتِهِ، اللَّهُمَّ أَنْتَ الْأَوَّلُ فَلَيْسَ قَبْلَكَ شَيْءٌ، وَأَنْتَ الْآخِرُ فَلَيْسَ بَعْدَكَ شَيْءٌ، وَأَنْتَ الظَّاهِرُ فَلَيْسَ فَوْقَكَ شَيْءٌ، وَأَنْتَ الْبَاطِنُ فَلَيْسَ دُونَكَ شَيْءٌ، اقْضِ عَنَّا الدَّيْنَ، وَأَغْنِنَا مِنَ الْفَقْرِ",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "صحيح مسلم",
            bookName = "كتاب الذكر والدعاء",
            chapterName = null,
            hadithNumber = "2713",
            narrator = "أبو هريرة رضي الله عنه",
            authenticity = Authenticity.SAHIH,
            surah = null,
            verse = null,
            benefit = "كان النبي ﷺ يأمر به عند النوم وسؤال الله قضاء الديون والغنى من الفقر بأسماء الله الحسنى.",
            explanation = null,
            tags = "رزق, غنى, قضاء الدين, أسماء الله الحسنى"
        )

        add(
            category = "provision",
            title = "سؤال العلم النافع والرزق الطيب والعمل المتقبل",
            text = "اللَّهُمَّ إِنِّي أَسْأَلُكَ عِلْمًا نَافِعًا، وَرِزْقًا طَيِّبًا، وَعَمَلًا مُتَقَبَّلًا",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "سنن ابن ماجه ومسند أحمد",
            bookName = null,
            chapterName = null,
            hadithNumber = "ابن ماجه (925)، أحمد (26521)، وصححه الألباني",
            narrator = "أم سلمة أم المؤمنين رضي الله عنها",
            authenticity = Authenticity.SAHIH,
            surah = null,
            verse = null,
            benefit = "كان رسول الله ﷺ يقولها كل يوم إذا صلى الصبح حين يسلّم.",
            explanation = null,
            tags = "رزق, علم, بركة, صباح"
        )

        add(
            category = "family",
            title = "دعاء الرحمة للوالدين",
            text = "﴿رَّبِّ ارْحَمْهُمَا كَمَا رَبَّيَانِي صَغِيرًا﴾",
            repeat = 1,
            sourceType = SourceType.QURAN,
            sourceName = "القرآن الكريم",
            bookName = null,
            chapterName = null,
            hadithNumber = null,
            narrator = null,
            authenticity = Authenticity.QURANIC,
            surah = "سورة الإسراء",
            verse = "24",
            benefit = "أمر الله تعالى عباده بالدعاء بالرحمة للوالدين اعترافاً بفضلهما وتربيتهما.",
            explanation = null,
            tags = "والدان, بر الوالدين, رحمة"
        )

        add(
            category = "family",
            title = "دعاء المغفرة للوالدين والمؤمنين يوم الحساب",
            text = "﴿رَبَّنَا اغْفِرْ لِي وَلِوَالِدَيَّ وَلِلْمُؤْمِنِينَ يَوْمَ يَقُومُ الْحِسَابُ﴾",
            repeat = 1,
            sourceType = SourceType.QURAN,
            sourceName = "القرآن الكريم",
            bookName = null,
            chapterName = null,
            hadithNumber = null,
            narrator = null,
            authenticity = Authenticity.QURANIC,
            surah = "سورة إبراهيم",
            verse = "41",
            benefit = "دعاء نبي الله إبراهيم عليه السلام لنفسه ووالديه ولجميع المؤمنين بالمغفرة في الموقف العظيم.",
            explanation = null,
            tags = "والدان, مغفرة, مؤمنون, يوم القيامة"
        )

        add(
            category = "family",
            title = "دعاء الشكر وصلاح الذرية",
            text = "﴿رَبِّ أَوْزِعْنِي أَنْ أَشْكُرَ نِعْمَتَكَ الَّتِي أَنْعَمْتَ عَلَيَّ وَعَلَىٰ وَالِدَيَّ وَأَنْ أَعْمَلَ صَالِحًا تَرْضَاهُ وَأَصْلِحْ لِي فِي ذُرِّيَّتِي ۖ إِنِّي تُبْتُ إِلَيْكَ وَإِنِّي مِنَ الْمُسْلِمِينَ﴾",
            repeat = 1,
            sourceType = SourceType.QURAN,
            sourceName = "القرآن الكريم",
            bookName = null,
            chapterName = null,
            hadithNumber = null,
            narrator = null,
            authenticity = Authenticity.QURANIC,
            surah = "سورة الأحقاف",
            verse = "15",
            benefit = "دعاء جامع لشكر النعم وبر الوالدين والتوفيق للعمل الصالح وصلاح الذرية والأبناء.",
            explanation = null,
            tags = "أبناء, والدان, صلاح الذرية, شكر"
        )

        add(
            category = "family",
            title = "دعاء قرة العين في الأزواج والذرية",
            text = "﴿رَبَّنَا هَبْ لَنَا مِنْ أَزْوَاجِنَا وَذُرِّيَّاتِنَا قُرَّةَ أَعْيُنٍ وَاجْعَلْنَا لِلْمُتَّقِينَ إِمَامًا﴾",
            repeat = 1,
            sourceType = SourceType.QURAN,
            sourceName = "القرآن الكريم",
            bookName = null,
            chapterName = null,
            hadithNumber = null,
            narrator = null,
            authenticity = Authenticity.QURANIC,
            surah = "سورة الفرقان",
            verse = "74",
            benefit = "من دعاء عباد الرحمن لصلاح الأسرة وهداية الأهل وأن يكونوا قدوة في التقوى.",
            explanation = null,
            tags = "أسرة, زوجة, أبناء, قرة عين, تقوى"
        )

        add(
            category = "family",
            title = "تعويذ الأبناء والأهل من العين والشيطان",
            text = "أُعِيذُكُمَا بِكَلِمَاتِ اللَّهِ التَّامَّةِ مِنْ كُلِّ شَيْطَانٍ وَهَامَّةٍ، وَمِنْ كُلِّ عَيْنٍ لَامَّةٍ",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "صحيح البخاري",
            bookName = "كتاب أحاديث الأنبياء",
            chapterName = null,
            hadithNumber = "3371",
            narrator = "عبد الله بن عباس رضي الله عنهما",
            authenticity = Authenticity.SAHIH,
            surah = null,
            verse = null,
            benefit = "كان النبي ﷺ يعوذ بها الحسن والحسين، ويقول: «إن أباكما كان يعوذ بها إسماعيل وإسحاق».",
            explanation = null,
            tags = "أبناء, تحصين, رقية, عين, شيطان"
        )

        add(
            category = "protection",
            title = "الاستعاذة بكلمات الله التامات التي لا يجاوزهن بر ولا فاجر",
            text = "أَعُوذُ بِكَلِمَاتِ اللَّهِ التَّامَّاتِ الَّتِي لَا يُجَاوِزُهُنَّ بَرٌّ وَلَا فَاجِرٌ، مِنْ شَرِّ مَا خَلَقَ وَذَرَأَ وَبَرَأَ، وَمِنْ شَرِّ مَا يَنْزِلُ مِنَ السَّمَاءِ، وَمِنْ شَرِّ مَا يَعْرُجُ فِيهَا، وَمِنْ شَرِّ مَا ذَرَأَ فِي الْأَرْضِ، وَمِنْ شَرِّ مَا يَخْرُجُ مِنْهَا، وَمِنْ شَرِّ فِتَنِ اللَّيْلِ وَالنَّهَارِ، وَمِنْ شَرِّ كُلِّ طَارِقٍ إِلَّا طَارِقًا يَطْرُقُ بِخَيْرٍ يَا رَحْمَنُ",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "مسند الإمام أحمد ومصنف ابن أبي شيبة",
            bookName = null,
            chapterName = null,
            hadithNumber = "أحمد (15461)، وصححه الألباني في السلسلة الصحيحة (840)",
            narrator = "عبد الرحمن بن خنبش رضي الله عنه",
            authenticity = Authenticity.SAHIH,
            surah = null,
            verse = null,
            benefit = "دعاء التحصين النبوي العظيم الذي رد الله به كيد الشياطين وعفاريت الجن وأطفأ شعل نارهم.",
            explanation = null,
            tags = "حفظ, تحصين تام, شياطين, فتن"
        )

        add(
            category = "protection",
            title = "التحصين بحسبي الله لا إله إلا هو",
            text = "حَسْبِيَ اللَّهُ لَا إِلَهَ إِلَّا هُوَ عَلَيْهِ تَوَكَّلْتُ وَهُوَ رَبُّ الْعَرْشِ الْعَظِيمِ",
            repeat = 7,
            sourceType = SourceType.HADITH,
            sourceName = "سنن أبي داود",
            bookName = "كتاب الأدب",
            chapterName = null,
            hadithNumber = "5081، وصححه الألباني موقوفاً وله حكم الرفع",
            narrator = "أبو الدرداء رضي الله عنه",
            authenticity = Authenticity.SAHIH,
            surah = null,
            verse = null,
            benefit = "من قالها إذا أصبح وإذا أمسى سبع مرات كفاه الله ما أهمه من أمر الدنيا والآخرة صادقاً بها أو كاذباً.",
            explanation = null,
            tags = "تحصين, كفاية, توكل, سبع مرات"
        )

        add(
            category = "illness",
            title = "دعاء عيادة المريض وتبشيره بالطهور",
            text = "لَا بَأْسَ، طَهُورٌ إِنْ شَاءَ اللَّهُ",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "صحيح البخاري",
            bookName = "كتاب المرضى",
            chapterName = null,
            hadithNumber = "3616",
            narrator = "عبد الله بن عباس رضي الله عنهما",
            authenticity = Authenticity.SAHIH,
            surah = null,
            verse = null,
            benefit = "كان النبي ﷺ إذا دخل على مريض يعوده قال ذلك تسلية له وبشارة بتكفير الذنوب وتطهيرها بالمرض.",
            explanation = null,
            tags = "مرض, عيادة المريض, طهور, تكفير السيئات"
        )

        add(
            category = "illness",
            title = "دعاء الشفاء السبعة عند المريض",
            text = "أَسْأَلُ اللَّهَ الْعَظِيمَ، رَبَّ الْعَرْشِ الْعَظِيمِ، أَنْ يَشْفِيَكَ",
            repeat = 7,
            sourceType = SourceType.HADITH,
            sourceName = "سنن أبي داود وجامع الترمذي",
            bookName = "كتاب الجنائز",
            chapterName = null,
            hadithNumber = "أبو داود (3106)، الترمذي (2083)، وصححه الألباني",
            narrator = "عبد الله بن عباس رضي الله عنهما",
            authenticity = Authenticity.SAHIH,
            surah = null,
            verse = null,
            benefit = "ما من عبد مسلم يعود مريضاً لم يحضر أجله فيقول سبع مرات هذا الدعاء إلا عافاه الله وشُفي.",
            explanation = null,
            tags = "مرض, شفاء, سبع مرات, عيادة المريض"
        )

        add(
            category = "illness",
            title = "دعاء وضع اليد على موضع الألم",
            text = "يضع يده على الذي يألم من جسده ويقول: «بِسْمِ اللَّهِ» (ثلاثاً)، ويقول (سبع مرات): «أَعُوذُ بِاللَّهِ وَقُدْرَتِهِ مِنْ شَرِّ مَا أَجِدُ وَأُحَاذِرُ»",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "صحيح مسلم",
            bookName = "كتاب السلام",
            chapterName = "باب استحباب وضع يده على موضع الألم والدعاء",
            hadithNumber = "2202",
            narrator = "عثمان بن أبي العاص الثقفي رضي الله عنه",
            authenticity = Authenticity.SAHIH,
            surah = null,
            verse = null,
            benefit = "شكا عثمان وجعاً في جسده فقال له النبي ﷺ ذلك، قال عثمان: ففعلت ذلك فأذهب الله ما كان بي.",
            explanation = null,
            tags = "مرض, ألم, رقية, شفاء"
        )

        add(
            category = "illness",
            title = "رقية النبي ﷺ للمريض ومسح البأس",
            text = "أَذْهِبِ الْبَاسَ رَبَّ النَّاسِ، وَاشْفِ أَنْتَ الشَّافِي، لَا شِفَاءَ إِلَّا شِفَاؤُكَ، شِفَاءً لَا يُغَادِرُ سَقَمًا",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "صحيح البخاري وصحيح مسلم",
            bookName = null,
            chapterName = null,
            hadithNumber = "البخاري (5743)، مسلم (2191)",
            narrator = "عائشة أم المؤمنين رضي الله عنها",
            authenticity = Authenticity.SAHIH,
            surah = null,
            verse = null,
            benefit = "كان رسول الله ﷺ إذا أتى مريضاً أو أُتي به إليه مسح بيمينه وقال هذا الدعاء المبارك.",
            explanation = null,
            tags = "مرض, رقية, شفاء تام"
        )

        add(
            category = "rain",
            title = "دعاء نزول المطر والطلب أن يكون نافعاً",
            text = "اللَّهُمَّ صَيِّبًا نَافِعًا",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "صحيح البخاري",
            bookName = "كتاب الاستسقاء",
            chapterName = null,
            hadithNumber = "1032",
            narrator = "عائشة أم المؤمنين رضي الله عنها",
            authenticity = Authenticity.SAHIH,
            surah = null,
            verse = null,
            benefit = "كان النبي ﷺ إذا رأى المطر قال ذلك لسؤال البركة والخير ودفع الضرر والسيول المهلكة.",
            explanation = null,
            tags = "مطر, خير, بركة, صيب نافع"
        )

        add(
            category = "rain",
            title = "الذكر بعد نزول المطر والاعتراف بالفضل",
            text = "مُطِرْنَا بِفَضْلِ اللَّهِ وَرَحْمَتِهِ",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "صحيح البخاري وصحيح مسلم",
            bookName = "كتاب الأذان / كتاب الإيمان",
            chapterName = null,
            hadithNumber = "البخاري (846)، مسلم (71)",
            narrator = "زيد بن خالد الجهني رضي الله عنه",
            authenticity = Authenticity.SAHIH,
            surah = null,
            verse = null,
            benefit = "قال رسول الله ﷺ: «من قال: مطرنا بفضل الله ورحمته، فذلك مؤمن بي وكافر بالكوكب».",
            explanation = null,
            tags = "مطر, إيمان, شكر, توحيد"
        )

        add(
            category = "rain",
            title = "الدعاء عند اشتداد المطر والخوف من الضرر",
            text = "اللَّهُمَّ حَوَالَيْنَا وَلَا عَلَيْنَا، اللَّهُمَّ عَلَى الْآكَامِ وَالظِّرَابِ، وَبُطُونِ الْأَوْدِيَةِ، وَمَنَابِتِ الشَّجَرِ",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "صحيح البخاري وصحيح مسلم",
            bookName = null,
            chapterName = null,
            hadithNumber = "البخاري (1014)، مسلم (897)",
            narrator = "أنس بن مالك رضي الله عنه",
            authenticity = Authenticity.SAHIH,
            surah = null,
            verse = null,
            benefit = "دعاء النبي ﷺ عند كثرة الأمطار وانقطاع السبل لتصريف المياه إلى ما ينفع النبات ويبعد الهلاك.",
            explanation = null,
            tags = "مطر, دفع الضرر, رحمة"
        )

        add(
            category = "rain",
            title = "الذكر عند سماع صوت الرعد",
            text = "سُبْحَانَ الَّذِي يُسَبِّحُ الرَّعْدُ بِحَمْدِهِ وَالْمَلَائِكَةُ مِنْ خِيفَتِهِ",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "الموطأ للإمام مالك والأدب المفرد للبخاري",
            bookName = null,
            chapterName = null,
            hadithNumber = "الموطأ (1801)، الأدب المفرد (723)، وصححه الألباني",
            narrator = "عبد الله بن الزبير رضي الله عنهما",
            authenticity = Authenticity.SAHIH,
            surah = null,
            verse = null,
            benefit = "كان عبد الله بن الزبير رضي الله عنه إذا سمع الرعد ترك الحديث وقال هذا الذكر تعظيماً لله.",
            explanation = null,
            tags = "رعد, تسبيح, تعظيم الله, خشية"
        )

        add(
            category = "rain",
            title = "الدعاء عند هبوب الرياح الشديدة",
            text = "اللَّهُمَّ إِنِّي أَسْأَلُكَ خَيْرَهَا، وَخَيْرَ مَا فِيهَا، وَخَيْرَ مَا أُرْسِلَتْ بِهِ، وَأَعُوذُ بِكَ مِنْ شَرِّهَا، وَشَرِّ مَا فِيهَا، وَشَرِّ مَا أُرْسِلَتْ بِهِ",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "صحيح مسلم",
            bookName = "كتاب صلاة الاستسقاء",
            chapterName = null,
            hadithNumber = "899",
            narrator = "عائشة أم المؤمنين رضي الله عنها",
            authenticity = Authenticity.SAHIH,
            surah = null,
            verse = null,
            benefit = "كان النبي ﷺ إذا عصفت الريح سأل الله خيرها واستعاذ من شرها وشر ما أرسلت به من العذاب.",
            explanation = null,
            tags = "رياح, استعاذة, رحمة, حماية"
        )

        add(
            category = "gratitude",
            title = "الحمد لله الذي بنعمته تتم الصالحات",
            text = "الْحَمْدُ لِلَّهِ الَّذِي بِنِعْمَتِهِ تَتِمُّ الصَّالِحَاتُ",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "سنن ابن ماجه والمستدرك للحاكم",
            bookName = null,
            chapterName = null,
            hadithNumber = "ابن ماجه (3803)، وصححه الألباني والنووي",
            narrator = "عائشة أم المؤمنين رضي الله عنها",
            authenticity = Authenticity.SAHIH,
            surah = null,
            verse = null,
            benefit = "كان رسول الله ﷺ إذا رأى ما يحب قال هذا الثناء والحمد الخالص لله.",
            explanation = null,
            tags = "شكر, حمد, نعم, سرور"
        )

        add(
            category = "gratitude",
            title = "الحمد لله على كل حال عند نزول المكروه",
            text = "الْحَمْدُ لِلَّهِ عَلَى كُلِّ حَالٍ",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "سنن ابن ماجه والمستدرك",
            bookName = null,
            chapterName = null,
            hadithNumber = "ابن ماجه (3803)، وصححه الألباني",
            narrator = "عائشة أم المؤمنين رضي الله عنها",
            authenticity = Authenticity.SAHIH,
            surah = null,
            verse = null,
            benefit = "كان النبي ﷺ إذا رأى ما يكره قال: الحمد لله على كل حال، رضاً بقضاء الله وقدره.",
            explanation = null,
            tags = "شكر, رضا, صبر, حمد"
        )

        add(
            category = "gratitude",
            title = "أداء شكر اليوم ونعمته",
            text = "اللَّهُمَّ مَا أَصْبَحَ بِي مِنْ نِعْمَةٍ أَوْ بِأَحَدٍ مِنْ خَلْقِكَ فَمِنْكَ وَحْدَكَ لَا شَرِيكَ لَكَ، فَلَكَ الْحَمْدُ وَلَكَ الشُّكْرُ (وفي المساء يقول: اللَّهُمَّ مَا أَمْسَى بِي...)",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "سنن أبي داود وسنن النسائي",
            bookName = null,
            chapterName = null,
            hadithNumber = "أبو داود (5073)، وحسنه الألباني والنووي",
            narrator = "عبد الله بن غنام البياضي رضي الله عنه",
            authenticity = Authenticity.HASAN,
            surah = null,
            verse = null,
            benefit = "من قالها حين يصبح فقد أدى شكر يومه، ومن قال مثل ذلك حين يمسي فقد أدى شكر ليلته.",
            explanation = null,
            tags = "شكر, نعم, اعتراف بالفضل, صباح ومساء"
        )

        add(
            category = "istikhara",
            title = "دعاء صلاة الاستخارة التام في سائر الأمور",
            text = "اللَّهُمَّ إِنِّي أَسْتَخِيرُكَ بِعِلْمِكَ، وَأَسْتَقْدِرُكَ بِقُدْرَتِكَ، وَأَسْأَلُكَ مِنْ فَضْلِكَ الْعَظِيمِ، فَإِنَّكَ تَقْدِرُ وَلَا أَقْدِرُ، وَتَعْلَمُ وَلَا أَعْلَمُ، وَأَنْتَ عَلَّامُ الْغُيُوبِ، اللَّهُمَّ إِنْ كُنْتَ تَعْلَمُ أَنَّ هَذَا الْأَمْرَ (ويسمي حاجته) خَيْرٌ لِي فِي دِينِي وَمَعَاشِي وَعَاقِبَةِ أَمْرِي (أَوْ قَالَ: عَاجِلِ أَمْرِي وَآجِلِهِ) فَاقْدُرْهُ لِي وَيَسِّرْهُ لِي ثُمَّ بَارِكْ لِي فِيهِ، وَإِنْ كُنْتَ تَعْلَمُ أَنَّ هَذَا الْأَمْرَ شَرٌّ لِي فِي دِينِي وَمَعَاشِي وَعَاقِبَةِ أَمْرِي (أَوْ قَالَ: فِي عَاجِلِ أَمْرِي وَآجِلِهِ) فَاصْرِفْهُ عَنِّي وَاصْرِفْنِي عَنْهُ، وَاقْدُرْ لِيَ الْخَيْرَ حَيْثُ كَانَ ثُمَّ أَرْضِنِي بِهِ",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "صحيح البخاري",
            bookName = "كتاب التهجد / كتاب الدعوات",
            chapterName = null,
            hadithNumber = "1162",
            narrator = "جابر بن عبد الله رضي الله عنهما",
            authenticity = Authenticity.SAHIH,
            surah = null,
            verse = null,
            benefit = "كان رسول الله ﷺ يعلم أصحابه الاستخارة في الأمور كلها كما يعلمهم السورة من القرآن.",
            explanation = null,
            tags = "استخارة, توكل, خيرة, تفويض الأمر لله"
        )

        add(
            category = "hajj",
            title = "التلبية في الحج والعمرة شعار التوحيد",
            text = "لَبَّيْكَ اللَّهُمَّ لَبَّيْكَ، لَبَّيْكَ لَا شَرِيكَ لَكَ لَبَّيْكَ، إِنَّ الْحَمْدَ وَالنِّعْمَةَ لَكَ وَالْمُلْكَ، لَا شَرِيكَ لَكَ",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "صحيح البخاري وصحيح مسلم",
            bookName = "كتاب الحج",
            chapterName = null,
            hadithNumber = "البخاري (1549)، مسلم (1184)",
            narrator = "عبد الله بن عمر رضي الله عنهما",
            authenticity = Authenticity.SAHIH,
            surah = null,
            verse = null,
            benefit = "تلبية رسول الله ﷺ، ما من ملب يلبّي إلا لبى ما عن يمينه وشماله من حجر أو شجر أو مدر حتى تنقطع الأرض.",
            explanation = null,
            tags = "حج, عمرة, تلبية, توحيد"
        )

        add(
            category = "hajj",
            title = "التكبير عند استلام الحجر الأسود للطواف",
            text = "بِسْمِ اللَّهِ، وَاللَّهُ أَكْبَرُ",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "صحيح البخاري",
            bookName = "كتاب الحج",
            chapterName = null,
            hadithNumber = "1613",
            narrator = "عبد الله بن عباس رضي الله عنهما",
            authenticity = Authenticity.SAHIH,
            surah = null,
            verse = null,
            benefit = "طاف النبي ﷺ بالبيت على بعير، كلما أتى على الركن أشار إليه بشيء كان عنده وكبّر.",
            explanation = null,
            tags = "حج, عمرة, طواف, حجر أسود, تكبير"
        )

        add(
            category = "hajj",
            title = "الدعاء بين الركن اليماني والحجر الأسود",
            text = "﴿رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ﴾",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "سنن أبي داود وسنن النسائي",
            bookName = null,
            chapterName = null,
            hadithNumber = "أبو داود (1892)، وصححه الألباني",
            narrator = "عبد الله بن السائب رضي الله عنه",
            authenticity = Authenticity.SAHIH,
            surah = null,
            verse = null,
            benefit = "كان النبي ﷺ يقول بين الركنين: ربنا آتنا في الدنيا حسنة وفي الآخرة حسنة وقنا عذاب النار.",
            explanation = null,
            tags = "حج, عمرة, طواف, ركن يماني"
        )

        add(
            category = "hajj",
            title = "الذكر والدعاء على الصفا والمروة",
            text = "يقرأ: ﴿إِنَّ الصَّفَا وَالْمَرْوَةَ مِن شَعَائِرِ اللَّهِ﴾، نَبْدَأُ بِمَا بَدَأَ اللَّهُ بِهِ. ثم يستقبل القبلة ويوحد الله ويكبره ويقول: «لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ، لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ، أَنْجَزَ وَعْدَهُ، وَنَصَرَ عَبْدَهُ، وَهَزَمَ الْأَحْزَابَ وَحْدَهُ»، ثم يدعو بين ذلك (يكررها ثلاث مرات)",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "صحيح مسلم",
            bookName = "كتاب الحج",
            chapterName = "باب حجة النبي صلى الله عليه وسلم (حديث جابر الطويل)",
            hadithNumber = "1218",
            narrator = "جابر بن عبد الله رضي الله عنهما",
            authenticity = Authenticity.SAHIH,
            surah = null,
            verse = null,
            benefit = "سنة النبي ﷺ في طوافه بين الصفا والمروة ومواطن استجابة الدعاء المباركة.",
            explanation = null,
            tags = "حج, عمرة, صفا ومروة, سعي, توحيد"
        )

        add(
            category = "hajj",
            title = "خير الدعاء دعاء يوم عرفة",
            text = "لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ، وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "جامع الترمذي ومسند أحمد",
            bookName = "كتاب الدعوات",
            chapterName = null,
            hadithNumber = "الترمذي (3585)، وحسنه الألباني",
            narrator = "عبد الله بن عمرو رضي الله عنهما",
            authenticity = Authenticity.HASAN,
            surah = null,
            verse = null,
            benefit = "قال رسول الله ﷺ: «خير الدعاء دعاء يوم عرفة، وخير ما قلت أنا والنبيون من قبلي: لا إله إلا الله وحده لا شريك له...».",
            explanation = null,
            tags = "حج, عرفة, خير الدعاء, توحيد"
        )

        add(
            category = "friday",
            title = "فضل الإكثار من الصلاة على النبي ﷺ يوم الجمعة",
            text = "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ وَعَلَى آلِ مُحَمَّدٍ، كَمَا صَلَّيْتَ عَلَى إِبْرَاهِيمَ وَعَلَى آلِ إِبْرَاهِيمَ إِنَّكَ حَمِيدٌ مَجِيدٌ، اللَّهُمَّ بَارِكْ عَلَى مُحَمَّدٍ وَعَلَى آلِ مُحَمَّدٍ، كَمَا بَارَكْتَ عَلَى إِبْرَاهِيمَ وَعَلَى آلِ إِبْرَاهِيمَ إِنَّكَ حَمِيدٌ مَجِيدٌ",
            repeat = 10,
            sourceType = SourceType.HADITH,
            sourceName = "صحيح البخاري وسنن أبي داود",
            bookName = null,
            chapterName = null,
            hadithNumber = "البخاري (3370)، أبو داود (1047)، وصححه الألباني",
            narrator = "أوس بن أوس وأبو مسعود رضي الله عنهما",
            authenticity = Authenticity.SAHIH,
            surah = null,
            verse = null,
            benefit = "قال رسول الله ﷺ: «إن من أفضل أيامكم يوم الجمعة، فأكثروا علي من الصلاة فيه فإن صلاتكم معروضة علي».",
            explanation = null,
            tags = "جمعة, صلاة على النبي, الصلاة الإبراهيمية, نور وبركة"
        )

        add(
            category = "friday",
            title = "تحري ساعة الإجابة يوم الجمعة",
            text = "الإكثار من الدعاء والابتهال في آخر ساعة من نهار يوم الجمعة بعد العصر إلى غروب الشمس: «يَا حَيُّ يَا قَيُّومُ، يَا ذَا الْجَلَالِ وَالْإِكْرَامِ، أَسْأَلُكَ خَيْرَ الدُّنْيَا وَالْآخِرَةِ»",
            repeat = 1,
            sourceType = SourceType.HADITH,
            sourceName = "صحيح البخاري وصحيح مسلم وسنن أبي داود",
            bookName = null,
            chapterName = null,
            hadithNumber = "البخاري (935)، مسلم (852)، أبو داود (1048)",
            narrator = "أبو هريرة وجابر بن عبد الله رضي الله عنهم",
            authenticity = Authenticity.SAHIH,
            surah = null,
            verse = null,
            benefit = "في الجمعة ساعة لا يوافقها عبد مسلم يسأل الله فيها شيئاً إلا أعطاه إياه، والتمسوها آخر ساعة بعد العصر.",
            explanation = null,
            tags = "جمعة, ساعة الإجابة, دعاء مستجاب"
        )

        add(
            category = "quran_duas",
            title = "دعاء خيري الدنيا والآخرة والوقاية من النار",
            text = "﴿رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ﴾",
            repeat = 1,
            sourceType = SourceType.QURAN,
            sourceName = "القرآن الكريم",
            bookName = null,
            chapterName = null,
            hadithNumber = null,
            narrator = null,
            authenticity = Authenticity.QURANIC,
            surah = "سورة البقرة",
            verse = "201",
            benefit = "كان أكثر دعاء النبي ﷺ كما روى أنس بن مالك رضي الله عنه في صحيح البخاري (6389).",
            explanation = null,
            tags = "قرآن, خيري الدنيا والآخرة, وقاية من النار"
        )

        add(
            category = "quran_duas",
            title = "دعاء الثبات على الهداية والرحمة",
            text = "﴿رَبَّنَا لَا تُزِغْ قُلُوبَنَا بَعْدَ إِذْ هَدَيْتَنَا وَهَبْ لَنَا مِن لَّدُنكَ رَحْمَةً ۚ إِنَّكَ أَنتَ الْوَهَّابُ﴾",
            repeat = 1,
            sourceType = SourceType.QURAN,
            sourceName = "القرآن الكريم",
            bookName = null,
            chapterName = null,
            hadithNumber = null,
            narrator = null,
            authenticity = Authenticity.QURANIC,
            surah = "سورة آل عمران",
            verse = "8",
            benefit = "دعاء الراسخين في العلم للثبات على الصراط المستقيم.",
            explanation = null,
            tags = "قرآن, ثبات, هداية, رحمة"
        )

        add(
            category = "quran_duas",
            title = "دعاء خواتيم سورة البقرة والمغفرة والنصر",
            text = "﴿رَبَّنَا لَا تُؤَاخِذْنَا إِن نَّسِينَا أَوْ أَخْطَأْنَا ۚ رَبَّنَا وَلَا تَحْمِلْ عَلَيْنَا إِصْرًا كَمَا حَمَلْتَهُ عَلَى الَّذِينَ مِن قَبْلِنَا ۚ رَبَّنَا وَلَا تُحَمِّلْنَا مَا لَا طَاقَةَ لَنَا بِهِ ۖ وَاعْفُ عَنَّا وَاغْفِرْ لَنَا وَارْحَمْنَا ۚ أَنتَ مَوْلَانَا فَانصُرْنَا عَلَى الْقَوْمِ الْكَافِرِينَ﴾",
            repeat = 1,
            sourceType = SourceType.QURAN,
            sourceName = "القرآن الكريم",
            bookName = null,
            chapterName = null,
            hadithNumber = null,
            narrator = null,
            authenticity = Authenticity.QURANIC,
            surah = "سورة البقرة",
            verse = "286",
            benefit = "قال الله تعالى في الحديث الصحيح عند كل دعوة منها: «قد فعلت» (صحيح مسلم 126).",
            explanation = null,
            tags = "قرآن, مغفرة, عفو, نصر"
        )

        add(
            category = "quran_duas",
            title = "دعاء المغفرة وتثبيت الأقدام",
            text = "﴿رَبَّنَا اغْفِرْ لَنَا ذُنُوبَنَا وَإِسْرَافَنَا فِي أَمْرِنَا وَثَبِّتْ أَقْدَامَنَا وَانصُرْنَا عَلَى الْقَوْمِ الْكَافِرِينَ﴾",
            repeat = 1,
            sourceType = SourceType.QURAN,
            sourceName = "القرآن الكريم",
            bookName = null,
            chapterName = null,
            hadithNumber = null,
            narrator = null,
            authenticity = Authenticity.QURANIC,
            surah = "سورة آل عمران",
            verse = "147",
            benefit = "دعاء الربانيين والشهداء فآتاهم الله ثواب الدنيا وحسن ثواب الآخرة.",
            explanation = null,
            tags = "قرآن, مغفرة, ثبات, نصر"
        )

        add(
            category = "quran_duas",
            title = "دعاء أولي الألباب والاستجابة والتكفير",
            text = "﴿رَّبَّنَا إِنَّنَا سَمِعْنَا مُنَادِيًا يُنَادِي لِلإِيمَانِ أَنْ آمِنُوا بِرَبِّكُمْ فَآمَنَّا ۚ رَبَّنَا فَاغْفِرْ لَنَا ذُنُوبَنَا وَكَفِّرْ عَنَّا سَيِّئَاتِنَا وَتَوَفَّنَا مَعَ الأَبْرَارِ * رَبَّنَا وَآتِنَا مَا وَعَدتَّنَا عَلَىٰ رُسُلِكَ وَلَا تُخْزِنَا يَوْمَ الْقِيَامَةِ ۗ إِنَّكَ لَا تُخْلِفُ الْمِيعَادَ﴾",
            repeat = 1,
            sourceType = SourceType.QURAN,
            sourceName = "القرآن الكريم",
            bookName = null,
            chapterName = null,
            hadithNumber = null,
            narrator = null,
            authenticity = Authenticity.QURANIC,
            surah = "سورة آل عمران",
            verse = "193-194",
            benefit = "﴿فَاسْتَجَابَ لَهُمْ رَبُّهُمْ أَنِّي لَا أُضِيعُ عَمَلَ عَامِلٍ مِّنكُم﴾.",
            explanation = null,
            tags = "قرآن, إيمان, مغفرة, استجابة"
        )

        add(
            category = "quran_duas",
            title = "دعاء التوكل على الله والإنابة",
            text = "﴿رَّبَّنَا عَلَيْكَ تَوَكَّلْنَا وَإِلَيْكَ أَنَبْنَا وَإِلَيْكَ الْمَصِيرُ * رَبَّنَا لَا تَجْعَلْنَا فِتْنَةً لِّلَّذِينَ كَفَرُوا وَاغْفِرْ لَنَا رَبَّنَا ۖ إِنَّكَ أَنتَ الْعَزِيزُ الْحَكِيمُ﴾",
            repeat = 1,
            sourceType = SourceType.QURAN,
            sourceName = "القرآن الكريم",
            bookName = null,
            chapterName = null,
            hadithNumber = null,
            narrator = null,
            authenticity = Authenticity.QURANIC,
            surah = "سورة الممتحنة",
            verse = "4-5",
            benefit = "دعاء إبراهيم عليه السلام والذين معه في التبرؤ من الشرك والتوكل الصادق.",
            explanation = null,
            tags = "قرآن, توكل, إنابة, مغفرة"
        )

        add(
            category = "quran_duas",
            title = "دعاء سلامة الصدور من الغل لإخواننا المؤمنين",
            text = "﴿رَبَّنَا اغْفِرْ لَنَا وَلِإِخْوَانِنَا الَّذِينَ سَبَقُونَا بِالْإِيمَانِ وَلَا تَجْعَلْ فِي قُلُوبِنَا غِلًّا لِّلَّذِينَ آمَنُوا رَبَّنَا إِنَّكَ رَءُوفٌ رَّحِيمٌ﴾",
            repeat = 1,
            sourceType = SourceType.QURAN,
            sourceName = "القرآن الكريم",
            bookName = null,
            chapterName = null,
            hadithNumber = null,
            narrator = null,
            authenticity = Authenticity.QURANIC,
            surah = "سورة الحشر",
            verse = "10",
            benefit = "دعاء التابعين بإحسان لصلاح القلوب وسلامة الصدور والمحبة بين المؤمنين.",
            explanation = null,
            tags = "قرآن, إخوة, سلامة الصدر, رأفة"
        )

        add(
            category = "quran_duas",
            title = "دعاء النور التام والمغفرة",
            text = "﴿رَبَّنَا أَتْمِمْ لَنَا نُورَنَا وَاغْفِرْ لَنَا ۖ إِنَّكَ عَلَىٰ كُلِّ شَيْءٍ قَدِيرٌ﴾",
            repeat = 1,
            sourceType = SourceType.QURAN,
            sourceName = "القرآن الكريم",
            bookName = null,
            chapterName = null,
            hadithNumber = null,
            narrator = null,
            authenticity = Authenticity.QURANIC,
            surah = "سورة التحريم",
            verse = "8",
            benefit = "دعاء المؤمنين على الصراط حين يُطفأ نور المنافقين فيسألون الله تمام النور.",
            explanation = null,
            tags = "قرآن, نور, صراط, مغفرة"
        )

        add(
            category = "prophets_duas",
            title = "دعاء آدم وحواء عليهما السلام للتوبة والاعتراف",
            text = "﴿رَبَّنَا ظَلَمْنَا أَنفُسَنَا وَإِن لَّمْ تَغْفِرْ لَنَا وَتَرْحَمْنَا لَنَكُونَنَّ مِنَ الْخَاسِرِينَ﴾",
            repeat = 1,
            sourceType = SourceType.QURAN,
            sourceName = "القرآن الكريم",
            bookName = null,
            chapterName = null,
            hadithNumber = null,
            narrator = null,
            authenticity = Authenticity.QURANIC,
            surah = "سورة الأعراف",
            verse = "23",
            benefit = "الكلمات التي تلقاها آدم من ربه فتاب عليه، وهي أصل الاعتراف بالذنب والتوبة الصادقة.",
            explanation = null,
            tags = "أنبياء, آدم, توبة, رحمة"
        )

        add(
            category = "prophets_duas",
            title = "دعاء أيوب عليه السلام عند المرض والضر",
            text = "﴿أَنِّي مَسَّنِيَ الضُّرُّ وَأَنتَ أَرْحَمُ الرَّاحِمِينَ﴾",
            repeat = 1,
            sourceType = SourceType.QURAN,
            sourceName = "القرآن الكريم",
            bookName = null,
            chapterName = null,
            hadithNumber = null,
            narrator = null,
            authenticity = Authenticity.QURANIC,
            surah = "سورة الأنبياء",
            verse = "83",
            benefit = "﴿فَاسْتَجَابَ لَهُ فَكَشَفْنَا مَا بِهِ مِن ضُرٍّ وَآتَيْنَاهُ أَهْلَهُ وَمِثْلَهُم مَّعَهُمْ رَحْمَةً مِّنْ عِندِنَا وَذِكْرَىٰ لِلْعَابِدِينَ﴾.",
            explanation = null,
            tags = "أنبياء, أيوب, كشف الضر, شفاء, رحمة"
        )

        add(
            category = "prophets_duas",
            title = "دعاء موسى عليه السلام لانشراح الصدر وتيسير الأمر",
            text = "﴿رَبِّ اشْرَحْ لِي صَدْرِي * وَيَسِّرْ لِي أَمْرِي * وَاحْلُلْ عُقْدَةً مِّن لِّسَانِي * يَفْقَهُوا قَوْلِي﴾",
            repeat = 1,
            sourceType = SourceType.QURAN,
            sourceName = "القرآن الكريم",
            bookName = null,
            chapterName = null,
            hadithNumber = null,
            narrator = null,
            authenticity = Authenticity.QURANIC,
            surah = "سورة طه",
            verse = "25-28",
            benefit = "دعاء نبي الله موسى عند تكليفه بالرسالة؛ يفتح مغاليق الصدور وييسر عسير الأمور والخطاب.",
            explanation = null,
            tags = "أنبياء, موسى, انشراح الصدر, تيسير"
        )

        add(
            category = "prophets_duas",
            title = "دعاء موسى عليه السلام عند الفقر والحاجة",
            text = "﴿رَبِّ إِنِّي لِمَا أَنزَلْتَ إِلَيَّ مِنْ خَيْرٍ فَقِيرٌ﴾",
            repeat = 1,
            sourceType = SourceType.QURAN,
            sourceName = "القرآن الكريم",
            bookName = null,
            chapterName = null,
            hadithNumber = null,
            narrator = null,
            authenticity = Authenticity.QURANIC,
            surah = "سورة القصص",
            verse = "24",
            benefit = "دعا به موسى وهو وحيد طريد في مدين، فرزقه الله المأوى والعمل والزوجة الصالحة والأمن.",
            explanation = null,
            tags = "أنبياء, موسى, افتقار, رزق, فرج"
        )

        add(
            category = "prophets_duas",
            title = "دعاء إبراهيم وإسماعيل عليهما السلام لقبول العمل",
            text = "﴿رَبَّنَا تَقَبَّلْ مِنَّا ۖ إِنَّكَ أَنتَ السَّمِيعُ الْعَلِيمُ * رَبَّنَا وَاجْعَلْنَا مُسْلِمَيْنِ لَكَ وَمِن ذُرِّيَّتِنَا أُمَّةً مُّسْلِمَةً لَّكَ وَأَرِنَا مَنَاسِكَنَا وَتُبْ عَلَيْنَا ۖ إِنَّكَ أَنتَ التَّوَّابُ الرَّحِيمُ﴾",
            repeat = 1,
            sourceType = SourceType.QURAN,
            sourceName = "القرآن الكريم",
            bookName = null,
            chapterName = null,
            hadithNumber = null,
            narrator = null,
            authenticity = Authenticity.QURANIC,
            surah = "سورة البقرة",
            verse = "127-128",
            benefit = "دعاء خليل الرحمن إبراهيم وابنه إسماعيل وهما يرفعان القواعد من البيت الحرام لقبول الطاعات.",
            explanation = null,
            tags = "أنبياء, إبراهيم, إسماعيل, قبول العمل"
        )

        add(
            category = "prophets_duas",
            title = "دعاء زكريا عليه السلام لطلب الذرية الصالحة",
            text = "﴿رَبِّ لَا تَذَرْنِي فَرْدًا وَأَنتَ خَيْرُ الْوَارِثِينَ﴾",
            repeat = 1,
            sourceType = SourceType.QURAN,
            sourceName = "القرآن الكريم",
            bookName = null,
            chapterName = null,
            hadithNumber = null,
            narrator = null,
            authenticity = Authenticity.QURANIC,
            surah = "سورة الأنبياء",
            verse = "89",
            benefit = "﴿فَاسْتَجَابَ لَهُ وَوَهَبْنَا لَهُ يَحْيَىٰ وَأَصْلَحْنَا لَهُ زَوْجَهُ﴾.",
            explanation = null,
            tags = "أنبياء, زكريا, ذرية صالحة, استجابة"
        )

        add(
            category = "prophets_duas",
            title = "دعاء خاتم الأنبياء محمد ﷺ لمدخل الصدق والنصر",
            text = "﴿رَّبِّ أَدْخِلْنِي مُدْخَلَ صِدْقٍ وَأَخْرِجْنِي مُخْرَجَ صِدْقٍ وَاجْعَل لِّي مِن لَّدُنكَ سُلْطَانًا نَّصِيرًا﴾",
            repeat = 1,
            sourceType = SourceType.QURAN,
            sourceName = "القرآن الكريم",
            bookName = null,
            chapterName = null,
            hadithNumber = null,
            narrator = null,
            authenticity = Authenticity.QURANIC,
            surah = "سورة الإسراء",
            verse = "80",
            benefit = "أمر الله به نبيه محمداً ﷺ عند هجرته وفتوحاته ليكون أمره كله صدقاً وتأييداً ونصراً.",
            explanation = null,
            tags = "أنبياء, النبي محمد, مدخل صدق, نصر"
        )

        add(
            category = "prophets_duas",
            title = "دعاء طلب زيادة العلم",
            text = "﴿وَقُل رَّبِّ زِدْنِي عِلْمًا﴾",
            repeat = 1,
            sourceType = SourceType.QURAN,
            sourceName = "القرآن الكريم",
            bookName = null,
            chapterName = null,
            hadithNumber = null,
            narrator = null,
            authenticity = Authenticity.QURANIC,
            surah = "سورة طه",
            verse = "114",
            benefit = "لم يأمر الله نبيه ﷺ بطلب الزيادة من شيء إلا من العلم لعظم شرفه وفضله.",
            explanation = null,
            tags = "أنبياء, علم, هداية, بصيرة"
        )

        idCounter = AdditionalDuaBooksData.appendBookCollections(startId = idCounter, list = list)
        idCounter = UserCuratedDuasData.appendUserCuratedCollection(startId = idCounter, list = list)

        return list
    }
}
