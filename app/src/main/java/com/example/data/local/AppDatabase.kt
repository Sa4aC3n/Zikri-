package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.local.dao.DhikrDao
import com.example.data.local.dao.ProgressDao
import com.example.data.local.entities.DailyCounterEntity
import com.example.data.local.entities.DhikrItemEntity
import com.example.data.local.entities.UserDailyRecordEntity
import com.example.data.local.migrations.DatabaseMigrations
import com.example.fasting.data.FastingDao
import com.example.fasting.data.FastingSettingsEntity
import com.example.islamiccontent.data.IslamicLibraryDao
import com.example.islamiccontent.data.IslamicLibraryItemEntity
import com.example.islamiccontent.domain.CuratedIslamicLibrarySeed
import com.example.prayer.data.NotificationDeliveryLogEntity
import com.example.prayer.data.PrayerNotificationConfigEntity
import com.example.prayer.data.PrayerNotificationDao
import com.example.prayer.data.PrayerSettingsDao
import com.example.prayer.data.PrayerSettingsEntity
import com.example.prayer.data.SunnahReminderDao
import com.example.prayer.data.SunnahReminderSettingsEntity
import com.example.prayer.domain.PrayerNotificationConfig
import com.example.tracker.data.DailyTrackerEntryEntity
import com.example.tracker.data.TrackerCategoryEntity
import com.example.tracker.data.TrackerDao
import com.example.tracker.data.TrackerSettingsEntity
import com.example.tracker.data.TrackerTaskEntity
import com.example.tracker.domain.DefaultTrackerCatalog
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        DhikrItemEntity::class,
        DailyCounterEntity::class,
        UserDailyRecordEntity::class,
        PrayerSettingsEntity::class,
        TrackerCategoryEntity::class,
        TrackerTaskEntity::class,
        DailyTrackerEntryEntity::class,
        TrackerSettingsEntity::class,
        PrayerNotificationConfigEntity::class,
        NotificationDeliveryLogEntity::class,
        SunnahReminderSettingsEntity::class,
        FastingSettingsEntity::class,
        IslamicLibraryItemEntity::class
    ],
    version = 8,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun dhikrDao(): DhikrDao
    abstract fun progressDao(): ProgressDao
    abstract fun prayerSettingsDao(): PrayerSettingsDao
    abstract fun prayerNotificationDao(): PrayerNotificationDao
    abstract fun sunnahReminderDao(): SunnahReminderDao
    abstract fun fastingDao(): FastingDao
    abstract fun islamicLibraryDao(): IslamicLibraryDao
    abstract fun trackerDao(): TrackerDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "zikri_verified_database.db"
                )
                    .addMigrations(*DatabaseMigrations.ALL_MIGRATIONS)
                    .addCallback(DatabaseCallback(context.applicationContext, scope))
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback(
            private val appContext: Context,
            private val scope: CoroutineScope
        ) : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    scope.launch(Dispatchers.IO) {
                        populateInitialData(database.dhikrDao())
                        seedDefaultTrackerCatalog(database.trackerDao())
                        seedDefaultPrayerNotifications(database.prayerNotificationDao())
                        seedCuratedIslamicLibrary(database.islamicLibraryDao())
                    }
                }
            }

            override fun onOpen(db: SupportSQLiteDatabase) {
                super.onOpen(db)
                INSTANCE?.let { database ->
                    scope.launch(Dispatchers.IO) {
                        val currentCount = database.dhikrDao().getCount()
                        val initialItems = PrepopulatedData.getInitialDhikrItems()
                        val extraItems = CuratedDuasAssetLoader.loadExtraDhikrItems(appContext)
                        val expectedTotal = initialItems.size + extraItems.size
                        if (currentCount < expectedTotal) {
                            database.dhikrDao().insertMissing(initialItems)
                            if (extraItems.isNotEmpty()) {
                                database.dhikrDao().insertMissing(extraItems)
                            }
                        }
                        seedDefaultTrackerCatalog(database.trackerDao())
                        seedDefaultPrayerNotifications(database.prayerNotificationDao())
                        seedCuratedIslamicLibrary(database.islamicLibraryDao())
                    }
                }
            }

            suspend fun populateInitialData(dhikrDao: DhikrDao) {
                val items = PrepopulatedData.getInitialDhikrItems()
                dhikrDao.insertAll(items)
                val extraItems = CuratedDuasAssetLoader.loadExtraDhikrItems(appContext)
                if (extraItems.isNotEmpty()) {
                    dhikrDao.insertMissing(extraItems)
                }
            }

            suspend fun seedDefaultTrackerCatalog(trackerDao: TrackerDao) {
                val now = System.currentTimeMillis()
                trackerDao.insertCategoriesIfMissing(
                    DefaultTrackerCatalog.defaultCategories.map {
                        TrackerCategoryEntity.fromDomainModel(it.copy(createdAtEpochMs = now, updatedAtEpochMs = now))
                    }
                )
                trackerDao.insertTasksIfMissing(
                    DefaultTrackerCatalog.defaultTasks.map {
                        TrackerTaskEntity.fromDomainModel(it.copy(createdAtEpochMs = now, updatedAtEpochMs = now))
                    }
                )
            }

            suspend fun seedDefaultPrayerNotifications(prayerNotificationDao: PrayerNotificationDao) {
                val now = System.currentTimeMillis()
                prayerNotificationDao.insertConfigsIfMissing(
                    PrayerNotificationConfig.defaultForAllObligatory().map {
                        PrayerNotificationConfigEntity.fromDomainModel(it.copy(updatedAtEpochMs = now))
                    }
                )
            }

            suspend fun seedCuratedIslamicLibrary(islamicLibraryDao: IslamicLibraryDao) {
                islamicLibraryDao.insertIfMissing(
                    CuratedIslamicLibrarySeed.curatedApprovedItems.map {
                        IslamicLibraryItemEntity.fromDomainModel(it)
                    }
                )
            }
        }
    }
}
