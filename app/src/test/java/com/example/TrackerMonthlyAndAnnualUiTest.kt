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
import com.example.tracker.presentation.TrackerViewMode
import com.example.tracker.presentation.WorshipStatsScreen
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
class TrackerMonthlyAndAnnualUiTest {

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
    fun `monthly matrix view renders leap February 29 rows and auto-saves checkbox tap`() {
        val leapDate = LocalDate.of(2024, 2, 1)
        val viewModel = DailyTrackerViewModel(repository, initialDate = leapDate)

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

        // Switch to Monthly Matrix Table view
        composeRule.onNodeWithTag("view_mode_monthly").performClick()
        awaitCondition { viewModel.uiState.value.viewMode == TrackerViewMode.MONTHLY_TABLE }

        composeRule.onNodeWithTag("monthly_matrix_view").assertIsDisplayed()

        // Filter matrix to Adhkar category for direct checkbox cell tap
        viewModel.setMatrixCategoryFilter(DefaultTrackerCatalog.CAT_ADHKAR)
        awaitCondition { viewModel.uiState.value.matrixGroups.size == 1 }

        // Scroll to Feb 29 row (leap year!) and tap Morning Adhkar checkbox cell
        composeRule.onNodeWithTag("monthly_matrix_rows")
            .performScrollToNode(hasTestTag("matrix_row_2024-02-29"))
        composeRule.onNodeWithTag("matrix_row_2024-02-29").assertIsDisplayed()

        val feb29MorningTag = "matrix_cell_2024-02-29_${DefaultTrackerCatalog.TASK_DHIKR_MORNING}"
        composeRule.onNodeWithTag(feb29MorningTag).performClick()

        awaitCondition {
            viewModel.uiState.value.monthEntriesByDateAndTask["2024-02-29"]
                ?.get(DefaultTrackerCatalog.TASK_DHIKR_MORNING)?.status == EntryStatus.COMPLETED
        }

        // Move to March and back to February -> Feb 29 entry remains preserved
        viewModel.goToNextMonth()
        awaitCondition { viewModel.uiState.value.selectedDate.monthValue == 3 && viewModel.uiState.value.monthDays.size == 31 }
        viewModel.goToPreviousMonth()
        awaitCondition { viewModel.uiState.value.selectedDate.monthValue == 2 && viewModel.uiState.value.monthDays.size == 29 }

        val persisted = runBlocking {
            repository.getEntriesForDate(LocalDate.of(2024, 2, 29))
                .first { it.taskId == DefaultTrackerCatalog.TASK_DHIKR_MORNING }
        }
        assertEquals(EntryStatus.COMPLETED, persisted.status)
    }

    @Test
    fun `worship stats screen displays daily monthly annual tabs multi-year history and enforces charity privacy`() {
        val d2024 = LocalDate.of(2024, 6, 15)
        val d2025 = LocalDate.of(2025, 3, 10)

        runBlocking {
            repository.recordPrayerChoice(d2024, DefaultTrackerCatalog.TASK_PRAYER_FAJR, PrayerAttendanceChoice.MOSQUE_JAMAAT)
            repository.recordPrayerChoice(d2025, DefaultTrackerCatalog.TASK_PRAYER_FAJR, PrayerAttendanceChoice.MOSQUE_JAMAAT)
            repository.recordQuantity(d2025, DefaultTrackerCatalog.TASK_GOOD_CHARITY, 888.0, "ج.م", markCompleted = true)
        }

        val viewModel = DailyTrackerViewModel(repository, initialDate = d2025)

        composeRule.setContent {
            ZikriTheme {
                WorshipStatsScreen(
                    viewModel = viewModel,
                    onBackClick = {},
                    onOpenMonthInTracker = { _, _ -> }
                )
            }
        }

        awaitCondition {
            !viewModel.uiState.value.isLoading &&
                viewModel.uiState.value.monthlyStats != null &&
                viewModel.uiState.value.annualStats != null
        }

        composeRule.onNodeWithTag("worship_stats_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("monthly_stats_content").assertIsDisplayed()

        // Privacy by default: raw charity amount 888 must NOT be exposed
        composeRule.onNodeWithText("888", substring = true).assertDoesNotExist()

        // Switch to Annual tab and verify multi-year selector (2024 & 2025) and 12-month chart
        composeRule.onNodeWithTag("stats_tab_2").performClick()
        awaitCondition { viewModel.uiState.value.availableYears.containsAll(listOf(2024, 2025)) }

        composeRule.onNodeWithTag("annual_stats_content").assertIsDisplayed()
        composeRule.onNodeWithTag("annual_year_chip_2024").assertIsDisplayed()
        composeRule.onNodeWithTag("annual_year_chip_2025").assertIsDisplayed()
        assertEquals(12, viewModel.uiState.value.annualStats!!.monthlyBreakdown.size)
        assertTrue(viewModel.uiState.value.annualStats!!.totalCompletedTasks >= 2)

        // Switch to previous year 2024 and confirm annual records load cleanly
        composeRule.onNodeWithTag("annual_year_chip_2024").performClick()
        awaitCondition { viewModel.uiState.value.annualStats?.year == 2024 }
        assertEquals(1, viewModel.uiState.value.annualStats!!.totalCompletedTasks)
    }
}
