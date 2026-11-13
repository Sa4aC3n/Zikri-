package com.example

import com.example.data.local.PrepopulatedData
import com.example.domain.model.Authenticity
import com.example.domain.model.SourceType
import com.example.presentation.home.HomeUiState
import com.example.presentation.home.getCategoryEmoji
import com.example.presentation.home.getCurrentContextualWird
import com.example.presentation.sebha.SebhaUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DhikrDatabaseAndViewModelTest {

    private fun stripTashkeel(text: String): String {
        return text.replace(Regex("[\\u064B-\\u0652\\u0670\\u0617-\\u061A]"), "")
    }

    private fun normalizeArabicForDedup(text: String): String {
        return stripTashkeel(text)
            .replace(Regex("[﴿﴾«»()\\[\\].,،؛:!؟\\s\\-ـ]"), "")
            .trim()
    }

    @Test
    fun `verify all 33 categories have at least one authentic dhikr and unique emoji`() {
        val categories = PrepopulatedData.categories
        val items = PrepopulatedData.getInitialDhikrItems()

        assertEquals(33, categories.size)
        assertTrue("Total items should exceed 190 (was ${items.size})", items.size >= 190)

        val itemsByCategory = items.groupBy { it.categoryId }

        for (category in categories) {
            val categoryItems = itemsByCategory[category.id]
            assertNotNull("Category ${category.id} (${category.title}) must not be null", categoryItems)
            assertTrue("Category ${category.id} (${category.title}) must have at least one dhikr", categoryItems!!.isNotEmpty())
            assertTrue("Category ${category.id} must have dedicated emoji", getCategoryEmoji(category.id) != "🌿")
        }

        // Every item must belong to a declared category
        val declaredIds = categories.map { it.id }.toSet()
        for (item in items) {
            assertTrue("Item '${item.title}' references unknown category '${item.categoryId}'", item.categoryId in declaredIds)
        }
    }

    @Test
    fun `verify prophetic rigor and authenticity metadata for every single dhikr`() {
        val items = PrepopulatedData.getInitialDhikrItems()

        for (item in items) {
            assertTrue("Arabic text must not be blank for item: ${item.title}", item.arabicText.isNotBlank())
            assertTrue("Title must not be blank", item.title.isNotBlank())
            assertTrue("SourceName must not be blank for item: ${item.title}", item.sourceName.isNotBlank())
            assertTrue("Item must be marked verified: ${item.title}", item.isVerified)

            // Authenticity must be SAHIH, HASAN, QURANIC, MUTHAR, or GENERAL - strictly NO DAIF
            assertTrue(
                "Authenticity must NEVER be DAIF (${item.authenticity}) for: ${item.title}",
                item.authenticity in listOf(
                    Authenticity.SAHIH.name,
                    Authenticity.HASAN.name,
                    Authenticity.QURANIC.name,
                    Authenticity.MUTHAR.name,
                    Authenticity.GENERAL.name
                )
            )

            // Strict provenance rules per SourceType
            when (item.sourceType) {
                SourceType.QURAN.name -> {
                    assertEquals("QURAN item must have QURANIC authenticity: ${item.title}", Authenticity.QURANIC.name, item.authenticity)
                    assertTrue("Quran items must specify Surah: ${item.title}", !item.quranSurah.isNullOrBlank())
                    assertTrue("Quran items must specify Verse: ${item.title}", !item.quranVerse.isNullOrBlank())
                }
                SourceType.HADITH.name -> {
                    assertTrue(
                        "HADITH item must be SAHIH or HASAN: ${item.title}",
                        item.authenticity in listOf(Authenticity.SAHIH.name, Authenticity.HASAN.name)
                    )
                    val hasCitation = !item.hadithNumber.isNullOrBlank() || !item.bookName.isNullOrBlank() || !item.narrator.isNullOrBlank()
                    assertTrue("Hadith item must specify citation (hadithNumber/book/narrator): ${item.title}", hasCitation)
                }
                SourceType.ATHAR.name -> {
                    assertEquals("ATHAR item must have MUTHAR authenticity: ${item.title}", Authenticity.MUTHAR.name, item.authenticity)
                }
                SourceType.GENERAL_DUA.name -> {
                    assertEquals("GENERAL_DUA item must have GENERAL authenticity: ${item.title}", Authenticity.GENERAL.name, item.authenticity)
                }
                else -> error("Unexpected sourceType '${item.sourceType}' on item: ${item.title}")
            }
        }
    }

    @Test
    fun `verify unique sequential ids zero duplicate texts and zero spam artifacts`() {
        val items = PrepopulatedData.getInitialDhikrItems()

        val expectedIds = (1L..items.size.toLong()).toList()
        assertEquals("IDs must be strictly sequential 1..${items.size}", expectedIds, items.map { it.id })

        val seenTitles = mutableSetOf<String>()
        val seenPerCategoryTexts = mutableSetOf<Pair<String, String>>()
        val legacyTexts = items.filter { it.id < 120L }.map { normalizeArabicForDedup(it.arabicText) }.toSet()
        val seenBookTexts = mutableSetOf<String>()
        val forbiddenTokens = listOf("أرسلها", "ارسلها", "انشرها", "لمرسلها", "كشكه", "mit3mr", ".....", "____")

        for (item in items) {
            val normTitle = normalizeArabicForDedup(item.title)
            assertTrue("Duplicate normalized title detected: ${item.title}", seenTitles.add(normTitle))

            val normText = normalizeArabicForDedup(item.arabicText)
            assertTrue(
                "Duplicate arabicText within category '${item.categoryId}' for id=${item.id} (${item.title})",
                seenPerCategoryTexts.add(item.categoryId to normText)
            )
            if (item.id >= 120L) {
                assertFalse(
                    "Newly integrated book item id=${item.id} (${item.title}) duplicates legacy PrepopulatedData text",
                    normText in legacyTexts
                )
                assertTrue(
                    "Duplicate normalized arabicText among book items id=${item.id} (${item.title})",
                    seenBookTexts.add(normText)
                )
            }

            val fullContent = stripTashkeel("${item.title} ${item.arabicText} ${item.benefit.orEmpty()} ${item.sourceName}")
            for (token in forbiddenTokens) {
                assertFalse(
                    "Forbidden chain-letter/placeholder token '$token' found in item: ${item.title}",
                    fullContent.contains(token, ignoreCase = true)
                )
            }
        }
    }

    @Test
    fun `verify curated dua book categories exist and hold expected entries`() {
        val items = PrepopulatedData.getInitialDhikrItems()
        val requiredCategories = listOf(
            "jawami_duas", "praise_salawat", "guidance_heart",
            "knowledge_goodness", "arafah", "laylat_alqadr",
            "deceased", "salaf_munajat"
        )
        for (cat in requiredCategories) {
            assertTrue("Expected category '$cat' to contain curated items", items.any { it.categoryId == cat })
        }
        assertTrue(items.any { it.categoryId == "laylat_alqadr" && stripTashkeel(it.arabicText).contains("تحب العفو") })
        assertTrue(items.any { it.categoryId == "deceased" && stripTashkeel(it.arabicText).contains("واغسله بالماء والثلج") })
        assertTrue(items.any { it.categoryId == "arafah" && stripTashkeel(it.arabicText).contains("لا إله إلا الله وحده لا شريك له") })
    }

    @Test
    fun `verify food and sneezing categories exist and contain correct adhkar`() {
        val items = PrepopulatedData.getInitialDhikrItems()

        val foodItems = items.filter { it.categoryId == "food" }
        assertTrue("Food category must contain adhkar", foodItems.isNotEmpty())
        assertTrue("Must contain Basmalah before eating", foodItems.any { it.title.contains("التسمية") })
        assertTrue("Must contain Hamd after eating", foodItems.any { it.title.contains("الحمد بعد") })

        val sneezingItems = items.filter { it.categoryId == "sneezing" }
        assertTrue("Sneezing category must contain adhkar", sneezingItems.isNotEmpty())
        assertTrue("Must contain Hamd for sneezer", sneezingItems.any { it.title.contains("حمد العاطس") })
        assertTrue("Must contain Tashmeet", sneezingItems.any { it.title.contains("تشميت") })
        assertTrue("Must contain answer to Tashmeet", sneezingItems.any { it.title.contains("جواب العاطس") })
    }

    @Test
    fun `verify night wake dhikr is present in wake_up category`() {
        val items = PrepopulatedData.getInitialDhikrItems()
        val wakeItems = items.filter { it.categoryId == "wake_up" }
        assertTrue(
            "Must contain man ta'arra min al-layl (Bukhari 1154)",
            wakeItems.any { stripTashkeel(it.title).contains("تعار") || it.hadithNumber?.contains("1154") == true }
        )
    }

    @Test
    fun `verify restroom and home supplications are present`() {
        val items = PrepopulatedData.getInitialDhikrItems()

        val restroomItems = items.filter { it.categoryId == "restroom" }
        assertTrue(restroomItems.any { stripTashkeel(it.arabicText).contains("الخبث والخبائث") })
        assertTrue(restroomItems.any { stripTashkeel(it.arabicText).contains("غفرانك") })

        val homeItems = items.filter { it.categoryId == "home" }
        assertTrue(homeItems.any { stripTashkeel(it.arabicText).contains("توكلت على الله") })
        assertTrue(homeItems.any { it.title.contains("دخول") })
    }

    @Test
    fun `verify home ui state does not use fake or mock progress values`() {
        val state = HomeUiState()
        assertEquals("Initial progress must start at 0f (no fake progress)", 0f, state.dailyGoalProgress, 0.001f)
        assertFalse(state.isSearching)
        assertTrue(state.searchResults.isEmpty())
    }

    @Test
    fun `verify smart time contextual wird returns valid authentic period data`() {
        val wird = getCurrentContextualWird()
        assertNotNull(wird)
        assertTrue(wird.title.isNotBlank())
        assertTrue(wird.subtitle.isNotBlank())
        assertTrue(wird.categoryId.isNotBlank())
        assertTrue(wird.categoryTitle.isNotBlank())
        assertTrue(wird.iconEmoji.isNotBlank())
        assertTrue(wird.timeBadge.isNotBlank())
    }

    @Test
    fun `verify digital sebha state holds authentic presets and clean zero initial counts`() {
        val sebhaState = SebhaUiState()
        assertEquals(0, sebhaState.sessionCount)
        assertEquals(0, sebhaState.lapCount)
        assertEquals(0, sebhaState.totalSessionCount)
        assertEquals(33, sebhaState.targetCount)
        assertFalse(sebhaState.showCelebration)
        assertTrue("Sebha presets must be at least 8 items", sebhaState.presets.size >= 8)
        assertTrue("Presets must contain SubhanAllah", sebhaState.presets.any { stripTashkeel(it).contains("سبحان الله") })
        assertTrue("Presets must contain Alhamdulillah", sebhaState.presets.any { stripTashkeel(it).contains("الحمد لله") })
        assertTrue("Presets must contain Istighfar", sebhaState.presets.any { stripTashkeel(it).contains("استغفر") || stripTashkeel(it).contains("أستغفر") })
    }

    @Test
    fun `verify spiritual palettes configuration has 5 distinct themes with glow colors`() {
        val palettes = com.example.presentation.settings.spiritualPalettes
        assertEquals(5, palettes.size)
        assertTrue(palettes.any { it.id == "EMERALD" })
        assertTrue(palettes.any { it.id == "GOLD" })
        assertTrue(palettes.any { it.id == "SAPPHIRE" })
        assertTrue(palettes.any { it.id == "ROSE" })
        assertTrue(palettes.any { it.id == "TURQUOISE" })
    }
}
