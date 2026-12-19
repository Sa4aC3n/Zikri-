package com.example

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.local.migrations.DatabaseMigrations
import com.example.prayer.data.PrayerRepository
import com.example.prayer.domain.CalculationMethodOption
import com.example.prayer.domain.EgyptCitiesCatalog
import com.example.prayer.domain.MadhabOption
import com.example.prayer.domain.PrayerType
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/**
 * Verifies real SQLite upgrade from version 2 -> version 3 using DatabaseMigrations.MIGRATION_2_3
 * with ZERO destructive migration and 100% preservation of dhikr_items, favorites, daily_counters,
 * and user_daily_records.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class DatabaseMigrationTest {

    private lateinit var context: Context
    private lateinit var dbFile: File
    private var migratedDb: AppDatabase? = null

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        dbFile = context.getDatabasePath("test_zikri_migration_v2_v3.db")
        if (dbFile.exists()) dbFile.delete()
        dbFile.parentFile?.mkdirs()
    }

    @After
    fun tearDown() {
        migratedDb?.close()
        if (dbFile.exists()) dbFile.delete()
    }

    @Test
    fun `migration from v2 to v3 preserves all existing adhkar favorites counters and records`() = runBlocking {
        // 1. Build a genuine legacy v2 SQLite database populated with real user data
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

        // Seed legacy user rows
        legacySqlite.execSQL(
            """
            INSERT INTO `dhikr_items` (
                `id`, `categoryId`, `title`, `arabicText`, `repeatCount`, `sourceType`, `sourceName`,
                `authenticity`, `tags`, `isVerified`, `isFavorite`, `orderIndex`
            ) VALUES (
                1, 'morning', 'آية الكرسي', 'اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ', 1,
                'QURAN', 'القرآن الكريم', 'QURANIC', 'صباح', 1, 1, 1
            )
            """.trimIndent()
        )
        legacySqlite.execSQL(
            """
            INSERT INTO `daily_counters` (`dateString`, `dhikrId`, `currentCount`, `isCompleted`, `lastUpdated`)
            VALUES ('2026-12-18', 1, 3, 1, 1700000000000)
            """.trimIndent()
        )
        legacySqlite.execSQL(
            """
            INSERT INTO `user_daily_records` (
                `dateString`, `totalCount`, `morningCompleted`, `eveningCompleted`, `sleepCompleted`,
                `istighfarCount`, `salawatCount`
            ) VALUES ('2026-12-18', 133, 1, 1, 0, 100, 33)
            """.trimIndent()
        )
        legacySqlite.version = 2
        legacySqlite.close()

        // 2. Open with Room latest version + explicit non-destructive ALL_MIGRATIONS
        migratedDb = Room.databaseBuilder(context, AppDatabase::class.java, dbFile.name)
            .addMigrations(*DatabaseMigrations.ALL_MIGRATIONS)
            .allowMainThreadQueries()
            .build()

        val db = migratedDb!!

        // 3. Assert 100% of legacy user data survived migration untouched
        val preservedItem = db.dhikrDao().getById(1L)
        assertNotNull("Legacy dhikr_items row must survive v2 -> v3 migration", preservedItem)
        assertEquals("آية الكرسي", preservedItem!!.title)
        assertTrue("Legacy isFavorite flag must survive migration", preservedItem.isFavorite)

        val preservedCounter = db.progressDao().getDailyCounter("2026-12-18", 1L)
        assertNotNull("Legacy daily_counters row must survive migration", preservedCounter)
        assertEquals(3, preservedCounter!!.currentCount)
        assertTrue(preservedCounter.isCompleted)

        val preservedRecord = db.progressDao().getUserRecord("2026-12-18")
        assertNotNull("Legacy user_daily_records row must survive migration", preservedRecord)
        assertEquals(133, preservedRecord!!.totalCount)
        assertEquals(100, preservedRecord.istighfarCount)

        // 4. Verify new prayer_settings table works cleanly without assuming Cairo
        val prayerRepo = PrayerRepository(db.prayerSettingsDao())
        val initialSettings = prayerRepo.getSettings()
        assertEquals(false, initialSettings.isCitySelected)
        assertNull("Schedule must remain null until user selects a city", prayerRepo.calculateSchedule(initialSettings))

        // Persist user's city (Alexandria), method, madhab, and adjustment
        val alex = EgyptCitiesCatalog.findById("alexandria")!!
        prayerRepo.selectManualCity(alex)
        prayerRepo.updateCalculationMethod(CalculationMethodOption.UMM_AL_QURA)
        prayerRepo.updateMadhab(MadhabOption.HANAFI)
        prayerRepo.updateAdjustment(PrayerType.FAJR, 2)

        val savedSettings = prayerRepo.getSettings()
        assertTrue(savedSettings.isCitySelected)
        assertEquals("alexandria", savedSettings.cityId)
        assertEquals("الإسكندرية", savedSettings.cityNameAr)
        assertEquals(CalculationMethodOption.UMM_AL_QURA, savedSettings.calculationMethod)
        assertEquals(MadhabOption.HANAFI, savedSettings.madhab)
        assertEquals(2, savedSettings.adjustments.fajr)
        assertNotNull(prayerRepo.calculateSchedule(savedSettings))
    }
}
