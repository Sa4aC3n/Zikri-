package com.example

import android.app.Application
import android.app.NotificationManager
import android.content.Context
import android.os.Looper
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.hasTestTag
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.core.notifications.DhikrNotificationSoundCatalog
import com.example.core.notifications.DhikrNotificationTone
import com.example.data.local.AppDatabase
import com.example.data.local.PrepopulatedData
import com.example.data.repository.DhikrRepository
import com.example.data.repository.PreferencesRepository
import com.example.fasting.notifications.FastingReminderScheduler
import com.example.prayer.notifications.PrayerNotificationScheduler
import com.example.presentation.components.DhikrCard
import com.example.presentation.detail.DhikrDetailPagerScreen
import com.example.presentation.detail.DhikrDetailViewModel
import com.example.presentation.navigation.Screen
import com.example.presentation.navigation.bottomNavItems
import com.example.presentation.settings.SettingsScreen
import com.example.presentation.settings.SettingsViewModel
import com.example.tracker.reminders.TrackerReminderScheduler
import com.example.ui.theme.ZikriTheme
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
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
class DhikrCountersAndAudioNotificationTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var app: Application
    private lateinit var db: AppDatabase
    private lateinit var dhikrRepo: DhikrRepository
    private lateinit var prefsRepo: PreferencesRepository

    @Before
    fun setUp() {
        app = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(app, AppDatabase::class.java)
            .allowMainThreadQueries()
            .setQueryExecutor(Runnable::run)
            .setTransactionExecutor(Runnable::run)
            .build()
        runBlocking {
            db.dhikrDao().insertAll(PrepopulatedData.getInitialDhikrItems())
        }
        dhikrRepo = DhikrRepository(db.dhikrDao(), db.progressDao())
        prefsRepo = PreferencesRepository(app)
        DhikrNotificationSoundCatalog.setSelectedTone(app, DhikrNotificationTone.DEFAULT)
    }

    @After
    fun tearDown() {
        DhikrNotificationSoundCatalog.stopPreview()
        db.close()
    }

    private fun awaitCondition(timeoutMs: Long = 10_000L, condition: () -> Boolean) {
        composeRule.waitUntil(timeoutMillis = timeoutMs) {
            shadowOf(Looper.getMainLooper()).idle()
            condition()
        }
    }

    @Test
    fun `dhikr detail counter preserves page index on every tap and next plus khushu navigation work reliably`() {
        val vm = DhikrDetailViewModel(
            dhikrRepository = dhikrRepo,
            preferencesRepository = prefsRepo,
            categoryId = "morning",
            initialDhikrId = null
        )

        composeRule.setContent {
            ZikriTheme {
                DhikrDetailPagerScreen(
                    viewModel = vm,
                    onBackClick = {}
                )
            }
        }

        awaitCondition { !vm.uiState.value.isLoading && vm.uiState.value.items.size >= 3 }

        val firstItem = vm.uiState.value.items[0] // repeat = 1
        val secondItem = vm.uiState.value.items[1] // repeat = 3
        val thirdItem = vm.uiState.value.items[2]
        assertEquals(0, vm.uiState.value.currentIndex)

        // 1. Tap counter on item 0 -> completes and triggers celebration
        composeRule.onNodeWithTag("dhikr_counter_button_${firstItem.id}")
            .performScrollTo()
            .performClick()
        awaitCondition {
            vm.uiState.value.items[0].completedTodayCount == 1 && vm.uiState.value.showCelebration
        }

        // 2. Tap Celebration "التالي" -> advances cleanly to page 1 and hides celebration
        composeRule.onNodeWithTag("celebration_next_button").performClick()
        awaitCondition { vm.uiState.value.currentIndex == 1 && !vm.uiState.value.showCelebration }

        // 3. Tap counter on item 1 three times -> currentIndex MUST stay at 1 (never reset to 0!)
        for (expectedCount in 1..secondItem.repeatCount) {
            composeRule.onNodeWithTag("dhikr_counter_button_${secondItem.id}")
                .performScrollTo()
                .performClick()
            awaitCondition {
                vm.uiState.value.currentIndex == 1 &&
                    vm.uiState.value.items[1].completedTodayCount == expectedCount
            }
        }
        assertTrue("Celebration should show on reaching target count", vm.uiState.value.showCelebration)

        // Dismiss celebration, then use permanent bottom Next/Previous bar
        composeRule.onNodeWithTag("celebration_dismiss_button").performClick()
        awaitCondition { !vm.uiState.value.showCelebration }

        composeRule.onNodeWithTag("dhikr_next_button").assertIsDisplayed().performClick()
        awaitCondition { vm.uiState.value.currentIndex == 2 }

        composeRule.onNodeWithTag("dhikr_prev_button").assertIsDisplayed().performClick()
        awaitCondition { vm.uiState.value.currentIndex == 1 }

        // 4. Enter Khushu mode and verify Next button advances index cleanly
        composeRule.onNodeWithTag("khushu_mode_toggle").performClick()
        composeRule.onNodeWithTag("khushu_next_button").assertIsDisplayed().performClick()
        awaitCondition { vm.uiState.value.currentIndex == 2 }
    }

    @Test
    fun `dhikr card counter pill responds directly to clicks`() {
        val sampleItem = PrepopulatedData.getInitialDhikrItems().first { it.repeatCount == 3 }.toDomainModel()
        var taps = 0

        composeRule.setContent {
            ZikriTheme {
                DhikrCard(
                    item = sampleItem,
                    onIncrementCounter = { taps++ }
                )
            }
        }

        composeRule.onNodeWithTag("dhikr_card_counter_${sampleItem.id}").performClick()
        assertEquals(1, taps)
    }

    @Test
    fun `bundled compressed dhikr audio files resolve and configure all notification channels`() {
        // 1. All 12 compressed MP3 resources (8 dhikr voices + 4 calm acoustic chimes) exist in res/raw and are compact (< 70 KB each)
        assertEquals("Expected all 12 bundled notification tones", 12, DhikrNotificationTone.entries.size)
        DhikrNotificationTone.entries.forEach { tone ->
            val bytes = app.resources.openRawResource(tone.rawResId).use { it.readBytes() }
            assertTrue("Tone ${tone.id} must be non-empty", bytes.isNotEmpty())
            assertTrue("Tone ${tone.id} must be compressed (< 70KB), was ${bytes.size}", bytes.size < 70_000)
        }

        // 2. Switching tone updates channel ID and attaches exact raw dhikr sound URI on all 3 schedulers
        val nm = app.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val prayerScheduler = PrayerNotificationScheduler(app)
        val fastingScheduler = FastingReminderScheduler(app)
        val trackerScheduler = TrackerReminderScheduler(app)

        DhikrNotificationTone.entries.forEach { tone ->
            DhikrNotificationSoundCatalog.setSelectedTone(app, tone)
            prayerScheduler.ensureNotificationChannels(tone)
            fastingScheduler.ensureNotificationChannel(tone)
            trackerScheduler.ensureNotificationChannel(tone)

            val expectedUri = DhikrNotificationSoundCatalog.soundUriFor(app, tone)
            val prayerChannel = nm.getNotificationChannel(PrayerNotificationScheduler.soundVibrateChannelId(tone))
            val fastingChannel = nm.getNotificationChannel(FastingReminderScheduler.channelIdFor(tone))
            val trackerChannel = nm.getNotificationChannel(TrackerReminderScheduler.channelIdFor(tone))

            assertNotNull("Prayer channel missing for ${tone.id}", prayerChannel)
            assertNotNull("Fasting channel missing for ${tone.id}", fastingChannel)
            assertNotNull("Tracker channel missing for ${tone.id}", trackerChannel)
            assertEquals(expectedUri, prayerChannel!!.sound)
            assertEquals(expectedUri, fastingChannel!!.sound)
            assertEquals(expectedUri, trackerChannel!!.sound)
        }
    }

    @Test
    fun `ai tab removed and replaced with daily worship tracker tab while user curated duas are loaded`() {
        assertEquals(6, bottomNavItems.size)
        assertTrue(bottomNavItems.none { it.route == "ai" })
        assertTrue(bottomNavItems.any { it == Screen.Tracker && it.titleAr == "محاسبتي" })

        val items = PrepopulatedData.getInitialDhikrItems()
        assertTrue("Khatm al-Quran dua must be integrated", items.any { it.title.contains("دعاء ختم القرآن") })
        assertTrue("Personal munajat must be integrated", items.any { it.arabicText.contains("يارب هذه نعمك") || it.arabicText.contains("يا ربّ هذه نعمُك") })
        assertTrue("Qunut of Umar must be integrated", items.any { it.title.contains("عمر بن الخطاب") })
        assertTrue("Surah Al-Ankabut 69 must be integrated", items.any { it.quranSurah == "سورة العنكبوت" && it.quranVerse == "69" })
        assertTrue("Surah Nuh 10-12 must be integrated", items.any { it.quranSurah == "سورة نوح" && it.quranVerse == "10-12" })
        assertTrue("Surah Taha 124-126 must be integrated", items.any { it.quranSurah == "سورة طه" && it.quranVerse == "124-126" })
        assertTrue("Surah Al-Anbiya 19-20 must be integrated", items.any { it.quranSurah == "سورة الأنبياء" && it.quranVerse == "19-20" })
        assertFalse(
            "Unverified Prophetic attribution 'كان النبي يقول: إني عبد الله ولن يضيعني' must NOT appear",
            items.any { it.arabicText.contains("كان النبي") && it.arabicText.contains("لن يضيعني") }
        )
    }

    @Test
    fun `settings screen shows compact palette row, 3 side-by-side lighting tiles, and version popup on update card`() {
        val settingsVm = SettingsViewModel(prefsRepo)

        composeRule.setContent {
            ZikriTheme {
                SettingsScreen(
                    viewModel = settingsVm,
                    onOpenPolicyClick = {}
                )
            }
        }

        // 1. Compact palette row & 3 side-by-side lighting mode tiles are visible and interactive
        composeRule.onNodeWithTag("settings_palette_row").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_palette_GOLD").performClick()
        awaitCondition { settingsVm.themePalette.value == "GOLD" }

        composeRule.onNodeWithTag("settings_theme_mode_row").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_theme_mode_SYSTEM").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_theme_mode_LIGHT").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_theme_mode_DARK").assertIsDisplayed().performClick()
        awaitCondition { settingsVm.themeMode.value == "DARK" }

        // 2. Update app card opens version popup dialog showing installed BuildConfig version
        composeRule.onNodeWithTag("settings_list")
            .performScrollToNode(hasTestTag("settings_update_app_card"))
        composeRule.onNodeWithTag("settings_update_app_card").performClick()

        composeRule.onNodeWithTag("settings_update_dialog").assertIsDisplayed()
        composeRule.onNodeWithText("لديك الآن آخر نسخة من التطبيق").assertIsDisplayed()
        composeRule.onNodeWithText(
            "رقم الإصدار: ${BuildConfig.VERSION_NAME} (بناء ${BuildConfig.VERSION_CODE})"
        ).assertIsDisplayed()

        composeRule.onNodeWithTag("settings_update_close_button").performClick()
        composeRule.onNodeWithTag("settings_update_dialog").assertDoesNotExist()
    }
}
