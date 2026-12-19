package com.example.core

import android.content.Context
import com.example.data.local.AppDatabase
import com.example.data.repository.AiAssistantRepository
import com.example.data.repository.DhikrRepository
import com.example.data.repository.PreferencesRepository
import com.example.fasting.data.FastingRepository
import com.example.fasting.notifications.FastingReminderScheduler
import com.example.islamiccontent.data.IslamicLibraryRepository
import com.example.prayer.data.PrayerNotificationRepository
import com.example.prayer.data.PrayerRepository
import com.example.prayer.data.SunnahReminderRepository
import com.example.prayer.domain.PrayerTimesCalculator
import com.example.prayer.domain.SunnahTimesCalculator
import com.example.prayer.notifications.PrayerNotificationScheduler
import com.example.tracker.data.TrackerRepository
import com.example.tracker.reminders.TrackerReminderScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

class AppContainer(context: Context) {
    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    val database: AppDatabase by lazy {
        AppDatabase.getDatabase(context, applicationScope)
    }

    val dhikrRepository: DhikrRepository by lazy {
        DhikrRepository(database.dhikrDao(), database.progressDao())
    }

    val preferencesRepository: PreferencesRepository by lazy {
        PreferencesRepository(context)
    }

    val aiAssistantRepository: AiAssistantRepository by lazy {
        AiAssistantRepository(dhikrRepository)
    }

    val prayerTimesCalculator: PrayerTimesCalculator by lazy {
        PrayerTimesCalculator()
    }

    val sunnahTimesCalculator: SunnahTimesCalculator by lazy {
        SunnahTimesCalculator(prayerTimesCalculator)
    }

    val prayerRepository: PrayerRepository by lazy {
        PrayerRepository(database.prayerSettingsDao(), prayerTimesCalculator)
    }

    val prayerNotificationRepository: PrayerNotificationRepository by lazy {
        PrayerNotificationRepository(database.prayerNotificationDao())
    }

    val sunnahReminderRepository: SunnahReminderRepository by lazy {
        SunnahReminderRepository(database.sunnahReminderDao())
    }

    val prayerNotificationScheduler: PrayerNotificationScheduler by lazy {
        PrayerNotificationScheduler(context.applicationContext, prayerTimesCalculator, sunnahTimesCalculator)
    }

    val fastingRepository: FastingRepository by lazy {
        FastingRepository(database.fastingDao())
    }

    val fastingReminderScheduler: FastingReminderScheduler by lazy {
        FastingReminderScheduler(context.applicationContext, prayerTimesCalculator)
    }

    val islamicLibraryRepository: IslamicLibraryRepository by lazy {
        IslamicLibraryRepository(database.islamicLibraryDao())
    }

    val trackerRepository: TrackerRepository by lazy {
        TrackerRepository(database.trackerDao())
    }

    val trackerReminderScheduler: TrackerReminderScheduler by lazy {
        TrackerReminderScheduler(context.applicationContext)
    }
}
