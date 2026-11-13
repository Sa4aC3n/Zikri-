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
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        DhikrItemEntity::class,
        DailyCounterEntity::class,
        UserDailyRecordEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun dhikrDao(): DhikrDao
    abstract fun progressDao(): ProgressDao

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
                    .addCallback(DatabaseCallback(scope))
                    .fallbackToDestructiveMigration(dropAllTables = false)
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback(
            private val scope: CoroutineScope
        ) : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    scope.launch(Dispatchers.IO) {
                        populateInitialData(database.dhikrDao())
                    }
                }
            }

            override fun onOpen(db: SupportSQLiteDatabase) {
                super.onOpen(db)
                INSTANCE?.let { database ->
                    scope.launch(Dispatchers.IO) {
                        val currentCount = database.dhikrDao().getCount()
                        val initialItems = PrepopulatedData.getInitialDhikrItems()
                        if (currentCount < initialItems.size) {
                            database.dhikrDao().insertMissing(initialItems)
                        }
                    }
                }
            }

            suspend fun populateInitialData(dhikrDao: DhikrDao) {
                val items = PrepopulatedData.getInitialDhikrItems()
                dhikrDao.insertAll(items)
            }
        }
    }
}
