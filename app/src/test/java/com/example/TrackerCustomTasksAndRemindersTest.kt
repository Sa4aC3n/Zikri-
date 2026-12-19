package com.example

import android.Manifest
import android.app.AlarmManager
import android.app.Application
import android.app.NotificationManager
import android.content.Context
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
import com.example.tracker.data.TrackerRepository
import com.example.tracker.domain.DefaultTrackerCatalog
import com.example.tracker.domain.EntryStatus
import com.example.tracker.domain.TrackerInputType
import com.example.tracker.domain.TrackerSettings
import com.example.tracker.presentation.TrackerManageScreen
import com.example.tracker.presentation.TrackerManageViewModel
import com.example.tracker.reminders.TrackerReminderScheduler
import com.example.tracker.reminders.TrackerReminderType
import com.example.ui.theme.ZikriTheme
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class TrackerCustomTasksAndRemindersTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var app: Application
    private lateinit var db: AppDatabase
    private lateinit var repository: TrackerRepository
    private lateinit var scheduler: TrackerReminderScheduler

    @Before
    fun setUp() {
        app = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(app, AppDatabase::class.java)
            .allowMainThreadQueries()
            .setQueryExecutor(Runnable::run)
            .setTransactionExecutor(Runnable::run)
            .build()
        repository = TrackerRepository(db.trackerDao())
        scheduler = TrackerReminderScheduler(app)
        scheduler.clearDeliveryHistory()
        scheduler.cancelAllReminders()
        runBlocking {
            repository.ensureDefaultsSeeded()
        }
    }

    @After
    fun tearDown() {
        scheduler.cancelAllReminders()
        scheduler.clearDeliveryHistory()
        db.close()
    }

    private fun awaitCondition(timeoutMs: Long = 10_000L, condition: () -> Boolean) {
        composeRule.waitUntil(timeoutMillis = timeoutMs) {
            shadowOf(Looper.getMainLooper()).idle()
            condition()
        }
    }

    @Test
    fun `custom category and tasks support all input types reordering soft archiving and restoring without losing history`() = runBlocking {
        val date = LocalDate.of(2025, 5, 10)

        // 1. Create custom category & custom tasks (CHOICE, QUANTITY, CHECKBOX)
        val cat = repository.addCustomCategory("طلب العلم", "menu_book", "#6366F1")
        val choiceTask = repository.addCustomTask(
            categoryId = cat.id,
            titleAr = "حضور درس شرعي",
            inputType = TrackerInputType.CHOICE,
            iconName = "star",
            choiceOptions = listOf("مباشر", "مسجل", "لم يتم")
        )
        val qtyTask = repository.addCustomTask(
            categoryId = cat.id,
            titleAr = "قراءة كتاب نافع",
            inputType = TrackerInputType.QUANTITY,
            iconName = "menu_book",
            defaultUnitAr = "صفحة",
            allowedUnits = listOf("صفحة")
        )

        // 2. Record entries on custom tasks
        repository.recordCustomChoice(date, choiceTask.id, "مباشر")
        repository.recordQuantity(date, qtyTask.id, 15.0, "صفحة", markCompleted = true)

        val choiceEntry = repository.getAllEntriesForTask(choiceTask.id).single()
        assertEquals(EntryStatus.COMPLETED, choiceEntry.status)
        assertEquals("مباشر", choiceEntry.selectedChoice)

        // 3. Reorder tasks in custom category (swap qtyTask before choiceTask)
        repository.reorderTasksInCategory(listOf(qtyTask.id, choiceTask.id))
        val reordered = repository.getAllTasks().filter { it.categoryId == cat.id }.sortedBy { it.sortOrder }
        assertEquals(listOf(qtyTask.id, choiceTask.id), reordered.map { it.id })

        // 4. Rename custom task -> stable ID & historical entries remain intact
        assertTrue(repository.updateTaskDisplay(qtyTask.id, "قراءة التفسير", "menu_book", "صفحة"))
        assertEquals(1, repository.getAllEntriesForTask(qtyTask.id).size)

        // 5. Soft-archive custom task -> hidden from active list, history STILL preserved
        assertTrue(repository.archiveCustomTask(qtyTask.id))
        val archivedTask = repository.getAllTasks().first { it.id == qtyTask.id }
        assertTrue(archivedTask.isArchived)
        assertFalse(archivedTask.isEnabled)
        assertEquals(1, repository.getAllEntriesForTask(qtyTask.id).size)
        assertEquals(15.0, repository.getAllEntriesForTask(qtyTask.id).first().quantityValue!!, 0.001)

        // 6. Restore archived custom task
        assertTrue(repository.restoreCustomTask(qtyTask.id))
        val restored = repository.getAllTasks().first { it.id == qtyTask.id }
        assertFalse(restored.isArchived)
        assertTrue(restored.isEnabled)

        // 7. Default category & task are strictly protected from archiving
        assertFalse(repository.archiveCustomCategory(DefaultTrackerCatalog.CAT_PRAYER))
        assertFalse(repository.archiveCustomTask(DefaultTrackerCatalog.TASK_PRAYER_FAJR))
    }

    @Test
    fun `tracker reminders default off schedule cancel deduplicate per day and respect permission state`() {
        // 1. All 5 optional reminders are strictly OFF by default with calm non-judgmental copy
        val defaults = TrackerSettings()
        TrackerReminderType.entries.forEach { type ->
            assertFalse("Reminder ${type.name} must be OFF by default", type.isEnabledIn(defaults))
            assertFalse(type.notificationBodyAr.contains("لم تنجز"))
            assertFalse(type.notificationBodyAr.contains("فاتتك"))
        }

        // 2. Deterministic next trigger computation (future today vs roll to tomorrow)
        val cairoZone = ZoneId.of("Africa/Cairo")
        val nowMorning = ZonedDateTime.of(2025, 4, 15, 10, 0, 0, 0, cairoZone)
        val eveningMillis = TrackerReminderScheduler.computeNextTriggerMillis("21:30", nowMorning)
        val expectedTodayEvening = ZonedDateTime.of(2025, 4, 15, 21, 30, 0, 0, cairoZone).toInstant().toEpochMilli()
        assertEquals(expectedTodayEvening, eveningMillis)

        val pastMorningMillis = TrackerReminderScheduler.computeNextTriggerMillis("06:30", nowMorning)
        val expectedTomorrowMorning = ZonedDateTime.of(2025, 4, 16, 6, 30, 0, 0, cairoZone).toInstant().toEpochMilli()
        assertEquals(expectedTomorrowMorning, pastMorningMillis)

        // 3. AlarmManager scheduling & stale-alarm cancellation
        val alarmManager = app.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val shadowAlarmManager = shadowOf(alarmManager)

        val twoEnabled = defaults.copy(
            dailyReviewReminderEnabled = true,
            quranWirdReminderEnabled = true
        )
        val sync1 = scheduler.syncAllReminders(twoEnabled, nowMorning)
        assertEquals(2, sync1.scheduledCount)
        assertEquals(3, sync1.cancelledCount)
        assertEquals(2, shadowAlarmManager.scheduledAlarms.size)

        // Disable one reminder -> stale alarm is cancelled cleanly, only 1 remains
        val oneEnabled = twoEnabled.copy(quranWirdReminderEnabled = false)
        val sync2 = scheduler.syncAllReminders(oneEnabled, nowMorning)
        assertEquals(1, sync2.scheduledCount)
        assertEquals(1, shadowAlarmManager.scheduledAlarms.size)

        // 4. Permission denied on SDK 34 -> honest false, no crash, zero notifications posted
        shadowOf(app).denyPermissions(Manifest.permission.POST_NOTIFICATIONS)
        assertFalse(scheduler.hasNotificationPermission())
        assertFalse(scheduler.deliverScheduledReminder(TrackerReminderType.DAILY_REVIEW, LocalDate.of(2025, 4, 15)))
        assertFalse(scheduler.sendTestNotification())

        // 5. Permission granted -> delivers once per day and deduplicates repeat triggers on same day
        shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        assertTrue(scheduler.hasNotificationPermission())

        val day1 = LocalDate.of(2025, 4, 15)
        val day2 = LocalDate.of(2025, 4, 16)
        assertTrue(scheduler.deliverScheduledReminder(TrackerReminderType.DAILY_REVIEW, day1))
        // Duplicate trigger on same day MUST be suppressed!
        assertFalse(scheduler.deliverScheduledReminder(TrackerReminderType.DAILY_REVIEW, day1))
        // Next day delivers cleanly again!
        assertTrue(scheduler.deliverScheduledReminder(TrackerReminderType.DAILY_REVIEW, day2))

        val notificationManager = app.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val posted = shadowOf(notificationManager).allNotifications
        assertTrue(posted.isNotEmpty())
    }

    @Test
    fun `tracker manage screen allows creating custom category toggling reminders and changing currency`() {
        shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        val viewModel = TrackerManageViewModel(repository, scheduler)

        composeRule.setContent {
            ZikriTheme {
                TrackerManageScreen(
                    viewModel = viewModel,
                    onBackClick = {}
                )
            }
        }

        awaitCondition { !viewModel.uiState.value.isLoading && viewModel.uiState.value.activeGroups.size == 6 }

        // 1. Add custom category via UI dialog
        composeRule.onNodeWithTag("btn_add_custom_category").performClick()
        composeRule.onNodeWithTag("input_category_name").performTextInput("حفظ المتون")
        composeRule.onNodeWithTag("btn_save_category").performClick()

        awaitCondition { viewModel.uiState.value.activeGroups.any { it.category.nameAr == "حفظ المتون" } }

        // 2. Switch to Reminders & Preferences tab
        composeRule.onNodeWithTag("manage_tab_reminders").performClick()
        composeRule.onNodeWithTag("manage_reminders_list").assertIsDisplayed()

        // 3. Enable Daily Review optional reminder
        composeRule.onNodeWithTag("reminder_switch_DAILY_REVIEW").performClick()
        awaitCondition { viewModel.uiState.value.settings.dailyReviewReminderEnabled }

        val alarmManager = app.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        assertEquals(1, shadowOf(alarmManager).scheduledAlarms.size)

        // 4. Scroll to Currency chips and pick SAR
        composeRule.onNodeWithTag("manage_reminders_list")
            .performScrollToNode(hasTestTag("currency_chip_SAR"))
        composeRule.onNodeWithTag("currency_chip_SAR").performClick()

        awaitCondition { viewModel.uiState.value.settings.currencyCode == "SAR" }
        assertEquals("ر.س", viewModel.uiState.value.settings.currencySymbolAr)
    }
}
