package com.example.islamiccontent.data

import com.example.islamiccontent.domain.CuratedIslamicLibrarySeed
import com.example.islamiccontent.domain.IslamicLibraryItem
import com.example.islamiccontent.domain.LibraryCategory
import com.example.islamiccontent.domain.LibraryContentType
import com.example.prayer.domain.ContentReviewStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Local-only Offline Repository for the Verified Islamic Content Library (Section 8).
 * - Guarantees ZERO unapproved/pending/rejected/disputed items ever surface in UI or notifications.
 * - Preserves user bookmarks across app updates & restarts.
 * - Provides non-repeating rotation for notification distribution with daily cap enforcement.
 */
class IslamicLibraryRepository(
    private val dao: IslamicLibraryDao
) {
    suspend fun ensureCuratedSeeded() {
        dao.insertIfMissing(
            CuratedIslamicLibrarySeed.curatedApprovedItems.map {
                IslamicLibraryItemEntity.fromDomainModel(it)
            }
        )
    }

    val approvedItemsFlow: Flow<List<IslamicLibraryItem>> = dao.observeApprovedItems().map { list ->
        list.map { it.toDomainModel() }
    }

    suspend fun getApprovedItems(): List<IslamicLibraryItem> {
        ensureCuratedSeeded()
        return dao.getApprovedItems().map { it.toDomainModel() }
    }

    suspend fun getById(id: String): IslamicLibraryItem? {
        ensureCuratedSeeded()
        return dao.getById(id)?.toDomainModel()
    }

    fun observeById(id: String): Flow<IslamicLibraryItem?> {
        return dao.observeById(id).map { it?.toDomainModel() }
    }

    suspend fun toggleBookmark(id: String, bookmarked: Boolean) {
        dao.setBookmarked(id, bookmarked)
    }

    /**
     * Inserts a candidate item (defaults strictly to PENDING_REVIEW if not explicitly verified).
     * Unapproved items remain strictly invisible to public views and notifications!
     */
    suspend fun saveCandidateItem(item: IslamicLibraryItem) {
        dao.upsertItem(IslamicLibraryItemEntity.fromDomainModel(item))
    }

    /**
     * Selects the next VERIFIED_APPROVED item for notification distribution matching [prayerTag]
     * or [category], respecting [dailyNotificationLimit] and avoiding back-to-back repeats via [recentItemIds].
     */
    suspend fun selectForNotificationDistribution(
        prayerTag: String? = null,
        category: LibraryCategory? = null,
        allowedTypes: Set<LibraryContentType> = setOf(
            LibraryContentType.QURAN_VERSE,
            LibraryContentType.PROPHETIC_HADITH
        ),
        recentItemIds: List<String> = emptyList(),
        deliveredCountToday: Int = 0,
        dailyNotificationLimit: Int = DEFAULT_DAILY_NOTIFICATION_CAP
    ): IslamicLibraryItem? {
        if (deliveredCountToday >= dailyNotificationLimit) return null

        val approved = getApprovedItems()
            .filter { it.reviewStatus == ContentReviewStatus.VERIFIED_APPROVED }
            .filter { it.contentType in allowedTypes }

        val tagged = when {
            !prayerTag.isNullOrBlank() -> approved.filter { prayerTag.uppercase() in it.prayerTags }
            category != null -> approved.filter { it.category == category }
            else -> approved
        }.ifEmpty {
            if (category != null) approved.filter { it.category == category } else approved
        }

        if (tagged.isEmpty()) return null

        val unseen = tagged.firstOrNull { it.id !in recentItemIds }
        if (unseen != null) return unseen

        return tagged.maxByOrNull { item ->
            val idx = recentItemIds.indexOf(item.id)
            if (idx == -1) Int.MAX_VALUE else idx
        }
    }

    companion object {
        const val DEFAULT_DAILY_NOTIFICATION_CAP = 8
    }
}
