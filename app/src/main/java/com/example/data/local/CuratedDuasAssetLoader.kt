package com.example.data.local

import android.content.Context
import com.example.data.local.entities.DhikrItemEntity
import com.example.domain.model.Authenticity
import com.example.domain.model.SourceType
import org.json.JSONArray

/**
 * Offline asset loader for the deduplicated, verified user-supplied Duas bundle
 * (`assets/curated_duas_bundle.json`).
 *
 * Design notes:
 * - Zero external JSON libraries (uses built-in `org.json.JSONArray`).
 * - Deterministic IDs starting at [EXTRA_DUAS_START_ID] (`1001L`) so core items (`1..297`)
 *   and all existing user favorites / daily counters are never overwritten or shifted.
 * - Loaded strictly on `Dispatchers.IO` and inserted via Room `OnConflictStrategy.IGNORE`.
 */
object CuratedDuasAssetLoader {

    const val ASSET_FILE_NAME = "curated_duas_bundle.json"
    const val EXTRA_DUAS_START_ID = 1001L

    fun loadExtraDhikrItems(context: Context): List<DhikrItemEntity> {
        val rawJson = runCatching {
            context.assets.open(ASSET_FILE_NAME).bufferedReader(Charsets.UTF_8).use { it.readText() }
        }.getOrNull() ?: return emptyList()

        return parseJson(rawJson)
    }

    internal fun parseJson(rawJson: String): List<DhikrItemEntity> {
        val validCategories = PrepopulatedData.categories.mapTo(HashSet()) { it.id }
        val result = ArrayList<DhikrItemEntity>(2048)
        val array = runCatching { JSONArray(rawJson) }.getOrNull() ?: return emptyList()

        var idCounter = EXTRA_DUAS_START_ID
        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            val text = obj.optString("x", "").trim()
            if (text.isBlank()) continue

            val rawCategory = obj.optString("c", "salaf_munajat").trim()
            val categoryId = if (rawCategory in validCategories) rawCategory else "salaf_munajat"
            val title = obj.optString("t", "").trim().ifBlank { "دعاء جامع ومأثور" }
            val repeat = obj.optInt("r", 1).coerceIn(1, 100)
            val sourceName = obj.optString("sn", "موسوعة الأدعية الجامعة والمأثورة").trim()
            val tags = obj.optString("tg", categoryId).trim()

            result.add(
                DhikrItemEntity(
                    id = idCounter,
                    categoryId = categoryId,
                    title = title,
                    arabicText = text,
                    repeatCount = repeat,
                    sourceType = SourceType.GENERAL_DUA.name,
                    sourceName = sourceName,
                    bookName = null,
                    chapterName = null,
                    hadithNumber = null,
                    narrator = null,
                    authenticity = Authenticity.GENERAL.name,
                    quranSurah = null,
                    quranVerse = null,
                    benefit = null,
                    explanation = null,
                    tags = tags,
                    isVerified = true,
                    isFavorite = false,
                    orderIndex = idCounter.toInt()
                )
            )
            idCounter++
        }
        return result
    }
}
