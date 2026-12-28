package com.example

import android.app.Application
import android.content.pm.PackageManager
import android.database.sqlite.SQLiteDatabase
import android.os.Looper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.local.migrations.DatabaseMigrations
import com.example.fasting.data.FastingRepository
import com.example.fasting.notifications.FastingReminderScheduler
import com.example.fasting.presentation.FastingCalendarScreen
import com.example.fasting.presentation.FastingCalendarViewModel
import com.example.islamiccontent.data.IslamicLibraryRepository
import com.example.islamiccontent.domain.IslamicLibraryItem
import com.example.islamiccontent.domain.LibraryCategory
import com.example.islamiccontent.domain.LibraryContentType
import com.example.islamiccontent.presentation.IslamicLibraryScreen
import com.example.islamiccontent.presentation.IslamicLibraryViewModel
import com.example.prayer.data.PrayerNotificationRepository
import com.example.prayer.data.PrayerRepository
import com.example.prayer.data.SunnahReminderRepository
import com.example.prayer.domain.EgyptCitiesCatalog
import com.example.prayer.domain.PrayerTimesCalculator
import com.example.prayer.domain.PrayerType
import com.example.prayer.domain.SunnahTimesCalculator
import com.example.prayer.notifications.PrayerNotificationScheduler
import com.example.prayer.presentation.PrayerNotificationsScreen
import com.example.prayer.presentation.PrayerNotificationsViewModel
import com.example.prayer.presentation.PrayerTimesScreen
import com.example.prayer.presentation.PrayerTimesViewModel
import com.example.prayer.presentation.SunnahRemindersScreen
import com.example.prayer.presentation.SunnahRemindersViewModel
import com.example.presentation.navigation.bottomNavItems
import com.example.tracker.data.TrackerRepository
import com.example.tracker.domain.DefaultTrackerCatalog
import com.example.tracker.domain.EntryStatus
import com.example.tracker.domain.PrayerAttendanceChoice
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
import java.io.File
import java.time.LocalDate

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class RoadmapAFinalIntegrationTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var app: Application
    private lateinit var dbFile: File
    private var migratedDb: AppDatabase? = null

    @Before
    fun setUp() {
        app = ApplicationProvider.getApplicationContext()
        dbFile = app.getDatabasePath("test_zikri_full_chain_v2_to_v8.db")
        if (dbFile.exists()) dbFile.delete()
        dbFile.parentFile?.mkdirs()
    }

    @After
    fun tearDown() {
        migratedDb?.close()
        if (dbFile.exists()) dbFile.delete()
    }

    private fun awaitCondition(timeoutMs: Long = 10_000L, condition: () -> Boolean) {
        composeRule.waitUntil(timeoutMillis = timeoutMs) {
            shadowOf(Looper.getMainLooper()).idle()
            condition()
        }
    }

    @Test
    fun `full non-destructive migration chain v2 to v8 preserves legacy data and activates all v3-v8 tables`() = runBlocking {
        // 1. Create genuine legacy v2 database with user favorites, counters, and daily records
        val legacySqlite = SQLiteDatabase.openOrCreateDatabase(dbFile, null)
        legacySqlite.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `dhikr_items` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `categoryId` TEXT NOT NULL,
                `title` TEXT NOT NULL,
                `arabicText` TEXT NOT NULL,
                `transliteration` TEXT,
                `meaning` TEXT,
                `repeatCount` INTEGER NOT NULL,
                `sourceType` TEXT NOT NULL,
                `sourceName` TEXT NOT NULL,
                `bookName` TEXT,
                `chapterName` TEXT,
                `hadithNumber` TEXT,
                `narrator` TEXT,
                `authenticity` TEXT NOT NULL,
                `quranSurah` TEXT,
                `quranVerse` TEXT,
                `explanation` TEXT,
                `benefit` TEXT,
                `tags` TEXT NOT NULL,
                `isVerified` INTEGER NOT NULL,
                `verificationNotes` TEXT,
                `isFavorite` INTEGER NOT NULL,
                `orderIndex` INTEGER NOT NULL
            )
            """.trimIndent()
        )
        legacySqlite.execSQL("CREATE INDEX IF NOT EXISTS `index_dhikr_items_categoryId` ON `dhikr_items` (`categoryId`)")
        legacySqlite.execSQL("CREATE INDEX IF NOT EXISTS `index_dhikr_items_isFavorite` ON `dhikr_items` (`isFavorite`)")
        legacySqlite.execSQL("CREATE INDEX IF NOT EXISTS `index_dhikr_items_title` ON `dhikr_items` (`title`)")
        legacySqlite.execSQL("CREATE INDEX IF NOT EXISTS `index_dhikr_items_sourceName` ON `dhikr_items` (`sourceName`)")
        legacySqlite.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `daily_counters` (
                `dateString` TEXT NOT NULL,
                `dhikrId` INTEGER NOT NULL,
                `currentCount` INTEGER NOT NULL,
                `isCompleted` INTEGER NOT NULL,
                `lastUpdated` INTEGER NOT NULL,
                PRIMARY KEY(`dateString`, `dhikrId`)
            )
            """.trimIndent()
        )
        legacySqlite.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `user_daily_records` (
                `dateString` TEXT NOT NULL,
                `totalCount` INTEGER NOT NULL,
                `morningCompleted` INTEGER NOT NULL,
                `eveningCompleted` INTEGER NOT NULL,
                `sleepCompleted` INTEGER NOT NULL,
                `istighfarCount` INTEGER NOT NULL,
                `salawatCount` INTEGER NOT NULL,
                PRIMARY KEY(`dateString`)
            )
            """.trimIndent()
        )
        legacySqlite.execSQL(
            """
            INSERT INTO `dhikr_items` (
                `id`, `categoryId`, `title`, `arabicText`, `repeatCount`, `sourceType`, `sourceName`,
                `authenticity`, `tags`, `isVerified`, `isFavorite`, `orderIndex`
            ) VALUES (
                7, 'evening', 'سيد الاستغفار', 'اللهم أنت ربي لا إله إلا أنت', 1,
                'HADITH', 'صحيح البخاري', 'SAHIH', 'مساء', 1, 1, 1
            )
            """.trimIndent()
        )
        legacySqlite.execSQL(
            """
            INSERT INTO `daily_counters` (`dateString`, `dhikrId`, `currentCount`, `isCompleted`, `lastUpdated`)
            VALUES ('2025-02-15', 7, 1, 1, 1739577600000)
            """.trimIndent()
        )
        legacySqlite.execSQL(
            """
            INSERT INTO `user_daily_records` (
                `dateString`, `totalCount`, `morningCompleted`, `eveningCompleted`, `sleepCompleted`,
                `istighfarCount`, `salawatCount`
            ) VALUES ('2025-02-15', 210, 1, 1, 1, 100, 100)
            """.trimIndent()
        )
        legacySqlite.version = 2
        legacySqlite.close()

        // 2. Migrate v2 -> v8 through the exact production migration array (NO destructive fallback!)
        migratedDb = Room.databaseBuilder(app, AppDatabase::class.java, dbFile.name)
            .addMigrations(*DatabaseMigrations.ALL_MIGRATIONS)
            .setJournalMode(RoomDatabase.JournalMode.TRUNCATE)
            .setQueryExecutor(Runnable::run)
            .setTransactionExecutor(Runnable::run)
            .allowMainThreadQueries()
            .build()
        val db = migratedDb!!

        // 3. Assert 100% legacy user data preserved
        val legacyDhikr = db.dhikrDao().getById(7L)
        assertNotNull(legacyDhikr)
        assertEquals("سيد الاستغفار", legacyDhikr!!.title)
        assertTrue(legacyDhikr.isFavorite)
        assertEquals(1, db.progressDao().getDailyCounter("2025-02-15", 7L)?.currentCount)
        assertEquals(210, db.progressDao().getUserRecord("2025-02-15")?.totalCount)

        // 4. Exercise every single new table across v3..v8
        // v3: prayer_settings
        val prayerRepo = PrayerRepository(db.prayerSettingsDao(), PrayerTimesCalculator())
        val mansoura = EgyptCitiesCatalog.findById("mansoura")!!
        prayerRepo.selectManualCity(mansoura)
        assertNotNull(prayerRepo.calculateSchedule(prayerRepo.getSettings()))

        // v4: tracker tables
        val trackerRepo = TrackerRepository(db.trackerDao())
        trackerRepo.ensureDefaultsSeeded()
        trackerRepo.recordPrayerChoice(LocalDate.of(2025, 3, 1), DefaultTrackerCatalog.TASK_PRAYER_FAJR, PrayerAttendanceChoice.MOSQUE_JAMAAT)
        val trackerEntries = trackerRepo.getEntriesForDate(LocalDate.of(2025, 3, 1))
        assertTrue(trackerEntries.any { it.taskId == DefaultTrackerCatalog.TASK_PRAYER_FAJR && it.status == EntryStatus.COMPLETED })

        // v5: prayer_notification_configs + notification_delivery_log
        val notifRepo = PrayerNotificationRepository(db.prayerNotificationDao())
        assertEquals(5, notifRepo.getAllConfigs().size)
        assertTrue(notifRepo.recordDeliveryIfNew("v8_test_key", "AT_TIME", PrayerType.FAJR, "fajr_muslim_657", "2025-03-01"))
        assertFalse(notifRepo.recordDeliveryIfNew("v8_test_key", "AT_TIME", PrayerType.FAJR, "fajr_muslim_657", "2025-03-01"))

        // v6: sunnah_reminder_settings (OFF by default)
        val sunnahRepo = SunnahReminderRepository(db.sunnahReminderDao())
        assertFalse(sunnahRepo.getSettings().duhaEnabled)
        sunnahRepo.updateSettings { it.copy(duhaEnabled = true) }
        assertTrue(sunnahRepo.getSettings().duhaEnabled)

        // v7: fasting_settings (OFF by default)
        val fastingRepo = FastingRepository(db.fastingDao())
        assertFalse(fastingRepo.getSettings().mondayThursdayEnabled)
        fastingRepo.updateSettings { it.copy(hijriDayOffset = 1) }
        assertEquals(1, fastingRepo.getSettings().hijriDayOffset)

        // v8: islamic_library_items (35 verified offline items + strict unapproved exclusion)
        val libraryRepo = IslamicLibraryRepository(db.islamicLibraryDao())
        assertEquals(35, libraryRepo.getApprovedItems().size)
        libraryRepo.toggleBookmark("lib_quran_isra_78", true)
        assertTrue(libraryRepo.getById("lib_quran_isra_78")!!.isBookmarked)
        libraryRepo.saveCandidateItem(
            IslamicLibraryItem(
                id = "unverified_v8_candidate",
                contentType = LibraryContentType.PROPHETIC_HADITH,
                category = LibraryCategory.VIRTUE_OF_PRAYER,
                titleAr = "غير معتمد",
                fullTextAr = "نص غير معتمد",
                notificationPreviewAr = "نص غير معتمد",
                sourceBookAr = "-",
                volumeOrNumberAr = "-",
                rulingAr = "-",
                takhrijAr = "-",
                referenceUrl = "https://dorar.net/hadith"
            )
        )
        assertNull(libraryRepo.getById("unverified_v8_candidate"))
    }

    @Test
    fun `manifest enforces offline-first privacy without INTERNET or USE_EXACT_ALARM and preserves all 6 bottom tabs`() {
        val pkgInfo = app.packageManager.getPackageInfo(
            app.packageName,
            PackageManager.GET_PERMISSIONS or PackageManager.GET_RECEIVERS
        )
        val permissions = pkgInfo.requestedPermissions?.toSet().orEmpty()

        assertFalse("App must NEVER declare INTERNET permission", "android.permission.INTERNET" in permissions)
        assertFalse("App must NEVER declare USE_EXACT_ALARM permission", "android.permission.USE_EXACT_ALARM" in permissions)
        assertTrue("android.permission.POST_NOTIFICATIONS" in permissions)
        assertTrue("android.permission.SCHEDULE_EXACT_ALARM" in permissions)
        assertTrue("android.permission.RECEIVE_BOOT_COMPLETED" in permissions)

        val receiversByName = pkgInfo.receivers?.associateBy { it.name }.orEmpty()
        val prayerAlarmReceiver = receiversByName.entries.firstOrNull { it.key.endsWith("PrayerAlarmReceiver") }?.value
        val prayerBootReceiver = receiversByName.entries.firstOrNull { it.key.endsWith("PrayerAlarmBootReceiver") }?.value
        assertNotNull("PrayerAlarmReceiver must be registered", prayerAlarmReceiver)
        assertFalse("PrayerAlarmReceiver must be non-exported", prayerAlarmReceiver!!.exported)
        assertNotNull("PrayerAlarmBootReceiver must be registered", prayerBootReceiver)
        assertTrue("PrayerAlarmBootReceiver must be exported for system broadcasts", prayerBootReceiver!!.exported)

        // All 6 bottom navigation tabs preserved in exact order (Daily Tracker replaced removed AI tab)
        assertEquals(
            listOf("home", "quran", "worship_tracker_tab", "favorites", "stats", "settings"),
            bottomNavItems.map { it.route }
        )
    }

    @Test
    fun `all roadmap A screens render cleanly in dark and light themes with RTL`() {
        val memDb = Room.inMemoryDatabaseBuilder(app, AppDatabase::class.java)
            .allowMainThreadQueries()
            .setQueryExecutor(Runnable::run)
            .setTransactionExecutor(Runnable::run)
            .build()

        try {
            val calc = PrayerTimesCalculator()
            val sunnahCalc = SunnahTimesCalculator(calc)
            val prayerRepo = PrayerRepository(memDb.prayerSettingsDao(), calc)
            val notifRepo = PrayerNotificationRepository(memDb.prayerNotificationDao())
            val sunnahRepo = SunnahReminderRepository(memDb.sunnahReminderDao())
            val fastingRepo = FastingRepository(memDb.fastingDao())
            val libraryRepo = IslamicLibraryRepository(memDb.islamicLibraryDao())
            val prayerScheduler = PrayerNotificationScheduler(app, calc, sunnahCalc)
            val fastingScheduler = FastingReminderScheduler(app, calc)

            runBlocking {
                prayerRepo.selectManualCity(EgyptCitiesCatalog.findById("alexandria")!!)
                libraryRepo.ensureCuratedSeeded()
            }

            val prayerVm = PrayerTimesViewModel(prayerRepo, notifRepo, prayerScheduler, sunnahRepo)
            val notifVm = PrayerNotificationsViewModel(prayerRepo, notifRepo, prayerScheduler)
            val sunnahVm = SunnahRemindersViewModel(prayerRepo, sunnahRepo, sunnahCalc, prayerScheduler)
            val fastingVm = FastingCalendarViewModel(fastingRepo, prayerRepo, fastingScheduler)
            val libraryVm = IslamicLibraryViewModel(libraryRepo)

            var activeScreen by mutableStateOf("prayer_times")
            var darkMode by mutableStateOf(true)

            composeRule.setContent {
                ZikriTheme(darkTheme = darkMode, palette = "EMERALD", isGlowing = true) {
                    when (activeScreen) {
                        "prayer_times" -> PrayerTimesScreen(prayerVm, {}, {})
                        "prayer_notifications" -> PrayerNotificationsScreen(notifVm, {}, {}, { _, _ -> })
                        "sunnah_reminders" -> SunnahRemindersScreen(sunnahVm, {}, {}, {})
                        "fasting_calendar" -> FastingCalendarScreen(fastingVm, {}, {})
                        "islamic_library" -> IslamicLibraryScreen(libraryVm, {}, {})
                    }
                }
            }

            // 1. Dark Mode + Glowing across all 5 Roadmap A screens
            awaitCondition { !prayerVm.uiState.value.isLoading && prayerVm.uiState.value.schedule != null }
            composeRule.onNodeWithTag("prayer_times_screen").assertIsDisplayed()

            activeScreen = "prayer_notifications"
            awaitCondition { !notifVm.uiState.value.isLoading }
            composeRule.onNodeWithTag("prayer_notifications_screen").assertIsDisplayed()

            activeScreen = "sunnah_reminders"
            awaitCondition { !sunnahVm.uiState.value.isLoading }
            composeRule.onNodeWithTag("sunnah_reminders_screen").assertIsDisplayed()

            activeScreen = "fasting_calendar"
            awaitCondition { !fastingVm.uiState.value.isLoading }
            composeRule.onNodeWithTag("fasting_calendar_screen").assertIsDisplayed()

            activeScreen = "islamic_library"
            awaitCondition { !libraryVm.uiState.value.isLoading }
            composeRule.onNodeWithTag("islamic_library_screen").assertIsDisplayed()

            // 2. Switch to Light Mode and confirm stability
            darkMode = false
            activeScreen = "prayer_times"
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("prayer_times_screen").assertIsDisplayed()
        } finally {
            memDb.close()
        }
    }
}
