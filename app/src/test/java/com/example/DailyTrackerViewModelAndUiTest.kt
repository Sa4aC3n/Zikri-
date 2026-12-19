package com.example

import android.content.Context
import android.os.Looper
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.tracker.data.TrackerRepository
import com.example.tracker.domain.DefaultTrackerCatalog
import com.example.tracker.domain.EntryStatus
import com.example.tracker.domain.PrayerAttendanceChoice
import com.example.tracker.presentation.DailyTrackerViewModel
import com.example.tracker.presentation.DailyWorshipTrackerScreen
import com.example.ui.theme.ZikriTheme
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.LocalDate

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class DailyTrackerViewModelAndUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var db: AppDatabase
    private lateinit var repository: TrackerRepository

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .setQueryExecutor(Runnable::run)
            .setTransactionExecutor(Runnable::run)
            .build()
        repository = TrackerRepository(db.trackerDao())
        runBlocking {
            repository.ensureDefaultsSeeded()
        }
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
    fun `daily tracker screen renders RTL sections and auto-saves prayer choice toggle on click`() {
        val testDate = LocalDate.of(2026, 1, 19) // Monday
        val viewModel = DailyTrackerViewModel(repository, initialDate = testDate)

        composeRule.setContent {
            ZikriTheme {
                DailyWorshipTrackerScreen(
                    viewModel = viewModel,
                    onBackClick = {}
                )
            }
        }

        awaitCondition {
            !viewModel.uiState.value.isLoading && viewModel.uiState.value.sections.isNotEmpty()
        }

        composeRule.onNodeWithTag("daily_worship_tracker_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("tracker_daily_summary_card").assertIsDisplayed()
        composeRule.onNodeWithTag("tracker_sections_list")
            .performScrollToNode(hasTestTag("tracker_section_${DefaultTrackerCatalog.CAT_PRAYER}"))
        composeRule.onNodeWithTag("tracker_section_${DefaultTrackerCatalog.CAT_PRAYER}").assertIsDisplayed()

        // Tap Fajr -> "جماعة في المسجد" chip directly on screen
        val fajrMosqueTag = "choice_${DefaultTrackerCatalog.TASK_PRAYER_FAJR}_${PrayerAttendanceChoice.MOSQUE_JAMAAT.name}"
        composeRule.onNodeWithTag(fajrMosqueTag).performClick()

        awaitCondition {
            val prayerSection = viewModel.uiState.value.sections
                .firstOrNull { it.category.id == DefaultTrackerCatalog.CAT_PRAYER }
            val fajr = prayerSection?.tasks
                ?.firstOrNull { it.task.id == DefaultTrackerCatalog.TASK_PRAYER_FAJR }
            fajr?.status == EntryStatus.COMPLETED &&
                fajr.primaryEntry?.selectedChoice == PrayerAttendanceChoice.MOSQUE_JAMAAT.name
        }

        // Verify persisted immediately in Room
        val saved = runBlocking {
            repository.getEntriesForDate(testDate)
                .first { it.taskId == DefaultTrackerCatalog.TASK_PRAYER_FAJR }
        }
        assertEquals(EntryStatus.COMPLETED, saved.status)
        assertEquals(PrayerAttendanceChoice.MOSQUE_JAMAAT.name, saved.selectedChoice)

        // Tap the same chip again -> clears back to UNRECORDED (non-judgmental undo)
        composeRule.onNodeWithTag(fajrMosqueTag).performClick()
        awaitCondition {
            val prayerSection = viewModel.uiState.value.sections
                .firstOrNull { it.category.id == DefaultTrackerCatalog.CAT_PRAYER }
            val fajr = prayerSection?.tasks
                ?.firstOrNull { it.task.id == DefaultTrackerCatalog.TASK_PRAYER_FAJR }
            fajr?.status == EntryStatus.UNRECORDED
        }
    }

    @Test
    fun `daily tracker preserves charity privacy and keeps independent daily records across months`() {
        val febLeapDate = LocalDate.of(2024, 2, 29)
        val marDate = LocalDate.of(2024, 3, 1)

        runBlocking {
            repository.recordQuantity(
                date = febLeapDate,
                taskId = DefaultTrackerCatalog.TASK_GOOD_CHARITY,
                quantityValue = 777.0,
                quantityUnit = "ج.م",
                markCompleted = true
            )
            repository.recordPrayerChoice(
                date = marDate,
                taskId = DefaultTrackerCatalog.TASK_PRAYER_DHUHR,
                choice = PrayerAttendanceChoice.HOME_JAMAAT
            )
        }

        val viewModel = DailyTrackerViewModel(repository, initialDate = febLeapDate)

        composeRule.setContent {
            ZikriTheme {
                DailyWorshipTrackerScreen(
                    viewModel = viewModel,
                    onBackClick = {}
                )
            }
        }

        awaitCondition {
            !viewModel.uiState.value.isLoading && viewModel.uiState.value.monthDays.size == 29
        }

        // Verify Feb 2024 leap year has 29 days in UI state
        assertEquals(29, viewModel.uiState.value.monthDays.size)
        // Verify private charity amount 777 is NOT exposed in dailyStats by default
        assertEquals(null, viewModel.uiState.value.dailyStats?.visibleCharityAmount)
        // Verify raw "777" text is not displayed anywhere publicly on screen
        composeRule.onNodeWithText("777", substring = true).assertDoesNotExist()

        // Navigate to March 1 and verify independent state while Feb 29 stays untouched in DB
        viewModel.selectDate(marDate)
        awaitCondition {
            viewModel.uiState.value.selectedDate == marDate &&
                viewModel.uiState.value.monthDays.size == 31
        }
        val dhuhrMar = runBlocking {
            repository.getEntriesForDate(marDate).first { it.taskId == DefaultTrackerCatalog.TASK_PRAYER_DHUHR }
        }
        assertEquals(PrayerAttendanceChoice.HOME_JAMAAT.name, dhuhrMar.selectedChoice)
        assertTrue(runBlocking { repository.getEntriesForDate(febLeapDate).isNotEmpty() })
    }
}
