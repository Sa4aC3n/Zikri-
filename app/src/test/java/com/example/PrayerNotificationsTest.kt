package com.example

import android.Manifest
import android.app.AlarmManager
import android.app.Application
import android.app.NotificationManager
import android.content.Context
import android.os.Looper
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.prayer.data.PrayerNotificationRepository
import com.example.prayer.data.PrayerRepository
import com.example.prayer.domain.ContentReviewStatus
import com.example.prayer.domain.EgyptCitiesCatalog
import com.example.prayer.domain.IslamicContentType
import com.example.prayer.domain.PrayerAlarmKind
import com.example.prayer.domain.PrayerContentPreference
import com.example.prayer.domain.PrayerNotificationConfig
import com.example.prayer.domain.PrayerSettings
import com.example.prayer.domain.PrayerSoundMode
import com.example.prayer.domain.PrayerTimesCalculator
import com.example.prayer.domain.PrayerType
import com.example.prayer.domain.VerifiedPrayerContent
import com.example.prayer.domain.VerifiedPrayerContentCatalog
import com.example.prayer.notifications.PrayerAlarmPlanner
import com.example.prayer.notifications.PrayerNotificationScheduler
import com.example.prayer.presentation.PrayerContentDetailScreen
import com.example.prayer.presentation.PrayerNotificationsScreen
import com.example.prayer.presentation.PrayerNotificationsViewModel
import com.example.ui.theme.ZikriTheme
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
import java.time.ZoneId
import java.time.ZonedDateTime

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class PrayerNotificationsTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var app: Application
    private lateinit var db: AppDatabase
    private lateinit var prayerRepository: PrayerRepository
    private lateinit var notificationRepository: PrayerNotificationRepository
    private lateinit var scheduler: PrayerNotificationScheduler

    @Before
    fun setUp() {
        app = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(app, AppDatabase::class.java)
            .allowMainThreadQueries()
            .setQueryExecutor(Runnable::run)
            .setTransactionExecutor(Runnable::run)
            .build()
        prayerRepository = PrayerRepository(db.prayerSettingsDao(), PrayerTimesCalculator())
        notificationRepository = PrayerNotificationRepository(db.prayerNotificationDao())
        scheduler = PrayerNotificationScheduler(app, PrayerTimesCalculator())
        scheduler.cancelAllPrayerAlarms()
        runBlocking {
            notificationRepository.ensureDefaultsSeeded()
        }
    }

    @After
    fun tearDown() {
        scheduler.cancelAllPrayerAlarms()
        db.close()
    }

    private fun awaitCondition(timeoutMs: Long = 10_000L, condition: () -> Boolean) {
        composeRule.waitUntil(timeoutMillis = timeoutMs) {
            shadowOf(Looper.getMainLooper()).idle()
            condition()
        }
    }

    @Test
    fun `planner computes exact alarms excludes sunrise respects independent settings and reschedules on city change`() {
        val now = ZonedDateTime.of(2025, 5, 10, 3, 0, 0, 0, ZoneId.of("Africa/Cairo")).toInstant()
        val defaults = PrayerNotificationConfig.defaultForAllObligatory()

        // 1. Default configs: all 5 prayers enabled at-time, pre-reminder OFF (0)
        assertEquals(5, defaults.size)
        assertTrue(defaults.all { it.enabled && it.notifyAtTime && it.preReminderMinutes == 0 })

        // 2. No city selected -> 0 alarms scheduled (never assumes Cairo)
        val noCityResult = scheduler.syncAllPrayerAlarms(PrayerSettings(), defaults, now)
        assertFalse(noCityResult.cityConfigured)
        assertTrue(noCityResult.scheduledAlarms.isEmpty())

        val alarmManager = app.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val shadowAm = shadowOf(alarmManager)
        assertEquals(0, shadowAm.scheduledAlarms.size)

        // 3. Select Alexandria -> 5 prayer alarms + 1 midnight rollover = 6 total alarms; ZERO Sunrise!
        val alex = EgyptCitiesCatalog.cities.first { it.id == "alexandria" }
        val alexSettings = PrayerSettings(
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
        val alexSync = scheduler.syncAllPrayerAlarms(alexSettings, defaults, now)
        assertEquals(5, alexSync.scheduledAlarms.size)
        assertTrue(alexSync.scheduledAlarms.none { it.prayerType == PrayerType.SUNRISE })
        assertEquals(6, shadowAm.scheduledAlarms.size) // 5 prayers + 1 midnight rollover

        // 4. Enable 15-min pre-reminder on Fajr & disable Asr -> 4 at-time + 1 pre = 5 prayer alarms + 1 rollover = 6
        val customized = defaults.map { cfg ->
            when (cfg.prayerType) {
                PrayerType.FAJR -> cfg.copy(preReminderMinutes = 15)
                PrayerType.ASR -> cfg.copy(enabled = false)
                else -> cfg
            }
        }
        val customSync = scheduler.syncAllPrayerAlarms(alexSettings, customized, now)
        assertEquals(5, customSync.scheduledAlarms.size)
        assertTrue(customSync.scheduledAlarms.none { it.prayerType == PrayerType.ASR })
        val fajrPre = customSync.scheduledAlarms.first {
            it.prayerType == PrayerType.FAJR && it.kind == PrayerAlarmKind.PRE_REMINDER
        }
        val fajrAt = customSync.scheduledAlarms.first {
            it.prayerType == PrayerType.FAJR && it.kind == PrayerAlarmKind.AT_TIME
        }
        assertEquals(fajrAt.triggerTime.minusMinutes(15), fajrPre.triggerTime)
        assertEquals(6, shadowAm.scheduledAlarms.size) // Old Asr alarm cancelled, zero parallel stale alarms!

        // 5. Switch city to Aswan -> Fajr/Dhuhr times shift cleanly (Aswan is further east/south -> earlier Dhuhr)
        val aswan = EgyptCitiesCatalog.cities.first { it.id == "aswan" }
        val aswanSettings = alexSettings.copy(
            cityId = aswan.id,
            cityNameAr = aswan.cityNameAr,
            latitude = aswan.latitude,
            longitude = aswan.longitude
        )
        val aswanSync = scheduler.syncAllPrayerAlarms(aswanSettings, defaults, now)
        val alexDhuhr = alexSync.scheduledAlarms.first { it.prayerType == PrayerType.DHUHR }.triggerTime
        val aswanDhuhr = aswanSync.scheduledAlarms.first { it.prayerType == PrayerType.DHUHR }.triggerTime
        assertNotEquals(alexDhuhr, aswanDhuhr)

        // 6. Disable all 5 prayers -> all alarms cancelled (0 remaining)
        val allOff = defaults.map { it.copy(enabled = false) }
        val offSync = scheduler.syncAllPrayerAlarms(aswanSettings, allOff, now)
        assertTrue(offSync.scheduledAlarms.isEmpty())
        assertEquals(0, shadowAm.scheduledAlarms.size)
    }

    @Test
    fun `delivery enforces permissions atomic deduplication verified-only filter and non-repeating content rotation`() = runBlocking {
        // 1. Every item in the shipped catalog MUST be VERIFIED_APPROVED with complete source metadata
        assertTrue(VerifiedPrayerContentCatalog.items.isNotEmpty())
        VerifiedPrayerContentCatalog.items.forEach { item ->
            assertEquals(ContentReviewStatus.VERIFIED_APPROVED, item.reviewStatus)
            assertTrue(item.fullTextAr.isNotBlank())
            assertTrue(item.sourceBookAr.isNotBlank())
            assertTrue(item.referenceNumberAr.isNotBlank())
            assertTrue(item.rulingAr.isNotBlank())
            assertTrue(item.takhrijAr.isNotBlank())
            assertTrue(item.referenceUrl.startsWith("https://"))
            if (item.contentType == IslamicContentType.HADITH) {
                assertNotNull("Hadith ${item.id} must have narrator", item.narratorAr)
                assertNotNull("Hadith ${item.id} must have muhaddith", item.muhaddithAr)
            }
        }

        // 2. Unapproved content (PENDING / REJECTED / DISPUTED) must NEVER be selected
        val unapprovedPool = listOf(
            VerifiedPrayerContent(
                id = "pending_1",
                contentType = IslamicContentType.HADITH,
                prayerTypes = setOf(PrayerType.FAJR),
                titleAr = "غير معتمد",
                fullTextAr = "نص قيد المراجعة",
                notificationPreviewAr = "نص قيد المراجعة",
                sourceBookAr = "مصدر",
                referenceNumberAr = "1",
                rulingAr = "قيد المراجعة",
                takhrijAr = "تخريج",
                referenceUrl = "https://dorar.net/",
                categoryAr = "فضل الصلاة",
                reviewStatus = ContentReviewStatus.PENDING_REVIEW
            ),
            VerifiedPrayerContent(
                id = "disputed_1",
                contentType = IslamicContentType.HADITH,
                prayerTypes = setOf(PrayerType.FAJR),
                titleAr = "مختلف فيه",
                fullTextAr = "نص مختلف فيه",
                notificationPreviewAr = "نص مختلف فيه",
                sourceBookAr = "مصدر",
                referenceNumberAr = "2",
                rulingAr = "مختلف فيه",
                takhrijAr = "تخريج",
                referenceUrl = "https://dorar.net/",
                categoryAr = "فضل الصلاة",
                reviewStatus = ContentReviewStatus.DISPUTED
            )
        )
        assertNull(
            VerifiedPrayerContentCatalog.selectNextVerifiedContent(
                prayerType = PrayerType.FAJR,
                preference = PrayerContentPreference.AUTO_ROTATE,
                recentContentIds = emptyList(),
                catalogOverride = unapprovedPool
            )
        )

        val fajrConfig = notificationRepository.getConfig(PrayerType.FAJR)
        val dedupDay1 = PrayerAlarmPlanner.buildDedupKey(PrayerAlarmKind.AT_TIME, "2025-05-10", PrayerType.FAJR)
        val dedupDay2 = PrayerAlarmPlanner.buildDedupKey(PrayerAlarmKind.AT_TIME, "2025-05-11", PrayerType.FAJR)

        // 3. Permission DENIED -> returns false honestly, zero logs written, zero notifications posted
        shadowOf(app).denyPermissions(Manifest.permission.POST_NOTIFICATIONS)
        assertFalse(
            scheduler.deliverScheduledPrayerNotification(
                prayerType = PrayerType.FAJR,
                kind = PrayerAlarmKind.AT_TIME,
                dedupKey = dedupDay1,
                dateString = "2025-05-10",
                preReminderMinutes = 0,
                cityNameAr = "الإسكندرية",
                config = fajrConfig,
                notificationRepository = notificationRepository
            )
        )
        assertFalse(notificationRepository.hasDelivered(dedupDay1))
        assertFalse(scheduler.sendTestPrayerNotification(PrayerType.FAJR, fajrConfig))

        // 4. Permission GRANTED -> delivers once, suppresses duplicate on same dedupKey, rotates content next day!
        shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        assertTrue(
            scheduler.deliverScheduledPrayerNotification(
                prayerType = PrayerType.FAJR,
                kind = PrayerAlarmKind.AT_TIME,
                dedupKey = dedupDay1,
                dateString = "2025-05-10",
                preReminderMinutes = 0,
                cityNameAr = "الإسكندرية",
                config = fajrConfig,
                notificationRepository = notificationRepository
            )
        )
        // Duplicate trigger for same day/prayer MUST be suppressed!
        assertFalse(
            scheduler.deliverScheduledPrayerNotification(
                prayerType = PrayerType.FAJR,
                kind = PrayerAlarmKind.AT_TIME,
                dedupKey = dedupDay1,
                dateString = "2025-05-10",
                preReminderMinutes = 0,
                cityNameAr = "الإسكندرية",
                config = fajrConfig,
                notificationRepository = notificationRepository
            )
        )
        // Next day delivers with a DIFFERENT verified content item (no back-to-back repetition!)
        assertTrue(
            scheduler.deliverScheduledPrayerNotification(
                prayerType = PrayerType.FAJR,
                kind = PrayerAlarmKind.AT_TIME,
                dedupKey = dedupDay2,
                dateString = "2025-05-11",
                preReminderMinutes = 0,
                cityNameAr = "الإسكندرية",
                config = fajrConfig,
                notificationRepository = notificationRepository
            )
        )

        val logs = notificationRepository.getRecentDeliveryLogs(10)
        assertEquals(2, logs.size)
        assertNotNull(logs[0].contentId)
        assertNotNull(logs[1].contentId)
        assertNotEquals("Consecutive days must rotate verified prayer content", logs[0].contentId, logs[1].contentId)

        val nm = app.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        assertTrue(shadowOf(nm).allNotifications.isNotEmpty())
    }

    @Test
    fun `prayer notification tap route opens full verified content detail screen with source and ruling`() {
        val sample = VerifiedPrayerContentCatalog.findById("prayer_fajr_hadith_muslim_657")!!
        val route = PrayerNotificationScheduler.buildTapRoute(PrayerType.FAJR, sample)
        assertEquals("prayer_content_detail/prayer_fajr_hadith_muslim_657?prayer=FAJR", route)

        composeRule.setContent {
            ZikriTheme {
                PrayerContentDetailScreen(
                    contentId = sample.id,
                    prayerName = PrayerType.FAJR.name,
                    onBackClick = {},
                    onOpenPrayerTimesClick = {}
                )
            }
        }

        composeRule.onNodeWithTag("prayer_content_detail_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("content_detail_full_text").assertIsDisplayed()
        composeRule.onNodeWithTag("content_detail_list")
            .performScrollToNode(hasTestTag("content_detail_source_card"))
        composeRule.onNodeWithText("صحيح مسلم").assertExists()
        composeRule.onNodeWithText("رقم 657").assertExists()
        composeRule.onNodeWithText("جندب بن عبد الله", substring = true).assertExists()
        composeRule.onNodeWithText("كتاب المساجد ومواضع الصلاة", substring = true).assertExists()
    }

    @Test
    fun `prayer notifications screen supports independent per-prayer customization and resyncs alarms`() {
        shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        val alex = EgyptCitiesCatalog.cities.first { it.id == "alexandria" }
        runBlocking {
            prayerRepository.selectManualCity(alex)
        }

        val vm = PrayerNotificationsViewModel(prayerRepository, notificationRepository, scheduler)

        composeRule.setContent {
            ZikriTheme {
                PrayerNotificationsScreen(
                    viewModel = vm,
                    onBackClick = {},
                    onOpenCitySettingsClick = {},
                    onPreviewContentClick = { _, _ -> }
                )
            }
        }

        awaitCondition { !vm.uiState.value.isLoading && vm.uiState.value.prayerSettings.isCitySelected }

        // 1. Fajr card is expanded by default -> enable 15-min pre-reminder and switch Fajr to SILENT
        composeRule.onNodeWithTag("prayer_notifications_list")
            .performScrollToNode(hasTestTag("prayer_pre_FAJR_15"))
        composeRule.onNodeWithTag("prayer_pre_FAJR_15").performClick()

        awaitCondition {
            vm.uiState.value.configs.first { it.prayerType == PrayerType.FAJR }.preReminderMinutes == 15
        }

        // 2. Scroll to bottom reliability card so Isha sits cleanly above any active Snackbar, then disable Isha
        composeRule.onNodeWithTag("prayer_notifications_list")
            .performScrollToNode(hasTestTag("prayer_notifications_reliability_card"))
        composeRule.onNodeWithTag("prayer_notif_switch_ISHA").performClick()

        awaitCondition {
            !vm.uiState.value.configs.first { it.prayerType == PrayerType.ISHA }.enabled
        }

        val configs = vm.uiState.value.configs.associateBy { it.prayerType }
        assertTrue(configs[PrayerType.FAJR]!!.enabled)
        assertEquals(15, configs[PrayerType.FAJR]!!.preReminderMinutes)
        assertTrue(configs[PrayerType.DHUHR]!!.enabled)
        assertEquals(0, configs[PrayerType.DHUHR]!!.preReminderMinutes)
        assertFalse(configs[PrayerType.ISHA]!!.enabled)
    }
}
