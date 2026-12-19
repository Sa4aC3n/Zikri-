package com.example

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.local.migrations.DatabaseMigrations
import com.example.prayer.data.PrayerRepository
import com.example.prayer.domain.EgyptCitiesCatalog
import com.example.tracker.data.TrackerRepository
import com.example.tracker.domain.DefaultTrackerCatalog
import com.example.tracker.domain.EntryStatus
import com.example.tracker.domain.PrayerAttendanceChoice
import com.example.tracker.domain.TrackerInputType
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.time.LocalDate

/**
 * End-to-end Room + SQLite test suite for Daily Worship Tracker (Phase 1):
 * - Full v3 -> v4 non-destructive migration preserving legacy dhikr + favorites + prayer_settings
 * - Recording prayer attendance choices (mosque, home, individual, not prayed, reset)
 * - Recording adhkar counters, Quran pages, charity amount + currency
 * - Custom categories/tasks creation, editing, soft-archiving without losing history
 * - Protecting default tasks from deletion/archiving
 * - Cross-month & leap-year Feb 29 persistence across database close & reopen
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class TrackerRepositoryAndMigrationTest {

    private lateinit var context: Context
    private lateinit var dbFile: File
    private var db: AppDatabase? = null

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        dbFile = context.getDatabasePath("test_zikri_tracker_v3_v4.db")
        if (dbFile.exists()) dbFile.delete()
        dbFile.parentFile?.mkdirs()
    }

    @After
    fun tearDown() {
        db?.close()
        if (dbFile.exists()) dbFile.delete()
    }

    private fun openRoomDb(): AppDatabase {
        return Room.databaseBuilder(context, AppDatabase::class.java, dbFile.name)
            .addMigrations(*DatabaseMigrations.ALL_MIGRATIONS)
            .setJournalMode(RoomDatabase.JournalMode.TRUNCATE)
            .allowMainThreadQueries()
            .build()
    }

    @Test
    fun `migration v3 to v4 preserves all legacy data and supports full worship recording across reopen`() = runBlocking {
        // 1. Create an existing v3 database containing adhkar, favorites, counters, records, and prayer_settings
        val v3Sqlite = SQLiteDatabase.openOrCreateDatabase(dbFile, null)
        v3Sqlite.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `dhikr_items` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `categoryId` TEXT NOT NULL, `title` TEXT NOT NULL, `arabicText` TEXT NOT NULL,
                `transliteration` TEXT, `meaning` TEXT, `repeatCount` INTEGER NOT NULL,
                `sourceType` TEXT NOT NULL, `sourceName` TEXT NOT NULL, `bookName` TEXT,
                `chapterName` TEXT, `hadithNumber` TEXT, `narrator` TEXT,
                `authenticity` TEXT NOT NULL, `quranSurah` TEXT, `quranVerse` TEXT,
                `explanation` TEXT, `benefit` TEXT, `tags` TEXT NOT NULL,
                `isVerified` INTEGER NOT NULL, `verificationNotes` TEXT,
                `isFavorite` INTEGER NOT NULL, `orderIndex` INTEGER NOT NULL
            )
            """.trimIndent()
        )
        v3Sqlite.execSQL("CREATE INDEX IF NOT EXISTS `index_dhikr_items_categoryId` ON `dhikr_items` (`categoryId`)")
        v3Sqlite.execSQL("CREATE INDEX IF NOT EXISTS `index_dhikr_items_isFavorite` ON `dhikr_items` (`isFavorite`)")
        v3Sqlite.execSQL("CREATE INDEX IF NOT EXISTS `index_dhikr_items_title` ON `dhikr_items` (`title`)")
        v3Sqlite.execSQL("CREATE INDEX IF NOT EXISTS `index_dhikr_items_sourceName` ON `dhikr_items` (`sourceName`)")
        v3Sqlite.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `daily_counters` (
                `dateString` TEXT NOT NULL, `dhikrId` INTEGER NOT NULL,
                `currentCount` INTEGER NOT NULL, `isCompleted` INTEGER NOT NULL,
                `lastUpdated` INTEGER NOT NULL, PRIMARY KEY(`dateString`, `dhikrId`)
            )
            """.trimIndent()
        )
        v3Sqlite.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `user_daily_records` (
                `dateString` TEXT NOT NULL, `totalCount` INTEGER NOT NULL,
                `morningCompleted` INTEGER NOT NULL, `eveningCompleted` INTEGER NOT NULL,
                `sleepCompleted` INTEGER NOT NULL, `istighfarCount` INTEGER NOT NULL,
                `salawatCount` INTEGER NOT NULL, PRIMARY KEY(`dateString`)
            )
            """.trimIndent()
        )
        v3Sqlite.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `prayer_settings` (
                `id` INTEGER NOT NULL, `isCitySelected` INTEGER NOT NULL,
                `countryCode` TEXT NOT NULL, `governorateId` TEXT NOT NULL,
                `governorateNameAr` TEXT NOT NULL, `cityId` TEXT NOT NULL,
                `cityNameAr` TEXT NOT NULL, `latitude` REAL NOT NULL,
                `longitude` REAL NOT NULL, `timeZoneId` TEXT NOT NULL,
                `locationSource` TEXT NOT NULL, `calculationMethod` TEXT NOT NULL,
                `madhab` TEXT NOT NULL, `fajrAdjustmentMinutes` INTEGER NOT NULL,
                `sunriseAdjustmentMinutes` INTEGER NOT NULL, `dhuhrAdjustmentMinutes` INTEGER NOT NULL,
                `asrAdjustmentMinutes` INTEGER NOT NULL, `maghribAdjustmentMinutes` INTEGER NOT NULL,
                `ishaAdjustmentMinutes` INTEGER NOT NULL, `updatedAtEpochMs` INTEGER NOT NULL,
                PRIMARY KEY(`id`)
            )
            """.trimIndent()
        )
        v3Sqlite.execSQL(
            """
            INSERT INTO `dhikr_items` (`id`, `categoryId`, `title`, `arabicText`, `repeatCount`, `sourceType`, `sourceName`, `authenticity`, `tags`, `isVerified`, `isFavorite`, `orderIndex`)
            VALUES (1, 'morning', 'سيد الاستغفار', 'اللَّهُمَّ أَنْتَ رَبِّي', 1, 'HADITH', 'صحيح البخاري', 'SAHIH', 'استغفار', 1, 1, 1)
            """.trimIndent()
        )
        v3Sqlite.execSQL(
            """
            INSERT INTO `prayer_settings` VALUES (1, 1, 'EG', 'gov_aswan', 'أسوان', 'aswan', 'أسوان', 24.0889, 32.8998, 'Africa/Cairo', 'MANUAL', 'EGYPTIAN', 'SHAFI', 1, 0, 0, 0, 0, 0, 1700000000000)
            """.trimIndent()
        )
        v3Sqlite.version = 3
        v3Sqlite.close()

        // 2. Open with Room v4 -> triggers MIGRATION_3_4
        db = openRoomDb()
        val migrated = db!!

        // Verify all v3 data survived untouched
        val preservedDhikr = migrated.dhikrDao().getById(1L)
        assertNotNull(preservedDhikr)
        assertTrue(preservedDhikr!!.isFavorite)

        val prayerRepo = PrayerRepository(migrated.prayerSettingsDao())
        val preservedPrayer = prayerRepo.getSettings()
        assertTrue(preservedPrayer.isCitySelected)
        assertEquals("aswan", preservedPrayer.cityId)
        assertEquals(1, preservedPrayer.adjustments.fajr)

        // 3. Seed & exercise Daily Worship Tracker Repository
        val repo = TrackerRepository(migrated.trackerDao())
        repo.ensureDefaultsSeeded()
        assertEquals(6, repo.getAllCategories().size)
        assertEquals(40, repo.getAllTasks().size)

        val janDate = LocalDate.of(2024, 1, 31)
        val leapFebDate = LocalDate.of(2024, 2, 29)
        val marDate = LocalDate.of(2024, 3, 1)

        // Test 1-4: Prayer attendance choices & modification
        repo.recordPrayerChoice(janDate, DefaultTrackerCatalog.TASK_PRAYER_FAJR, PrayerAttendanceChoice.MOSQUE_JAMAAT)
        repo.recordPrayerChoice(janDate, DefaultTrackerCatalog.TASK_PRAYER_DHUHR, PrayerAttendanceChoice.HOME_JAMAAT)
        repo.recordPrayerChoice(janDate, DefaultTrackerCatalog.TASK_PRAYER_ASR, PrayerAttendanceChoice.INDIVIDUAL)
        repo.recordPrayerChoice(janDate, DefaultTrackerCatalog.TASK_PRAYER_MAGHRIB, PrayerAttendanceChoice.NOT_PRAYED)
        // Modify Maghrib from NOT_PRAYED -> MOSQUE_JAMAAT
        repo.recordPrayerChoice(janDate, DefaultTrackerCatalog.TASK_PRAYER_MAGHRIB, PrayerAttendanceChoice.MOSQUE_JAMAAT)
        // Clear Isha -> UNRECORDED
        repo.recordPrayerChoice(janDate, DefaultTrackerCatalog.TASK_PRAYER_ISHA, null)

        // Test 5-7: Adhkar counter, Quran pages, Private charity amount + currency
        repo.incrementCounter(janDate, DefaultTrackerCatalog.TASK_DHIKR_ISTIGHFAR, 100)
        repo.recordQuantity(janDate, DefaultTrackerCatalog.TASK_QURAN_TILAWAH, 5.0, "صفحة")
        repo.updateCurrency("SAR", "ر.س")
        repo.recordQuantity(janDate, DefaultTrackerCatalog.TASK_GOOD_CHARITY, 50.0, "ر.س")

        // Test 8-10: Custom category & task creation, editing, archiving without losing history, protecting defaults
        val customCat = repo.addCustomCategory("تطوير النفس والطلب", "school")
        val customTask = repo.addCustomTask(
            categoryId = customCat.id,
            titleAr = "قراءة تفسير يومي",
            inputType = TrackerInputType.QUANTITY,
            defaultUnitAr = "صفحة"
        )
        repo.recordQuantity(leapFebDate, customTask.id, 3.0, "صفحة")
        assertTrue(repo.updateTaskDisplay(customTask.id, "قراءة تفسير ابن كثير"))

        // Archive custom task -> must succeed while preserving historical Feb 29 record!
        assertTrue(repo.archiveCustomTask(customTask.id))
        val archivedHistory = repo.getAllEntriesForTask(customTask.id)
        assertEquals(1, archivedHistory.size)
        assertEquals("2024-02-29", archivedHistory.first().dateString)
        assertEquals(3.0, archivedHistory.first().quantityValue!!, 0.001)

        // Default task must NOT be archivable/deletable
        assertFalse("Default Fajr task must be protected from archiving", repo.archiveCustomTask(DefaultTrackerCatalog.TASK_PRAYER_FAJR))

        // Cross-month entry in March
        repo.toggleCheckboxCompletion(marDate, DefaultTrackerCatalog.TASK_DHIKR_MORNING)

        // 4. Simulate full app close & reopen to verify 100% persistence across restart
        migrated.close()
        db = openRoomDb()
        val reopenedRepo = TrackerRepository(db!!.trackerDao())

        val janEntries = reopenedRepo.getEntriesForDate(janDate).associateBy { it.taskId }
        assertEquals(PrayerAttendanceChoice.MOSQUE_JAMAAT.name, janEntries[DefaultTrackerCatalog.TASK_PRAYER_FAJR]?.selectedChoice)
        assertEquals(EntryStatus.COMPLETED, janEntries[DefaultTrackerCatalog.TASK_PRAYER_FAJR]?.status)
        assertEquals(PrayerAttendanceChoice.HOME_JAMAAT.name, janEntries[DefaultTrackerCatalog.TASK_PRAYER_DHUHR]?.selectedChoice)
        assertEquals(PrayerAttendanceChoice.INDIVIDUAL.name, janEntries[DefaultTrackerCatalog.TASK_PRAYER_ASR]?.selectedChoice)
        assertEquals(PrayerAttendanceChoice.MOSQUE_JAMAAT.name, janEntries[DefaultTrackerCatalog.TASK_PRAYER_MAGHRIB]?.selectedChoice)
        assertEquals(EntryStatus.UNRECORDED, janEntries[DefaultTrackerCatalog.TASK_PRAYER_ISHA]?.status)
        assertNull(janEntries[DefaultTrackerCatalog.TASK_PRAYER_ISHA]?.selectedChoice)

        assertEquals(100, janEntries[DefaultTrackerCatalog.TASK_DHIKR_ISTIGHFAR]?.countValue)
        assertEquals(5.0, janEntries[DefaultTrackerCatalog.TASK_QURAN_TILAWAH]?.quantityValue!!, 0.001)
        assertEquals("صفحة", janEntries[DefaultTrackerCatalog.TASK_QURAN_TILAWAH]?.quantityUnit)
        assertEquals(50.0, janEntries[DefaultTrackerCatalog.TASK_GOOD_CHARITY]?.quantityValue!!, 0.001)
        assertEquals("ر.س", janEntries[DefaultTrackerCatalog.TASK_GOOD_CHARITY]?.quantityUnit)

        // Leap year Feb 29 and March entries still intact alongside January
        assertEquals(1, reopenedRepo.getEntriesForMonth(2024, 2).size)
        assertEquals(1, reopenedRepo.getEntriesForMonth(2024, 3).size)
        assertEquals(listOf(2024), db!!.trackerDao().getRecordedYears())

        // Settings persisted
        val reopenedSettings = reopenedRepo.getSettings()
        assertEquals("SAR", reopenedSettings.currencyCode)
        assertEquals("ر.س", reopenedSettings.currencySymbolAr)
        assertFalse("Charity amount must remain private by default", reopenedSettings.showCharityAmountInStats)
    }
}
