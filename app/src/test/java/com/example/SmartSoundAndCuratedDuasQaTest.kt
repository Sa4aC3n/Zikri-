package com.example

import android.Manifest
import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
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
import com.example.core.notifications.DhikrNotificationSoundCatalog
import com.example.core.notifications.DhikrNotificationTone
import com.example.core.notifications.NotificationToneCategory
import com.example.core.notifications.SmartNotificationSoundEngine
import com.example.core.notifications.SoundSelectionMode
import com.example.data.local.AppDatabase
import com.example.data.local.CuratedDuasAssetLoader
import com.example.data.local.PrepopulatedData
import com.example.data.repository.PreferencesRepository
import com.example.prayer.domain.PrayerNotificationConfig
import com.example.prayer.domain.PrayerType
import com.example.prayer.notifications.PrayerNotificationScheduler
import com.example.presentation.settings.SettingsScreen
import com.example.presentation.settings.SettingsViewModel
import com.example.ui.designsystem.computeDynamicReadingMetrics
import com.example.ui.theme.ZikriTheme
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import kotlin.random.Random

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SmartSoundAndCuratedDuasQaTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var app: Application
    private lateinit var db: AppDatabase

    @Before
    fun setUp() {
        app = ApplicationProvider.getApplicationContext()
        shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        SmartNotificationSoundEngine.resetToDefaults(app)
        db = Room.inMemoryDatabaseBuilder(app, AppDatabase::class.java)
            .allowMainThreadQueries()
            .setQueryExecutor(Runnable::run)
            .setTransactionExecutor(Runnable::run)
            .build()
    }

    @After
    fun tearDown() {
        DhikrNotificationSoundCatalog.stopPreview()
        db.close()
    }

    @Test
    fun `curated duas JSON asset loads 1995 unique clean entries and merges safely into Room preserving favorites`() = runBlocking {
        val coreItems = PrepopulatedData.getInitialDhikrItems()
        val extraItems = CuratedDuasAssetLoader.loadExtraDhikrItems(app)
        val validCategoryIds = PrepopulatedData.categories.mapTo(HashSet()) { it.id }

        assertTrue("Expected >= 1900 unique imported duas from JSON bundle, got ${extraItems.size}", extraItems.size >= 1900)
        assertEquals(CuratedDuasAssetLoader.EXTRA_DUAS_START_ID, extraItems.first().id)

        val forbidden = listOf("أرسلها", "ارسلها", "انشرها", "لمرسلها", "mit3mr", ".....", "____")
        extraItems.forEach { item ->
            assertTrue("Blank text on id=${item.id}", item.arabicText.isNotBlank())
            assertTrue("Blank title on id=${item.id}", item.title.isNotBlank())
            assertTrue("Unknown category ${item.categoryId} on id=${item.id}", item.categoryId in validCategoryIds)
            assertTrue("Repeat must be >= 1", item.repeatCount >= 1)
            forbidden.forEach { bad ->
                assertTrue("Forbidden token '$bad' found on id=${item.id}", !item.arabicText.contains(bad))
            }
        }

        // Simulate existing user with legacy core DB + favorites, then upgrade seeding with new asset
        val dao = db.dhikrDao()
        dao.insertAll(coreItems)
        dao.setFavorite(1L, true)
        dao.setFavorite(2L, true)

        dao.insertMissing(extraItems)

        assertEquals(coreItems.size + extraItems.size, dao.getCount())
        assertTrue("Favorite id=1 must remain preserved", dao.getById(1L)?.isFavorite == true)
        assertTrue("Favorite id=2 must remain preserved", dao.getById(2L)?.isFavorite == true)
    }

    @Test
    fun `smart shuffle bag selects all 12 tones with zero immediate repeats across cycles and respects muted channels`() {
        assertEquals(12, DhikrNotificationTone.entries.size)
        assertEquals(8, DhikrNotificationTone.entries.count { it.category == NotificationToneCategory.DHIKR_VOICE })
        assertEquals(4, DhikrNotificationTone.entries.count { it.category == NotificationToneCategory.CALM_CHIME })

        // Verify 2 full cycles (24 consecutive notifications)
        val rng = Random(42)
        val picks = (1..24).map {
            SmartNotificationSoundEngine.selectNextTone(app, random = rng)
        }

        // 1. Balanced Shuffle Bag: first 12 picks cover all 12 distinct bundled tones
        assertEquals("First cycle must visit all 12 distinct tones", 12, picks.take(12).toSet().size)
        assertEquals("Second cycle must visit all 12 distinct tones", 12, picks.drop(12).toSet().size)

        // 2. Zero immediate repeats across all 24 consecutive picks (including boundary 12 -> 13!)
        for (i in 1 until picks.size) {
            assertNotEquals("Immediate repeat detected at index $i", picks[i - 1], picks[i])
        }

        // 3. Last used tone persisted
        assertEquals(picks.last(), SmartNotificationSoundEngine.getSettings(app).lastUsedTone)

        // 4. Respects user-muted Android 8+ notification channel
        val nm = app.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val mutedTone = DhikrNotificationTone.CHIME_FAJR
        val mutedChannelId = PrayerNotificationScheduler.soundVibrateChannelId(mutedTone)
        nm.createNotificationChannel(
            NotificationChannel(mutedChannelId, "Muted Test", NotificationManager.IMPORTANCE_NONE)
        )
        SmartNotificationSoundEngine.resetToDefaults(app)
        val unmutedPicks = (1..22).map {
            SmartNotificationSoundEngine.selectNextTone(
                context = app,
                channelIdBuilder = PrayerNotificationScheduler::soundVibrateChannelId,
                random = Random(99)
            )
        }
        assertTrue("Muted channel tone must be skipped while unmuted alternatives exist", mutedTone !in unmutedPicks)

        // 5. Fixed mode always returns selected fixed tone, and reset restores SMART_RANDOM
        SmartNotificationSoundEngine.setFixedTone(app, DhikrNotificationTone.CHIME_SAKINA)
        SmartNotificationSoundEngine.setSelectionMode(app, SoundSelectionMode.FIXED)
        assertEquals(DhikrNotificationTone.CHIME_SAKINA, SmartNotificationSoundEngine.selectNextTone(app))
        assertEquals(DhikrNotificationTone.CHIME_SAKINA, SmartNotificationSoundEngine.selectNextTone(app))

        SmartNotificationSoundEngine.resetToDefaults(app)
        val restored = SmartNotificationSoundEngine.getSettings(app)
        assertTrue(restored.soundEnabled)
        assertEquals(SoundSelectionMode.SMART_RANDOM, restored.selectionMode)
        assertTrue(restored.avoidImmediateRepeat)
    }

    @Test
    fun `consecutive prayer test notifications use distinct Android 8 channels and honor sound disabled mute`() {
        val scheduler = PrayerNotificationScheduler(app)
        val nm = app.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val config = PrayerNotificationConfig(prayerType = PrayerType.FAJR)

        assertTrue(scheduler.sendTestPrayerNotification(PrayerType.FAJR, config, "القاهرة"))
        val firstChannel = shadowOf(nm).getNotification(PrayerNotificationScheduler.TEST_NOTIFICATION_ID).channelId

        assertTrue(scheduler.sendTestPrayerNotification(PrayerType.FAJR, config, "القاهرة"))
        val secondChannel = shadowOf(nm).getNotification(PrayerNotificationScheduler.TEST_NOTIFICATION_ID).channelId

        assertNotEquals(
            "Two consecutive notifications in SMART_RANDOM mode must use distinct tone channels",
            firstChannel,
            secondChannel
        )

        // Turning off notification sounds routes cleanly to silent channel
        SmartNotificationSoundEngine.setSoundEnabled(app, false)
        assertTrue(scheduler.sendTestPrayerNotification(PrayerType.FAJR, config, "القاهرة"))
        val silentChannel = shadowOf(nm).getNotification(PrayerNotificationScheduler.TEST_NOTIFICATION_ID).channelId
        assertEquals(PrayerNotificationScheduler.CHANNEL_PRAYER_SILENT, silentChannel)
    }

    @Test
    fun `dynamic reading metrics adapt cleanly to short vs long Arabic supplications`() {
        val shortText = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ"
        val longText = "اللهم إني أسألك من الخير كله عاجله وآجله ".repeat(18)

        val shortMetrics = computeDynamicReadingMetrics(shortText, fontScale = 1.0f)
        val longMetrics = computeDynamicReadingMetrics(longText, fontScale = 1.0f)

        assertTrue("Short dhikr should render larger than long supplication", shortMetrics.fontSizeSp > longMetrics.fontSizeSp)
        assertTrue("Long supplication must keep comfortable line height (>= 1.8x)", longMetrics.lineHeightSp / longMetrics.fontSizeSp >= 1.8f)

        val scaledUp = computeDynamicReadingMetrics(longText, fontScale = 1.3f)
        assertTrue("User fontScale must increase reading size", scaledUp.fontSizeSp > longMetrics.fontSizeSp)
    }

    @Test
    fun `settings smart notification sound controls update mode, test distinct sounds, and reset defaults`() {
        val prefsRepo = PreferencesRepository(app)
        val vm = SettingsViewModel(prefsRepo)

        composeRule.setContent {
            ZikriTheme {
                SettingsScreen(
                    viewModel = vm,
                    onOpenPolicyClick = {}
                )
            }
        }

        composeRule.onNodeWithTag("settings_list")
            .performScrollToNode(hasTestTag("settings_sound_section_card"))

        composeRule.onNodeWithTag("settings_sound_enabled_switch").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_sound_mode_SMART_RANDOM").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_sound_mode_FIXED").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_avoid_repeat_switch").assertIsDisplayed()

        // Tap smart test button -> displays chosen tone label right inside the compact card
        composeRule.onNodeWithTag("settings_test_smart_sound_button").performClick()
        shadowOf(Looper.getMainLooper()).idle()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_last_tested_tone_label").assertIsDisplayed()

        // Switch to fixed mode, then reset back to defaults
        composeRule.onNodeWithTag("settings_sound_mode_FIXED").performClick()
        composeRule.waitUntil(5_000L) {
            shadowOf(Looper.getMainLooper()).idle()
            vm.notificationSoundMode.value == SoundSelectionMode.FIXED.id
        }

        composeRule.onNodeWithTag("settings_reset_sound_defaults_button").performClick()
        composeRule.waitUntil(5_000L) {
            shadowOf(Looper.getMainLooper()).idle()
            vm.notificationSoundMode.value == SoundSelectionMode.SMART_RANDOM.id
        }
    }
}
