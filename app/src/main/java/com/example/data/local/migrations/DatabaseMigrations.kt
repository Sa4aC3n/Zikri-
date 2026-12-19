package com.example.data.local.migrations

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Explicit, non-destructive Room migrations preserving 100% of existing user data
 * (dhikr_items, favorites, daily_counters, user_daily_records).
 */
object DatabaseMigrations {

    /**
     * Version 2 -> 3 (Phase 1: Prayer Times Foundation):
     * Adds prayer_settings table without altering any existing table or user row.
     */
    val MIGRATION_2_3: Migration = object : Migration(2, 3) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `prayer_settings` (
                    `id` INTEGER NOT NULL,
                    `isCitySelected` INTEGER NOT NULL,
                    `countryCode` TEXT NOT NULL,
                    `governorateId` TEXT NOT NULL,
                    `governorateNameAr` TEXT NOT NULL,
                    `cityId` TEXT NOT NULL,
                    `cityNameAr` TEXT NOT NULL,
                    `latitude` REAL NOT NULL,
                    `longitude` REAL NOT NULL,
                    `timeZoneId` TEXT NOT NULL,
                    `locationSource` TEXT NOT NULL,
                    `calculationMethod` TEXT NOT NULL,
                    `madhab` TEXT NOT NULL,
                    `fajrAdjustmentMinutes` INTEGER NOT NULL,
                    `sunriseAdjustmentMinutes` INTEGER NOT NULL,
                    `dhuhrAdjustmentMinutes` INTEGER NOT NULL,
                    `asrAdjustmentMinutes` INTEGER NOT NULL,
                    `maghribAdjustmentMinutes` INTEGER NOT NULL,
                    `ishaAdjustmentMinutes` INTEGER NOT NULL,
                    `updatedAtEpochMs` INTEGER NOT NULL,
                    PRIMARY KEY(`id`)
                )
                """.trimIndent()
            )
        }
    }

    /**
     * Version 3 -> 4 (Daily Worship Tracker - Phase 1):
     * Adds tracker_categories, tracker_tasks, daily_tracker_entries, and tracker_settings tables
     * with indices and foreign key constraints, preserving 100% of existing tables and user rows.
     */
    val MIGRATION_3_4: Migration = object : Migration(3, 4) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `tracker_categories` (
                    `id` TEXT NOT NULL,
                    `nameAr` TEXT NOT NULL,
                    `iconName` TEXT NOT NULL,
                    `colorHex` TEXT NOT NULL,
                    `sortOrder` INTEGER NOT NULL,
                    `isDefault` INTEGER NOT NULL,
                    `isEnabled` INTEGER NOT NULL,
                    `isArchived` INTEGER NOT NULL,
                    `createdAtEpochMs` INTEGER NOT NULL,
                    `updatedAtEpochMs` INTEGER NOT NULL,
                    PRIMARY KEY(`id`)
                )
                """.trimIndent()
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_tracker_categories_sortOrder` ON `tracker_categories` (`sortOrder`)"
            )

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `tracker_tasks` (
                    `id` TEXT NOT NULL,
                    `categoryId` TEXT NOT NULL,
                    `titleAr` TEXT NOT NULL,
                    `subtitleAr` TEXT,
                    `iconName` TEXT NOT NULL,
                    `inputType` TEXT NOT NULL,
                    `choiceOptionsCsv` TEXT,
                    `defaultUnitAr` TEXT,
                    `allowedUnitsCsv` TEXT,
                    `defaultTargetCount` INTEGER,
                    `applicabilityRule` TEXT NOT NULL,
                    `countsTowardDenominator` INTEGER NOT NULL,
                    `isPrivateAmount` INTEGER NOT NULL,
                    `sortOrder` INTEGER NOT NULL,
                    `isDefault` INTEGER NOT NULL,
                    `isEnabled` INTEGER NOT NULL,
                    `isArchived` INTEGER NOT NULL,
                    `createdAtEpochMs` INTEGER NOT NULL,
                    `updatedAtEpochMs` INTEGER NOT NULL,
                    PRIMARY KEY(`id`),
                    FOREIGN KEY(`categoryId`) REFERENCES `tracker_categories`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT
                )
                """.trimIndent()
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_tracker_tasks_categoryId` ON `tracker_tasks` (`categoryId`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_tracker_tasks_sortOrder` ON `tracker_tasks` (`sortOrder`)"
            )

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `daily_tracker_entries` (
                    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `dateString` TEXT NOT NULL,
                    `year` INTEGER NOT NULL,
                    `month` INTEGER NOT NULL,
                    `dayOfMonth` INTEGER NOT NULL,
                    `taskId` TEXT NOT NULL,
                    `entryIndex` INTEGER NOT NULL,
                    `status` TEXT NOT NULL,
                    `selectedChoice` TEXT,
                    `countValue` INTEGER,
                    `quantityValue` REAL,
                    `quantityUnit` TEXT,
                    `noteText` TEXT,
                    `updatedAtEpochMs` INTEGER NOT NULL,
                    FOREIGN KEY(`taskId`) REFERENCES `tracker_tasks`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT
                )
                """.trimIndent()
            )
            db.execSQL(
                "CREATE UNIQUE INDEX IF NOT EXISTS `index_daily_tracker_entries_dateString_taskId_entryIndex` ON `daily_tracker_entries` (`dateString`, `taskId`, `entryIndex`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_daily_tracker_entries_year_month` ON `daily_tracker_entries` (`year`, `month`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_daily_tracker_entries_dateString` ON `daily_tracker_entries` (`dateString`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_daily_tracker_entries_taskId` ON `daily_tracker_entries` (`taskId`)"
            )

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `tracker_settings` (
                    `id` INTEGER NOT NULL,
                    `currencyCode` TEXT NOT NULL,
                    `currencySymbolAr` TEXT NOT NULL,
                    `showCharityAmountInStats` INTEGER NOT NULL,
                    `hijriDayOffset` INTEGER NOT NULL,
                    `dailyReviewReminderEnabled` INTEGER NOT NULL,
                    `dailyReviewReminderTime` TEXT NOT NULL,
                    `morningAdhkarReminderEnabled` INTEGER NOT NULL,
                    `morningAdhkarReminderTime` TEXT NOT NULL,
                    `eveningAdhkarReminderEnabled` INTEGER NOT NULL,
                    `eveningAdhkarReminderTime` TEXT NOT NULL,
                    `quranWirdReminderEnabled` INTEGER NOT NULL,
                    `quranWirdReminderTime` TEXT NOT NULL,
                    `dailyDeedsReminderEnabled` INTEGER NOT NULL,
                    `dailyDeedsReminderTime` TEXT NOT NULL,
                    `updatedAtEpochMs` INTEGER NOT NULL,
                    PRIMARY KEY(`id`)
                )
                """.trimIndent()
            )
        }
    }

    /**
     * Version 4 -> 5 (Prayer Notifications - Phase 2):
     * Adds prayer_notification_configs (per-prayer independent settings) and
     * notification_delivery_log (persistent deduplication & content rotation history),
     * preserving 100% of existing tables and user rows.
     */
    val MIGRATION_4_5: Migration = object : Migration(4, 5) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `prayer_notification_configs` (
                    `prayerType` TEXT NOT NULL,
                    `enabled` INTEGER NOT NULL,
                    `notifyAtTime` INTEGER NOT NULL,
                    `preReminderMinutes` INTEGER NOT NULL,
                    `soundMode` TEXT NOT NULL,
                    `vibrate` INTEGER NOT NULL,
                    `contentPreference` TEXT NOT NULL,
                    `updatedAtEpochMs` INTEGER NOT NULL,
                    PRIMARY KEY(`prayerType`)
                )
                """.trimIndent()
            )

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `notification_delivery_log` (
                    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `dedupKey` TEXT NOT NULL,
                    `category` TEXT NOT NULL,
                    `prayerType` TEXT,
                    `contentId` TEXT,
                    `dateString` TEXT NOT NULL,
                    `deliveredAtEpochMs` INTEGER NOT NULL
                )
                """.trimIndent()
            )
            db.execSQL(
                "CREATE UNIQUE INDEX IF NOT EXISTS `index_notification_delivery_log_dedupKey` ON `notification_delivery_log` (`dedupKey`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_notification_delivery_log_category_deliveredAtEpochMs` ON `notification_delivery_log` (`category`, `deliveredAtEpochMs`)"
            )
        }
    }

    /**
     * Version 5 -> 6 (Duha, Qiyam & Nawafil - Phase 3):
     * Adds sunnah_reminder_settings table for custom Duha, Last Third of Night (Qiyam),
     * Witr, and Rawatib settings (all OFF by default), preserving 100% of existing tables and rows.
     */
    val MIGRATION_5_6: Migration = object : Migration(5, 6) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `sunnah_reminder_settings` (
                    `id` INTEGER NOT NULL,
                    `duhaEnabled` INTEGER NOT NULL,
                    `duhaPrimaryTimeHHmm` TEXT NOT NULL,
                    `duhaSecondEnabled` INTEGER NOT NULL,
                    `duhaSecondTimeHHmm` TEXT NOT NULL,
                    `duhaSoundMode` TEXT NOT NULL,
                    `duhaVibrate` INTEGER NOT NULL,
                    `qiyamEnabled` INTEGER NOT NULL,
                    `qiyamMode` TEXT NOT NULL,
                    `qiyamMinutesBeforeLastThird` INTEGER NOT NULL,
                    `qiyamCustomTimeHHmm` TEXT NOT NULL,
                    `qiyamSoundMode` TEXT NOT NULL,
                    `qiyamVibrate` INTEGER NOT NULL,
                    `witrEnabled` INTEGER NOT NULL,
                    `witrTimeHHmm` TEXT NOT NULL,
                    `witrSoundMode` TEXT NOT NULL,
                    `witrVibrate` INTEGER NOT NULL,
                    `rawatibEnabled` INTEGER NOT NULL,
                    `rawatibFajrBefore` INTEGER NOT NULL,
                    `rawatibDhuhrBefore` INTEGER NOT NULL,
                    `rawatibDhuhrAfter` INTEGER NOT NULL,
                    `rawatibMaghribAfter` INTEGER NOT NULL,
                    `rawatibIshaAfter` INTEGER NOT NULL,
                    `rawatibSoundMode` TEXT NOT NULL,
                    `rawatibVibrate` INTEGER NOT NULL,
                    `updatedAtEpochMs` INTEGER NOT NULL,
                    PRIMARY KEY(`id`)
                )
                """.trimIndent()
            )
        }
    }

    /**
     * Version 6 -> 7 (Fasting Calendar & Voluntary Fasting Reminders - Phase 4):
     * Adds fasting_settings table preserving 100% of existing tables and rows.
     */
    val MIGRATION_6_7: Migration = object : Migration(6, 7) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `fasting_settings` (
                    `id` INTEGER NOT NULL,
                    `hijriDayOffset` INTEGER NOT NULL,
                    `mondayThursdayEnabled` INTEGER NOT NULL,
                    `mondayEveningEnabled` INTEGER NOT NULL,
                    `thursdayEveningEnabled` INTEGER NOT NULL,
                    `whiteDaysEnabled` INTEGER NOT NULL,
                    `whiteDaysDay12EveningEnabled` INTEGER NOT NULL,
                    `whiteDaysEachEveEnabled` INTEGER NOT NULL,
                    `fajrDayReminderEnabled` INTEGER NOT NULL,
                    `eveningReminderTimeHHmm` TEXT NOT NULL,
                    `fajrFallbackTimeHHmm` TEXT NOT NULL,
                    `soundMode` TEXT NOT NULL,
                    `vibrate` INTEGER NOT NULL,
                    `updatedAtEpochMs` INTEGER NOT NULL,
                    PRIMARY KEY(`id`)
                )
                """.trimIndent()
            )
        }
    }

    /**
     * Version 7 -> 8 (Verified Islamic Content Library - Phase 5):
     * Adds islamic_library_items table with strict verification lifecycle indices,
     * preserving 100% of existing tables and rows.
     */
    val MIGRATION_7_8: Migration = object : Migration(7, 8) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `islamic_library_items` (
                    `id` TEXT NOT NULL,
                    `contentType` TEXT NOT NULL,
                    `categoryId` TEXT NOT NULL,
                    `titleAr` TEXT NOT NULL,
                    `fullTextAr` TEXT NOT NULL,
                    `notificationPreviewAr` TEXT NOT NULL,
                    `narratorAr` TEXT,
                    `muhaddithAr` TEXT,
                    `speakerNameAr` TEXT,
                    `sourceBookAr` TEXT NOT NULL,
                    `volumeOrNumberAr` TEXT NOT NULL,
                    `rulingAr` TEXT NOT NULL,
                    `takhrijAr` TEXT NOT NULL,
                    `referenceUrl` TEXT NOT NULL,
                    `reviewStatus` TEXT NOT NULL,
                    `reviewedDateIso` TEXT NOT NULL,
                    `reviewerId` TEXT NOT NULL,
                    `prayerTagsCsv` TEXT NOT NULL,
                    `isBookmarked` INTEGER NOT NULL,
                    PRIMARY KEY(`id`)
                )
                """.trimIndent()
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_islamic_library_items_reviewStatus` ON `islamic_library_items` (`reviewStatus`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_islamic_library_items_contentType` ON `islamic_library_items` (`contentType`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_islamic_library_items_categoryId` ON `islamic_library_items` (`categoryId`)"
            )
        }
    }

    val ALL_MIGRATIONS: Array<Migration> = arrayOf(
        MIGRATION_2_3,
        MIGRATION_3_4,
        MIGRATION_4_5,
        MIGRATION_5_6,
        MIGRATION_6_7,
        MIGRATION_7_8
    )
}
