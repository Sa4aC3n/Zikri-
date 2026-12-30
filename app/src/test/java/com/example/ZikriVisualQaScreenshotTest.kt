package com.example

import android.app.Application
import android.os.Looper
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.local.PrepopulatedData
import com.example.data.repository.DhikrRepository
import com.example.data.repository.PreferencesRepository
import com.example.prayer.data.PrayerRepository
import com.example.prayer.domain.EgyptCitiesCatalog
import com.example.prayer.domain.PrayerSettings
import com.example.prayer.domain.PrayerTimesCalculator
import com.example.prayer.presentation.PrayerTimesScreen
import com.example.prayer.presentation.PrayerTimesViewModel
import com.example.presentation.detail.DhikrDetailPagerScreen
import com.example.presentation.detail.DhikrDetailViewModel
import com.example.presentation.favorites.FavoritesScreen
import com.example.presentation.favorites.FavoritesViewModel
import com.example.presentation.home.HomeScreen
import com.example.presentation.home.HomeViewModel
import com.example.presentation.settings.SettingsScreen
import com.example.presentation.settings.SettingsViewModel
import com.example.tracker.data.TrackerRepository
import com.example.tracker.presentation.DailyTrackerViewModel
import com.example.tracker.presentation.DailyWorshipTrackerScreen
import com.example.ui.theme.ZikriTheme
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [34])
class ZikriVisualQaScreenshotTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var app: Application
    private lateinit var db: AppDatabase
    private lateinit var dhikrRepo: DhikrRepository
    private lateinit var prefsRepo: PreferencesRepository
    private lateinit var prayerRepo: PrayerRepository
    private lateinit var trackerRepo: TrackerRepository

    private val outDir: String
        get() = System.getProperty("zikri.screenshot.dir")
            ?: "src/test/screenshots/visual_qa"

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
            db.dhikrDao().setFavorite(1L, true)
            db.dhikrDao().setFavorite(2L, true)
            prayerRepo = PrayerRepository(db.prayerSettingsDao(), PrayerTimesCalculator())
            prayerRepo.selectManualCity(EgyptCitiesCatalog.cities.first())
            trackerRepo = TrackerRepository(db.trackerDao())
            trackerRepo.ensureDefaultsSeeded()
        }
        dhikrRepo = DhikrRepository(db.dhikrDao(), db.progressDao())
        prefsRepo = PreferencesRepository(app)
    }

    @After
    fun tearDown() {
        db.close()
    }

    private fun settle() {
        repeat(4) {
            shadowOf(Looper.getMainLooper()).idle()
            composeRule.waitForIdle()
        }
    }

    @Test
    fun capture_home_light() {
        val homeVm = HomeViewModel(dhikrRepo, prefsRepo)
        val prayerVm = PrayerTimesViewModel(prayerRepo)
        val trackerVm = DailyTrackerViewModel(trackerRepo)
        composeRule.setContent {
            val prayerState by prayerVm.uiState.collectAsStateWithLifecycle()
            val trackerState by trackerVm.uiState.collectAsStateWithLifecycle()
            ZikriTheme(darkTheme = false) {
                HomeScreen(
                    viewModel = homeVm,
                    onCategoryClick = { _, _ -> },
                    onDhikrClick = {},
                    onOpenSebhaClick = {},
                    prayerUiState = prayerState,
                    onOpenPrayerClick = {},
                    trackerUiState = trackerState,
                    onOpenTrackerClick = {}
                )
            }
        }
        settle()
        composeRule.onRoot().captureRoboImage("$outDir/home_light.png")
    }

    @Test
    fun capture_home_dark() {
        val homeVm = HomeViewModel(dhikrRepo, prefsRepo)
        val prayerVm = PrayerTimesViewModel(prayerRepo)
        val trackerVm = DailyTrackerViewModel(trackerRepo)
        composeRule.setContent {
            val prayerState by prayerVm.uiState.collectAsStateWithLifecycle()
            val trackerState by trackerVm.uiState.collectAsStateWithLifecycle()
            ZikriTheme(darkTheme = true) {
                HomeScreen(
                    viewModel = homeVm,
                    onCategoryClick = { _, _ -> },
                    onDhikrClick = {},
                    onOpenSebhaClick = {},
                    prayerUiState = prayerState,
                    onOpenPrayerClick = {},
                    trackerUiState = trackerState,
                    onOpenTrackerClick = {}
                )
            }
        }
        settle()
        composeRule.onRoot().captureRoboImage("$outDir/home_dark.png")
    }

    @Test
    @Config(qualifiers = "w840dp-h900dp-xhdpi", sdk = [34])
    fun capture_home_tablet_light() {
        val homeVm = HomeViewModel(dhikrRepo, prefsRepo)
        val prayerVm = PrayerTimesViewModel(prayerRepo)
        val trackerVm = DailyTrackerViewModel(trackerRepo)
        composeRule.setContent {
            val prayerState by prayerVm.uiState.collectAsStateWithLifecycle()
            val trackerState by trackerVm.uiState.collectAsStateWithLifecycle()
            ZikriTheme(darkTheme = false) {
                HomeScreen(
                    viewModel = homeVm,
                    onCategoryClick = { _, _ -> },
                    onDhikrClick = {},
                    onOpenSebhaClick = {},
                    prayerUiState = prayerState,
                    onOpenPrayerClick = {},
                    trackerUiState = trackerState,
                    onOpenTrackerClick = {}
                )
            }
        }
        settle()
        composeRule.onRoot().captureRoboImage("$outDir/home_tablet_light.png")
    }

    @Test
    fun capture_dhikr_detail_light() {
        val detailVm = DhikrDetailViewModel(dhikrRepo, prefsRepo, "morning", null)
        composeRule.setContent {
            ZikriTheme(darkTheme = false) {
                DhikrDetailPagerScreen(viewModel = detailVm, onBackClick = {})
            }
        }
        composeRule.waitUntil(8_000L) {
            shadowOf(Looper.getMainLooper()).idle()
            !detailVm.uiState.value.isLoading && detailVm.uiState.value.items.isNotEmpty()
        }
        settle()
        composeRule.onRoot().captureRoboImage("$outDir/dhikr_detail_light.png")
    }

    @Test
    fun capture_dhikr_detail_dark() {
        val detailVm = DhikrDetailViewModel(dhikrRepo, prefsRepo, "morning", null)
        composeRule.setContent {
            ZikriTheme(darkTheme = true) {
                DhikrDetailPagerScreen(viewModel = detailVm, onBackClick = {})
            }
        }
        composeRule.waitUntil(8_000L) {
            shadowOf(Looper.getMainLooper()).idle()
            !detailVm.uiState.value.isLoading && detailVm.uiState.value.items.isNotEmpty()
        }
        settle()
        composeRule.onRoot().captureRoboImage("$outDir/dhikr_detail_dark.png")
    }

    @Test
    fun capture_favorites_light() {
        val favVm = FavoritesViewModel(dhikrRepo, prefsRepo)
        composeRule.setContent {
            ZikriTheme(darkTheme = false) {
                FavoritesScreen(viewModel = favVm, onDhikrClick = {})
            }
        }
        settle()
        composeRule.onRoot().captureRoboImage("$outDir/favorites_light.png")
    }

    @Test
    fun capture_prayer_times_light() {
        val prayerVm = PrayerTimesViewModel(prayerRepo)
        composeRule.setContent {
            ZikriTheme(darkTheme = false) {
                PrayerTimesScreen(
                    viewModel = prayerVm,
                    onBackClick = {},
                    onOpenSettingsClick = {}
                )
            }
        }
        settle()
        composeRule.onRoot().captureRoboImage("$outDir/prayer_times_light.png")
    }

    @Test
    fun capture_tracker_light() {
        val trackerVm = DailyTrackerViewModel(trackerRepo)
        composeRule.setContent {
            ZikriTheme(darkTheme = false) {
                DailyWorshipTrackerScreen(
                    viewModel = trackerVm,
                    onBackClick = {},
                    showBackButton = false
                )
            }
        }
        settle()
        composeRule.onRoot().captureRoboImage("$outDir/tracker_light.png")
    }

    @Test
    fun capture_settings_light() {
        val settingsVm = SettingsViewModel(prefsRepo)
        composeRule.setContent {
            ZikriTheme(darkTheme = false) {
                SettingsScreen(viewModel = settingsVm, onOpenPolicyClick = {})
            }
        }
        settle()
        composeRule.onRoot().captureRoboImage("$outDir/settings_light.png")
    }
}
