package com.example

import android.Manifest
import android.app.AlarmManager
import android.app.Application
import android.content.Context
import android.os.Looper
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.fasting.data.FastingRepository
import com.example.fasting.domain.FastingCalendarEngine
import com.example.fasting.domain.FastingOccasion
import com.example.fasting.domain.FastingReminderTiming
import com.example.fasting.domain.FastingSettings
import com.example.fasting.notifications.FastingReminderPlanner
import com.example.fasting.notifications.FastingReminderScheduler
import com.example.fasting.presentation.FastingCalendarScreen
import com.example.fasting.presentation.FastingCalendarViewModel
import com.example.prayer.data.PrayerNotificationRepository
import com.example.prayer.data.PrayerRepository
import com.example.prayer.domain.PrayerSettings
import com.example.prayer.domain.PrayerTimesCalculator
import com.example.ui.theme.ZikriTheme
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.ZoneId
import java.time.chrono.HijrahDate

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class FastingCalendarTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var app: Application
    private lateinit var db: AppDatabase
    private lateinit var fastingRepository: FastingRepository
    private lateinit var prayerRepository: PrayerRepository
    private lateinit var notificationRepository: PrayerNotificationRepository
    private lateinit var scheduler: FastingReminderScheduler

    @Before
    fun setUp() {
        app = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(app, AppDatabase::class.java)
            .allowMainThreadQueries()
            .setQueryExecutor(Runnable::run)
            .setTransactionExecutor(Runnable::run)
            .build()
        fastingRepository = FastingRepository(db.fastingDao())
        prayerRepository = PrayerRepository(db.prayerSettingsDao(), PrayerTimesCalculator())
        notificationRepository = PrayerNotificationRepository(db.prayerNotificationDao())
        scheduler = FastingReminderScheduler(app, PrayerTimesCalculator())
        scheduler.cancelAllFastingReminders()
    }

    @After
    fun tearDown() {
        scheduler.cancelAllFastingReminders()
        db.close()
    }

    private fun awaitCondition(timeoutMs: Long = 10_000L, condition: () -> Boolean) {
        composeRule.waitUntil(timeoutMillis = timeoutMs) {
            shadowOf(Looper.getMainLooper()).idle()
            condition()
        }
    }

    @Test
    fun `hijri calendar transitions across months adjusts sight offset and excludes Eid plus Tashriq days`() {
        // 1. Month navigation across Hijri year boundary (12 -> 1 next year, 1 -> 12 prev year)
        val dhulHijjah1446 = FastingCalendarEngine.buildHijriMonthDays(1446, 12, hijriDayOffset = 0)
        assertTrue(dhulHijjah1446.size in 29..30)

        val day10Eid = dhulHijjah1446.first { it.hijriDay == 10 }
        val day13Tashriq = dhulHijjah1446.first { it.hijriDay == 13 }
        val day14White = dhulHijjah1446.first { it.hijriDay == 14 }
        assertTrue("10 Dhu al-Hijjah is Eid al-Adha (forbidden)", day10Eid.isForbiddenFastingDay)
        assertTrue("13 Dhu al-Hijjah is Tashriq (forbidden)", day13Tashriq.isForbiddenFastingDay)
        assertFalse("13 Dhu al-Hijjah must NOT be recommended as voluntary White Day", day13Tashriq.isRecommendedVoluntaryFastingDay)
        assertTrue("14 Dhu al-Hijjah IS a valid White Day", day14White.isWhiteDay)

        // 1 Shawwal (Eid al-Fitr) is forbidden
        val shawwal1446 = FastingCalendarEngine.buildHijriMonthDays(1446, 10, hijriDayOffset = 0)
        assertTrue(shawwal1446.first { it.hijriDay == 1 }.isForbiddenFastingDay)

        // Hijri year rollover
        val m12 = FastingCalendarEngine.currentHijriMonthYear(LocalDate.from(HijrahDate.of(1446, 12, 15)))
        val next = FastingCalendarEngine.nextHijriMonth(m12)
        assertEquals(1447, next.hijriYear)
        assertEquals(1, next.hijriMonth)
        val back = FastingCalendarEngine.previousHijriMonth(next)
        assertEquals(1446, back.hijriYear)
        assertEquals(12, back.hijriMonth)

        // 2. Hijri day offset (+1 / -1) shifts Hijri date consistently
        val sampleGregorian = LocalDate.of(2025, 4, 11)
        val base = FastingCalendarEngine.evaluateGregorianDate(sampleGregorian, hijriDayOffset = 0)
        val plus1 = FastingCalendarEngine.evaluateGregorianDate(sampleGregorian, hijriDayOffset = 1)
        val minus1 = FastingCalendarEngine.evaluateGregorianDate(sampleGregorian, hijriDayOffset = -1)
        assertEquals((base.hijriDay % 30) + 1, plus1.hijriDay)
        assertTrue(base.hijriDay != minus1.hijriDay)
    }

    @Test
    fun `overlapping Monday or Thursday with White Days merges into ONE single gentle notification without duplicates`() = runBlocking {
        // Find a real upcoming non-Ramadan date where Monday or Thursday coincides with Hijri Day 13
        var cursor = LocalDate.of(2025, 4, 1)
        var overlapDay = FastingCalendarEngine.evaluateGregorianDate(cursor)
        var found = false
        for (i in 0..400) {
            val d = cursor.plusDays(i.toLong())
            val info = FastingCalendarEngine.evaluateGregorianDate(d)
            if (info.isRecommendedVoluntaryFastingDay && info.hijriDay == 13 && (info.isMonday || info.isThursday)) {
                overlapDay = info
                found = true
                break
            }
        }
        assertTrue("Must find a real overlap of Monday/Thursday with Hijri Day 13", found)

        val settings = FastingSettings(
            mondayThursdayEnabled = true,
            mondayEveningEnabled = true,
            thursdayEveningEnabled = true,
            whiteDaysEnabled = true,
            whiteDaysDay12EveningEnabled = true,
            whiteDaysEachEveEnabled = true,
            eveningReminderTimeHHmm = "20:00"
        )

        val merged = FastingReminderPlanner.buildEveningReminderForTargetDay(
            targetDay = overlapDay,
            settings = settings,
            zoneId = ZoneId.of("Africa/Cairo")
        )
        assertNotNull(merged)
        assertTrue("Overlap reminder must merge both occasions into one notification", merged!!.isMergedOverlap)
        assertTrue(FastingOccasion.WHITE_DAY in merged.occasions)
        assertTrue(FastingOccasion.MONDAY in merged.occasions || FastingOccasion.THURSDAY in merged.occasions)

        // Check calm non-obligatory copy & ZERO verbal intention formula
        assertTrue(merged.bodyAr.contains("هل ترغب"))
        assertFalse(merged.bodyAr.contains("نويت صوم"))

        // Trigger time is the evening BEFORE the fasting day (Sunday eve for Mon, Wednesday eve for Thu)
        assertEquals(overlapDay.gregorianDate.minusDays(1), merged.triggerTime.toLocalDate())
        assertEquals(20, merged.triggerTime.hour)

        // Verify Room atomic deduplication prevents repeat delivery for the same fasting date
        shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        assertTrue(
            scheduler.deliverScheduledFastingNotification(
                timing = FastingReminderTiming.EVE_BEFORE,
                titleAr = merged.titleAr,
                bodyAr = merged.bodyAr,
                dedupKey = merged.dedupKey,
                dateString = overlapDay.gregorianDate.toString(),
                fastingSettings = settings,
                notificationRepository = notificationRepository
            )
        )
        // Second delivery with same dedupKey MUST be suppressed!
        assertFalse(
            scheduler.deliverScheduledFastingNotification(
                timing = FastingReminderTiming.EVE_BEFORE,
                titleAr = merged.titleAr,
                bodyAr = merged.bodyAr,
                dedupKey = merged.dedupKey,
                dateString = overlapDay.gregorianDate.toString(),
                fastingSettings = settings,
                notificationRepository = notificationRepository
            )
        )

        // Forbidden day (Eid al-Fitr) MUST return null reminder even if it falls on Monday/Thursday
        val eidFitr = FastingCalendarEngine.buildHijriMonthDays(1446, 10).first { it.hijriDay == 1 }
        assertNull(
            FastingReminderPlanner.buildEveningReminderForTargetDay(
                targetDay = eidFitr,
                settings = settings,
                zoneId = ZoneId.of("Africa/Cairo")
            )
        )
    }

    @Test
    fun `fasting calendar screen renders hijri grid adjusts offset and schedules offline reminders`() {
        shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        val vm = FastingCalendarViewModel(fastingRepository, prayerRepository, scheduler)

        composeRule.setContent {
            ZikriTheme {
                FastingCalendarScreen(
                    viewModel = vm,
                    onBackClick = {},
                    onPreviewHadithClick = {}
                )
            }
        }

        awaitCondition { !vm.uiState.value.isLoading && vm.uiState.value.monthDays.size in 29..30 }
        composeRule.onNodeWithTag("fasting_hijri_calendar_card").assertIsDisplayed()

        // Navigate to next Hijri month
        val initialMonth = vm.uiState.value.displayedMonth
        composeRule.onNodeWithTag("fasting_next_month").performClick()
        awaitCondition { vm.uiState.value.displayedMonth != initialMonth }

        // Scroll compact Hijri offset card into view and adjust offset to +1
        composeRule.onNodeWithTag("fasting_calendar_list")
            .performScrollToNode(hasTestTag("fasting_hijri_offset_card"))
        composeRule.onNodeWithTag("fasting_hijri_offset_1").performClick()
        awaitCondition { vm.uiState.value.settings.hijriDayOffset == 1 }

        // Scroll reminders card cleanly into view & enable Monday/Thursday reminders
        composeRule.onNodeWithTag("fasting_calendar_list")
            .performScrollToNode(hasTestTag("fasting_reminders_card"))
        composeRule.onNodeWithTag("fasting_mon_thu_switch").performClick()
        awaitCondition { vm.uiState.value.settings.mondayThursdayEnabled }

        val alarmManager = app.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        assertTrue(shadowOf(alarmManager).scheduledAlarms.isNotEmpty())
    }
}
