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
import com.example.prayer.data.PrayerNotificationRepository
import com.example.prayer.data.PrayerRepository
import com.example.prayer.data.SunnahReminderRepository
import com.example.prayer.domain.EgyptCitiesCatalog
import com.example.prayer.domain.PrayerSettings
import com.example.prayer.domain.PrayerTimesCalculator
import com.example.prayer.domain.QiyamReminderMode
import com.example.prayer.domain.SunnahAlarmSlot
import com.example.prayer.domain.SunnahReminderSettings
import com.example.prayer.domain.SunnahTimesCalculator
import com.example.prayer.notifications.PrayerNotificationScheduler
import com.example.prayer.notifications.SunnahAlarmPlanner
import com.example.prayer.presentation.SunnahRemindersScreen
import com.example.prayer.presentation.SunnahRemindersViewModel
import com.example.ui.theme.ZikriTheme
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.Duration
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SunnahRemindersTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var app: Application
    private lateinit var db: AppDatabase
    private lateinit var prayerRepository: PrayerRepository
    private lateinit var notificationRepository: PrayerNotificationRepository
    private lateinit var sunnahRepository: SunnahReminderRepository
    private lateinit var prayerCalculator: PrayerTimesCalculator
    private lateinit var sunnahCalculator: SunnahTimesCalculator
    private lateinit var scheduler: PrayerNotificationScheduler

    private fun alexandriaSettings(): PrayerSettings {
        val alex = EgyptCitiesCatalog.cities.first { it.id == "alexandria" }
        return PrayerSettings(
            isCitySelected = true,
            countryCode = "EG",
            governorateId = alex.governorateId,
            governorateNameAr = alex.governorateNameAr,
            cityId = alex.id,
            cityNameAr = alex.cityNameAr,
            latitude = alex.latitude,
            longitude = alex.longitude,
            timeZoneId = alex.timeZoneId
        )
    }

    @Before
    fun setUp() {
        app = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(app, AppDatabase::class.java)
            .allowMainThreadQueries()
            .setQueryExecutor(Runnable::run)
            .setTransactionExecutor(Runnable::run)
            .build()
        prayerCalculator = PrayerTimesCalculator()
        sunnahCalculator = SunnahTimesCalculator(prayerCalculator)
        prayerRepository = PrayerRepository(db.prayerSettingsDao(), prayerCalculator)
        notificationRepository = PrayerNotificationRepository(db.prayerNotificationDao())
        sunnahRepository = SunnahReminderRepository(db.sunnahReminderDao())
        scheduler = PrayerNotificationScheduler(app, prayerCalculator, sunnahCalculator)
        scheduler.cancelAllPrayerAlarms()
        scheduler.cancelAllSunnahAlarms()
    }

    @After
    fun tearDown() {
        scheduler.cancelAllPrayerAlarms()
        scheduler.cancelAllSunnahAlarms()
        db.close()
    }

    private fun awaitCondition(timeoutMs: Long = 10_000L, condition: () -> Boolean) {
        composeRule.waitUntil(timeoutMillis = timeoutMs) {
            shadowOf(Looper.getMainLooper()).idle()
            condition()
        }
    }

    @Test
    fun `duha window starts after sunrise ends before zawaal and strictly rejects out-of-window reminders`() {
        val settings = alexandriaSettings()
        val winterDate = LocalDate.of(2025, 1, 15)
        val raw = prayerCalculator.calculateRawForDate(settings, winterDate)
        val duhaWindow = sunnahCalculator.calculateDuhaWindowForDate(settings, winterDate)

        // Duha must start 15m AFTER sunrise and end 10m BEFORE Dhuhr
        assertEquals(raw.sunrise.plusMinutes(15), duhaWindow.start)
        assertEquals(raw.dhuhr.minusMinutes(10), duhaWindow.end)
        assertTrue(duhaWindow.start.isAfter(raw.sunrise))
        assertTrue(duhaWindow.end.isBefore(raw.dhuhr))

        // 1. Time immediately at sunrise (e.g., 06:55 in winter Alexandria when sunrise ~06:57) -> REJECTED!
        val atSunriseTime = SunnahTimesCalculator.formatTimeHHmm(raw.sunrise)
        assertFalse(sunnahCalculator.validateDuhaManualTime(atSunriseTime, duhaWindow).isValid)

        // 2. Time right before Dhuhr (prohibited Zawāl window) -> REJECTED!
        val atZawalTime = SunnahTimesCalculator.formatTimeHHmm(raw.dhuhr.minusMinutes(2))
        assertFalse(sunnahCalculator.validateDuhaManualTime(atZawalTime, duhaWindow).isValid)

        // 3. Planner MUST NOT schedule an out-of-window Duha alarm
        val nowEarlyMorning = ZonedDateTime.of(2025, 1, 15, 5, 0, 0, 0, ZoneId.of("Africa/Cairo")).toInstant()
        val invalidDuhaSettings = SunnahReminderSettings(
            duhaEnabled = true,
            duhaPrimaryTimeHHmm = atSunriseTime
        )
        val invalidPlan = SunnahAlarmPlanner.buildUpcomingSunnahAlarms(
            prayerSettings = settings,
            sunnahSettings = invalidDuhaSettings,
            prayerCalculator = prayerCalculator,
            sunnahCalculator = sunnahCalculator,
            nowInstant = nowEarlyMorning
        )
        assertTrue("Out-of-window Duha reminder must never be scheduled", invalidPlan.isEmpty())

        // 4. Valid mid-morning time ("09:30") -> VALID & SCHEDULED
        val validDuhaSettings = SunnahReminderSettings(
            duhaEnabled = true,
            duhaPrimaryTimeHHmm = "09:30",
            duhaSecondEnabled = true,
            duhaSecondTimeHHmm = "10:45"
        )
        val validPlan = SunnahAlarmPlanner.buildUpcomingSunnahAlarms(
            prayerSettings = settings,
            sunnahSettings = validDuhaSettings,
            prayerCalculator = prayerCalculator,
            sunnahCalculator = sunnahCalculator,
            nowInstant = nowEarlyMorning
        )
        assertEquals(2, validPlan.size)
        assertTrue(validPlan.any { it.slot == SunnahAlarmSlot.DUHA_PRIMARY })
        assertTrue(validPlan.any { it.slot == SunnahAlarmSlot.DUHA_SECONDARY })
    }

    @Test
    fun `last third of night is dynamically calculated from maghrib to fajr and varies across seasons`() {
        val settings = alexandriaSettings()
        val winterNight = sunnahCalculator.calculateNightWindowStartingOn(settings, LocalDate.of(2025, 1, 15))
        val summerNight = sunnahCalculator.calculateNightWindowStartingOn(settings, LocalDate.of(2025, 6, 21))

        // Winter night in Egypt is significantly longer than summer night
        assertTrue(
            "Winter night (${winterNight.totalNightDuration.toHours()}h) must exceed summer night (${summerNight.totalNightDuration.toHours()}h)",
            winterNight.totalNightDuration > summerNight.totalNightDuration.plusHours(2)
        )

        // Exact last-third math: duration(lastThirdStart..fajr) == totalNightDuration / 3 (within 2s rounding)
        val winterLastThirdLen = Duration.between(winterNight.lastThirdStart.toInstant(), winterNight.nightEndFajr.toInstant()).seconds
        val expectedWinterThird = winterNight.totalNightDuration.seconds / 3L
        assertTrue(kotlin.math.abs(winterLastThirdLen - expectedWinterThird) <= 2L)

        // Last third start clock time differs between winter and summer (proving dynamic calculation!)
        assertNotEquals(winterNight.lastThirdStart.toLocalTime(), summerNight.lastThirdStart.toLocalTime())

        // Before-last-third mode shifts cleanly by chosen minutes
        val before30 = sunnahCalculator.resolveQiyamTriggerTime(
            SunnahReminderSettings(
                qiyamEnabled = true,
                qiyamMode = QiyamReminderMode.BEFORE_LAST_THIRD,
                qiyamMinutesBeforeLastThird = 30
            ),
            winterNight
        )
        assertTrue(before30.isValid)
        assertEquals(winterNight.lastThirdStart.minusMinutes(30), before30.candidateTime)

        // Daytime custom time ("14:00") must be strictly rejected for Qiyam
        val invalidDaytime = sunnahCalculator.resolveQiyamTriggerTime(
            SunnahReminderSettings(
                qiyamEnabled = true,
                qiyamMode = QiyamReminderMode.CUSTOM_TIME,
                qiyamCustomTimeHHmm = "14:00"
            ),
            winterNight
        )
        assertFalse(invalidDaytime.isValid)
    }

    @Test
    fun `all nawafil default off and scheduling plus verified delivery deduplicate cleanly`() = runBlocking {
        // 1. All voluntary reminders MUST default to OFF
        val defaults = SunnahReminderSettings()
        assertFalse(defaults.duhaEnabled)
        assertFalse(defaults.qiyamEnabled)
        assertFalse(defaults.witrEnabled)
        assertFalse(defaults.rawatibEnabled)

        val settings = alexandriaSettings()
        val now = ZonedDateTime.of(2025, 5, 10, 4, 0, 0, 0, ZoneId.of("Africa/Cairo")).toInstant()
        assertTrue(scheduler.syncAllSunnahAlarms(settings, defaults, now).isEmpty())

        // 2. Enable Qiyam + Witr + ONLY 2 selective Rawatib slots -> exactly 4 sunnah alarms scheduled
        val selective = defaults.copy(
            qiyamEnabled = true,
            qiyamMode = QiyamReminderMode.AT_LAST_THIRD_START,
            witrEnabled = true,
            witrTimeHHmm = "22:30",
            rawatibEnabled = true,
            rawatibFajrBefore = true,
            rawatibDhuhrBefore = false,
            rawatibDhuhrAfter = false,
            rawatibMaghribAfter = true,
            rawatibIshaAfter = false
        )
        val scheduled = scheduler.syncAllSunnahAlarms(settings, selective, now)
        assertEquals(4, scheduled.size)
        assertTrue(scheduled.any { it.slot == SunnahAlarmSlot.QIYAM })
        assertTrue(scheduled.any { it.slot == SunnahAlarmSlot.WITR })
        assertTrue(scheduled.any { it.slot == SunnahAlarmSlot.RAWATIB_FAJR_BEFORE })
        assertTrue(scheduled.any { it.slot == SunnahAlarmSlot.RAWATIB_MAGHRIB_AFTER })

        // 3. Verified delivery + atomic deduplication
        shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        val dedupKey = SunnahAlarmPlanner.buildDedupKey(SunnahAlarmSlot.QIYAM, "2025-05-10")
        assertTrue(
            scheduler.deliverScheduledSunnahNotification(
                slot = SunnahAlarmSlot.QIYAM,
                dedupKey = dedupKey,
                dateString = "2025-05-10",
                cityNameAr = "الإسكندرية",
                sunnahSettings = selective,
                notificationRepository = notificationRepository
            )
        )
        // Duplicate trigger for same night MUST be suppressed
        assertFalse(
            scheduler.deliverScheduledSunnahNotification(
                slot = SunnahAlarmSlot.QIYAM,
                dedupKey = dedupKey,
                dateString = "2025-05-10",
                cityNameAr = "الإسكندرية",
                sunnahSettings = selective,
                notificationRepository = notificationRepository
            )
        )
    }

    @Test
    fun `sunnah reminders screen displays calculated windows and persists custom toggles`() {
        shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        val alex = EgyptCitiesCatalog.cities.first { it.id == "alexandria" }
        runBlocking {
            prayerRepository.selectManualCity(alex)
        }

        val vm = SunnahRemindersViewModel(prayerRepository, sunnahRepository, sunnahCalculator, scheduler)

        composeRule.setContent {
            ZikriTheme {
                SunnahRemindersScreen(
                    viewModel = vm,
                    onBackClick = {},
                    onOpenCitySettingsClick = {},
                    onPreviewContentClick = {}
                )
            }
        }

        awaitCondition { !vm.uiState.value.isLoading && vm.uiState.value.dailyWindows != null }
        composeRule.onNodeWithTag("sunnah_windows_summary_card").assertIsDisplayed()

        // Enable Duha
        composeRule.onNodeWithTag("sunnah_reminders_list")
            .performScrollToNode(hasTestTag("sunnah_duha_card"))
        composeRule.onNodeWithTag("sunnah_duha_switch").performClick()
        awaitCondition { vm.uiState.value.sunnahSettings.duhaEnabled }

        // Scroll Qiyam card cleanly to the upper/middle area (above any active Snackbar) and enable Qiyam
        composeRule.onNodeWithTag("sunnah_reminders_list")
            .performScrollToNode(hasTestTag("sunnah_witr_card"))
        composeRule.onNodeWithTag("sunnah_qiyam_switch").performClick()
        awaitCondition { vm.uiState.value.sunnahSettings.qiyamEnabled }

        val alarmManager = app.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        assertTrue(shadowOf(alarmManager).scheduledAlarms.isNotEmpty())
    }
}
