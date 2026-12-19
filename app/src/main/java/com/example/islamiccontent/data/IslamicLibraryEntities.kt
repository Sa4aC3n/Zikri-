package com.example.islamiccontent.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.islamiccontent.domain.IslamicLibraryItem
import com.example.islamiccontent.domain.LibraryCategory
import com.example.islamiccontent.domain.LibraryContentType
import com.example.prayer.domain.ContentReviewStatus

@Entity(
    tableName = "islamic_library_items",
    indices = [
        Index(value = ["reviewStatus"]),
        Index(value = ["contentType"]),
        Index(value = ["categoryId"])
    ]
)
data class IslamicLibraryItemEntity(
    @PrimaryKey
    val id: String,
    val contentType: String,
    val categoryId: String,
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
    /** Strictly defaults to PENDING_REVIEW — never auto-approved. */
    val reviewStatus: String = ContentReviewStatus.PENDING_REVIEW.id,
    val reviewedDateIso: String = "",
    val reviewerId: String = "",
    val prayerTagsCsv: String = "",
    val isBookmarked: Boolean = false
) {
    fun toDomainModel(): IslamicLibraryItem = IslamicLibraryItem(
        id = id,
        contentType = LibraryContentType.fromId(contentType),
        category = LibraryCategory.fromId(categoryId),
        titleAr = titleAr,
        fullTextAr = fullTextAr,
        notificationPreviewAr = notificationPreviewAr,
        narratorAr = narratorAr,
        muhaddithAr = muhaddithAr,
        speakerNameAr = speakerNameAr,
        sourceBookAr = sourceBookAr,
        volumeOrNumberAr = volumeOrNumberAr,
        rulingAr = rulingAr,
        takhrijAr = takhrijAr,
        referenceUrl = referenceUrl,
        reviewStatus = ContentReviewStatus.fromId(reviewStatus),
        reviewedDateIso = reviewedDateIso,
        reviewerId = reviewerId,
        prayerTags = prayerTagsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet(),
        isBookmarked = isBookmarked
    )

    companion object {
        fun fromDomainModel(model: IslamicLibraryItem): IslamicLibraryItemEntity = IslamicLibraryItemEntity(
            id = model.id,
            contentType = model.contentType.id,
            categoryId = model.category.id,
            titleAr = model.titleAr,
            fullTextAr = model.fullTextAr,
            notificationPreviewAr = model.notificationPreviewAr,
            narratorAr = model.narratorAr,
            muhaddithAr = model.muhaddithAr,
            speakerNameAr = model.speakerNameAr,
            sourceBookAr = model.sourceBookAr,
            volumeOrNumberAr = model.volumeOrNumberAr,
            rulingAr = model.rulingAr,
            takhrijAr = model.takhrijAr,
            referenceUrl = model.referenceUrl,
            reviewStatus = model.reviewStatus.id,
            reviewedDateIso = model.reviewedDateIso,
            reviewerId = model.reviewerId,
            prayerTagsCsv = model.prayerTags.joinToString(","),
            isBookmarked = model.isBookmarked
        )
    }
}
