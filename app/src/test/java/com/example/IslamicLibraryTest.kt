package com.example

import android.app.Application
import android.os.Looper
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.islamiccontent.data.IslamicLibraryRepository
import com.example.islamiccontent.domain.CuratedIslamicLibrarySeed
import com.example.islamiccontent.domain.IslamicLibraryItem
import com.example.islamiccontent.domain.LibraryCategory
import com.example.islamiccontent.domain.LibraryContentType
import com.example.islamiccontent.presentation.IslamicLibraryDetailScreen
import com.example.islamiccontent.presentation.IslamicLibraryScreen
import com.example.islamiccontent.presentation.IslamicLibraryViewModel
import com.example.prayer.domain.ContentReviewStatus
import com.example.ui.theme.ZikriTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class IslamicLibraryTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var app: Application
    private lateinit var db: AppDatabase
    private lateinit var repository: IslamicLibraryRepository

    @Before
    fun setUp() {
        app = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(app, AppDatabase::class.java)
            .allowMainThreadQueries()
            .setQueryExecutor(Runnable::run)
            .setTransactionExecutor(Runnable::run)
            .build()
        repository = IslamicLibraryRepository(db.islamicLibraryDao())
    }

    @After
    fun tearDown() {
        db.close()
    }

    private fun awaitCondition(timeoutMs: Long = 10_000L, condition: () -> Boolean) {
        composeRule.waitUntil(timeoutMillis = timeoutMs) {
            shadowOf(Looper.getMainLooper()).idle()
            condition()
        }
    }

    @Test
    fun `curated offline library covers all 5 types all 17 categories and enforces strict attribution provenance`() {
        val items = CuratedIslamicLibrarySeed.curatedApprovedItems
        assertEquals(35, items.size)

        // All 5 content types present
        val typesPresent = items.map { it.contentType }.toSet()
        assertEquals(LibraryContentType.entries.toSet(), typesPresent)

        // All 17 Section 8 categories present
        val categoriesPresent = items.map { it.category }.toSet()
        assertEquals(LibraryCategory.entries.toSet(), categoriesPresent)

        // Unique IDs
        assertEquals(items.size, items.map { it.id }.toSet().size)

        items.forEach { item ->
            assertEquals("Seed item ${item.id} must be VERIFIED_APPROVED", ContentReviewStatus.VERIFIED_APPROVED, item.reviewStatus)
            assertTrue("Missing titleAr for ${item.id}", item.titleAr.isNotBlank())
            assertTrue("Missing fullTextAr for ${item.id}", item.fullTextAr.isNotBlank())
            assertTrue("Missing notificationPreviewAr for ${item.id}", item.notificationPreviewAr.isNotBlank())
            assertTrue("Missing sourceBookAr for ${item.id}", item.sourceBookAr.isNotBlank())
            assertTrue("Missing volumeOrNumberAr for ${item.id}", item.volumeOrNumberAr.isNotBlank())
            assertTrue("Missing rulingAr for ${item.id}", item.rulingAr.isNotBlank())
            assertTrue("Missing takhrijAr for ${item.id}", item.takhrijAr.isNotBlank())
            assertTrue("Missing referenceUrl for ${item.id}", item.referenceUrl.startsWith("https://"))
            assertTrue("Missing reviewedDateIso for ${item.id}", item.reviewedDateIso.isNotBlank())
            assertTrue("Missing reviewerId for ${item.id}", item.reviewerId.isNotBlank())

            when (item.contentType) {
                LibraryContentType.QURAN_VERSE -> {
                    assertTrue("Quran verse ${item.id} must reference KSU", item.referenceUrl.contains("quran.ksu.edu.sa"))
                    assertTrue("Quran verse ${item.id} must preserve verbatim brackets", item.fullTextAr.contains("﴿") && item.fullTextAr.contains("﴾"))
                    assertNull("Quran verse must not set narratorAr", item.narratorAr)
                }

                LibraryContentType.PROPHETIC_HADITH -> {
                    assertTrue("Hadith ${item.id} must have narratorAr", !item.narratorAr.isNullOrBlank())
                    assertTrue("Hadith ${item.id} must have muhaddithAr", !item.muhaddithAr.isNullOrBlank())
                    assertTrue("Hadith ${item.id} must have authentic ruling", item.rulingAr.contains("صحيح"))
                    assertTrue("Hadith ${item.id} must reference dorar.net", item.referenceUrl.contains("dorar.net"))
                }

                LibraryContentType.SAHABA_ATHAR,
                LibraryContentType.TABIIN_ATHAR,
                LibraryContentType.SCHOLAR_QUOTE -> {
                    assertTrue("Non-hadith ${item.id} must have speakerNameAr", !item.speakerNameAr.isNullOrBlank())
                    assertNull("Non-hadith ${item.id} must NOT have prophetic narratorAr", item.narratorAr)
                    assertNull("Non-hadith ${item.id} must NOT have muhaddithAr", item.muhaddithAr)
                    assertFalse(
                        "Non-hadith ${item.id} must NEVER be attributed as 'قال رسول الله'",
                        item.fullTextAr.contains("قال رسول الله") || item.fullTextAr.contains("قالَ رسولُ اللهِ")
                    )
                }
            }
        }
    }

    @Test
    fun `unapproved items default to PENDING_REVIEW and are strictly excluded from queries and notification distribution`() = runBlocking {
        repository.ensureCuratedSeeded()

        // Default constructor MUST be PENDING_REVIEW (never auto-approved!)
        val pendingItem = IslamicLibraryItem(
            id = "candidate_pending_1",
            contentType = LibraryContentType.PROPHETIC_HADITH,
            category = LibraryCategory.VIRTUE_OF_FAJR,
            titleAr = "عنصر قيد المراجعة",
            fullTextAr = "نص قيد المراجعة لم يُعتمد بعد",
            notificationPreviewAr = "معاينة قيد المراجعة",
            narratorAr = "قيد التحقق",
            muhaddithAr = "قيد التحقق",
            sourceBookAr = "قيد المراجعة",
            volumeOrNumberAr = "-",
            rulingAr = "قيد المراجعة",
            takhrijAr = "قيد التحقق",
            referenceUrl = "https://dorar.net/hadith",
            prayerTags = setOf("FAJR")
        )
        assertEquals(ContentReviewStatus.PENDING_REVIEW, pendingItem.reviewStatus)
        assertFalse(pendingItem.isApprovedForDisplay)

        val rejectedItem = pendingItem.copy(
            id = "candidate_rejected_1",
            reviewStatus = ContentReviewStatus.REJECTED
        )
        val disputedItem = pendingItem.copy(
            id = "candidate_disputed_1",
            reviewStatus = ContentReviewStatus.DISPUTED
        )

        repository.saveCandidateItem(pendingItem)
        repository.saveCandidateItem(rejectedItem)
        repository.saveCandidateItem(disputedItem)

        // Confirm raw rows exist in Room, proving exclusion is enforced by DAO/Repository queries
        assertNotNull(db.islamicLibraryDao().getRawByIdForAudit("candidate_pending_1"))
        assertNotNull(db.islamicLibraryDao().getRawByIdForAudit("candidate_rejected_1"))
        assertNotNull(db.islamicLibraryDao().getRawByIdForAudit("candidate_disputed_1"))

        val approved = repository.getApprovedItems()
        val approvedIds = approved.map { it.id }.toSet()
        assertEquals(35, approved.size)
        assertFalse("PENDING_REVIEW must never appear in approved items", "candidate_pending_1" in approvedIds)
        assertFalse("REJECTED must never appear in approved items", "candidate_rejected_1" in approvedIds)
        assertFalse("DISPUTED must never appear in approved items", "candidate_disputed_1" in approvedIds)

        // Direct detail lookups MUST also refuse unapproved items!
        assertNull(repository.getById("candidate_pending_1"))
        assertNull(repository.getById("candidate_rejected_1"))
        assertNull(repository.getById("candidate_disputed_1"))
        assertNull(repository.observeById("candidate_pending_1").first())

        // Distribution rotation avoids repeats and respects daily notification cap
        val firstFajr = repository.selectForNotificationDistribution(
            prayerTag = "FAJR",
            recentItemIds = emptyList(),
            deliveredCountToday = 0,
            dailyNotificationLimit = 5
        )
        assertNotNull(firstFajr)
        assertEquals(ContentReviewStatus.VERIFIED_APPROVED, firstFajr!!.reviewStatus)
        assertTrue(firstFajr.id !in setOf("candidate_pending_1", "candidate_rejected_1", "candidate_disputed_1"))

        val secondFajr = repository.selectForNotificationDistribution(
            prayerTag = "FAJR",
            recentItemIds = listOf(firstFajr.id),
            deliveredCountToday = 1,
            dailyNotificationLimit = 5
        )
        assertNotNull(secondFajr)
        assertNotEquals("Rotation should avoid repeating the immediately previous item", firstFajr.id, secondFajr!!.id)

        // Daily cap enforcement
        val capped = repository.selectForNotificationDistribution(
            prayerTag = "FAJR",
            recentItemIds = emptyList(),
            deliveredCountToday = 5,
            dailyNotificationLimit = 5
        )
        assertNull("Daily notification limit must block excess deliveries", capped)
    }

    @Test
    fun `library screen filters by type searches persists bookmarks and detail screen separates athar from hadith`() {
        val vm = IslamicLibraryViewModel(repository)
        var clickedItemId: String? = null

        composeRule.setContent {
            ZikriTheme {
                IslamicLibraryScreen(
                    viewModel = vm,
                    onBackClick = {},
                    onItemClick = { clickedItemId = it }
                )
            }
        }

        awaitCondition { !vm.uiState.value.isLoading && vm.uiState.value.allApprovedCount == 35 }
        composeRule.onNodeWithTag("islamic_library_screen").assertIsDisplayed()

        // Filter to Sahaba Athar (strict separation)
        composeRule.onNodeWithTag("library_type_SAHABA_ATHAR").performClick()
        awaitCondition {
            vm.uiState.value.selectedType == LibraryContentType.SAHABA_ATHAR &&
                vm.uiState.value.filteredItems.size == 3
        }
        assertTrue(vm.uiState.value.filteredItems.all { it.contentType == LibraryContentType.SAHABA_ATHAR })

        // Bookmark Omar ibn al-Khattab Athar and verify Room persistence
        composeRule.onNodeWithTag("islamic_library_list")
            .performScrollToNode(hasTestTag("library_item_lib_sahaba_umar_prayer"))
        composeRule.onNodeWithTag("library_bookmark_lib_sahaba_umar_prayer").performClick()
        awaitCondition {
            vm.uiState.value.filteredItems.firstOrNull { it.id == "lib_sahaba_umar_prayer" }?.isBookmarked == true
        }

        // Open item click callback
        composeRule.onNodeWithTag("library_item_lib_sahaba_umar_prayer").performClick()
        assertEquals("lib_sahaba_umar_prayer", clickedItemId)

        // Scroll back up to filter row, switch to ALL, and search for "ابن القيم"
        composeRule.onNodeWithTag("islamic_library_list")
            .performScrollToNode(hasTestTag("library_type_row"))
        composeRule.onNodeWithTag("library_type_ALL").performClick()
        awaitCondition { vm.uiState.value.selectedType == null && vm.uiState.value.filteredItems.size == 35 }
        composeRule.onNodeWithTag("islamic_library_list")
            .performScrollToNode(hasTestTag("library_search_field"))
        composeRule.onNodeWithTag("library_search_field").performTextInput("ابن القيم")
        awaitCondition { vm.uiState.value.filteredItems.any { it.id == "lib_scholar_ibn_qayyim_prayer" } }
    }

    @Test
    fun `detail screen displays explicit non-hadith separation banner and full provenance for sahaba athar`() {
        runBlocking { repository.ensureCuratedSeeded() }
        val vm = IslamicLibraryViewModel(repository)

        composeRule.setContent {
            ZikriTheme {
                IslamicLibraryDetailScreen(
                    itemId = "lib_sahaba_umar_prayer",
                    viewModel = vm,
                    onBackClick = {}
                )
            }
        }

        awaitCondition {
            try {
                composeRule.onNodeWithTag("non_hadith_separation_banner").assertIsDisplayed()
                true
            } catch (_: AssertionError) {
                false
            }
        }

        composeRule.onNodeWithTag("non_hadith_separation_banner").assertIsDisplayed()
        composeRule.onNodeWithTag("library_detail_full_text").assertIsDisplayed()

        composeRule.onNodeWithTag("library_detail_list")
            .performScrollToNode(hasTestTag("library_detail_provenance_card"))
        composeRule.onNodeWithTag("library_detail_provenance_card").assertIsDisplayed()
        composeRule.onNodeWithText("موطأ الإمام مالك", substring = true).assertIsDisplayed()
        composeRule.onNodeWithText("عمر بن الخطاب رضي الله عنه", substring = true).assertIsDisplayed()
    }
}
