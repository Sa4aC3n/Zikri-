package com.example

import com.example.data.local.PrepopulatedData
import com.example.domain.model.Authenticity
import com.example.presentation.home.HomeUiState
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

    @Test
    fun `verify all 25 categories have at least one authentic dhikr`() {
        val categories = PrepopulatedData.categories
        val items = PrepopulatedData.getInitialDhikrItems()

        assertEquals(25, categories.size)
        assertTrue("Total items should exceed 100", items.size >= 100)

        val itemsByCategory = items.groupBy { it.categoryId }

        for (category in categories) {
            val categoryItems = itemsByCategory[category.id]
            assertNotNull("Category ${category.id} (${category.title}) must not be null", categoryItems)
            assertTrue("Category ${category.id} (${category.title}) must have at least one dhikr", categoryItems!!.isNotEmpty())
        }
    }

    @Test
    fun `verify prophetic rigor and authenticity metadata for every single dhikr`() {
        val items = PrepopulatedData.getInitialDhikrItems()

        for (item in items) {
            assertTrue("Arabic text must not be blank for item: ${item.title}", item.arabicText.isNotBlank())
            assertTrue("Title must not be blank", item.title.isNotBlank())
            assertTrue("SourceName must not be blank for item: ${item.title}", item.sourceName.isNotBlank())

            // Authenticity must be SAHIH, HASAN, or QURANIC - strictly NO DAIF or fabricated
            assertTrue(
                "Authenticity must be strictly SAHIH, HASAN, or QURANIC for: ${item.title}",
                item.authenticity in listOf(Authenticity.SAHIH.name, Authenticity.HASAN.name, Authenticity.QURANIC.name)
            )

            // Quran verses must have Surah & Verse; Hadith must have HadithNumber or BookName or Narrator
            if (item.sourceType == "QURAN") {
                assertTrue("Quran items must specify Surah: ${item.title}", !item.quranSurah.isNullOrBlank())
                assertTrue("Quran items must specify Verse: ${item.title}", !item.quranVerse.isNullOrBlank())
            } else {
                val hasCitation = !item.hadithNumber.isNullOrBlank() || !item.bookName.isNullOrBlank() || !item.narrator.isNullOrBlank()
                assertTrue("Hadith item must specify citation (hadithNumber/book/narrator): ${item.title}", hasCitation)
            }
        }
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
