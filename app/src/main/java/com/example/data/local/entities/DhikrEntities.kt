package com.example.data.local.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.domain.model.Authenticity
import com.example.domain.model.DhikrItem
import com.example.domain.model.SourceType

@Entity(
    tableName = "dhikr_items",
    indices = [
        Index(value = ["categoryId"]),
        Index(value = ["isFavorite"]),
        Index(value = ["title"]),
        Index(value = ["sourceName"])
    ]
)
data class DhikrItemEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val categoryId: String,
    val title: String,
    val arabicText: String,
    val transliteration: String? = null,
    val meaning: String? = null,
    val repeatCount: Int = 1,
    val sourceType: String = SourceType.HADITH.name,
    val sourceName: String,
    val bookName: String? = null,
    val chapterName: String? = null,
    val hadithNumber: String? = null,
    val narrator: String? = null,
    val authenticity: String = Authenticity.SAHIH.name,
    val quranSurah: String? = null,
    val quranVerse: String? = null,
    val explanation: String? = null,
    val benefit: String? = null,
    val tags: String = "",
    val isVerified: Boolean = true,
    val verificationNotes: String? = null,
    val isFavorite: Boolean = false,
    val orderIndex: Int = 0
) {
    fun toDomainModel(completedCount: Int = 0): DhikrItem {
        return DhikrItem(
            id = id,
            categoryId = categoryId,
            title = title,
            arabicText = arabicText,
            transliteration = transliteration,
            meaning = meaning,
            repeatCount = repeatCount,
            sourceType = try { SourceType.valueOf(sourceType) } catch (e: Exception) { SourceType.HADITH },
            sourceName = sourceName,
            bookName = bookName,
            chapterName = chapterName,
            hadithNumber = hadithNumber,
            narrator = narrator,
            authenticity = try { Authenticity.valueOf(authenticity) } catch (e: Exception) { Authenticity.SAHIH },
            quranSurah = quranSurah,
            quranVerse = quranVerse,
            explanation = explanation,
            benefit = benefit,
            tags = if (tags.isBlank()) emptyList() else tags.split(",").map { it.trim() },
            isVerified = isVerified,
            verificationNotes = verificationNotes,
            isFavorite = isFavorite,
            completedTodayCount = completedCount
        )
    }
}

@Entity(
    tableName = "daily_counters",
    primaryKeys = ["dateString", "dhikrId"]
)
data class DailyCounterEntity(
    val dateString: String,
    val dhikrId: Long,
    val currentCount: Int,
    val isCompleted: Boolean,
    val lastUpdated: Long = System.currentTimeMillis()
)

@Entity(tableName = "user_daily_records")
data class UserDailyRecordEntity(
    @PrimaryKey
    val dateString: String,
    val totalCount: Int = 0,
    val morningCompleted: Boolean = false,
    val eveningCompleted: Boolean = false,
    val sleepCompleted: Boolean = false,
    val istighfarCount: Int = 0,
    val salawatCount: Int = 0
)
