package com.example.prayer.presentation

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.prayer.data.GpsLocationResult
import com.example.prayer.data.OfflineLocationHelper
import com.example.prayer.data.PrayerNotificationRepository
import com.example.prayer.data.PrayerRepository
import com.example.prayer.data.SunnahReminderRepository
import com.example.prayer.domain.ArabicPrayerFormatter
import com.example.prayer.domain.CalculationMethodOption
import com.example.prayer.domain.EgyptCitiesCatalog
import com.example.prayer.domain.EgyptCity
import com.example.prayer.domain.MadhabOption
import com.example.prayer.domain.PrayerDaySchedule
import com.example.prayer.domain.PrayerNotificationConfig
import com.example.prayer.domain.PrayerSettings
import com.example.prayer.domain.PrayerType
import com.example.prayer.notifications.PrayerNotificationScheduler
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.time.Duration
import java.time.Instant
import java.time.ZoneId

data class PrayerTimesUiState(
    val settings: PrayerSettings = PrayerSettings(),
    val schedule: PrayerDaySchedule? = null,
    val countdownText: String = "00:00:00",
    val remainingReadableAr: String = "",
    val sunriseCountdownText: String? = null,
    val notificationConfigs: Map<PrayerType, PrayerNotificationConfig> =
        PrayerNotificationConfig.defaultForAllObligatory().associateBy { it.prayerType },
    val isLoading: Boolean = true,
    val isLocatingGps: Boolean = false,
    val statusMessageAr: String? = null,
    val citySearchQuery: String = "",
    val filteredCities: List<EgyptCity> = EgyptCitiesCatalog.cities
) {
    val enabledNotificationsCount: Int
        get() = notificationConfigs.values.count { it.enabled && (it.notifyAtTime || it.preReminderMinutes > 0) }
}

class PrayerTimesViewModel(
    private val prayerRepository: PrayerRepository,
    private val notificationRepository: PrayerNotificationRepository? = null,
    private val notificationScheduler: PrayerNotificationScheduler? = null,
    private val sunnahReminderRepository: SunnahReminderRepository? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(PrayerTimesUiState())
    val uiState: StateFlow<PrayerTimesUiState> = _uiState.asStateFlow()

    init {
        observeSettings()
        observeNotificationConfigs()
        startClockTicker()
    }

    private fun observeNotificationConfigs() {
        val repo = notificationRepository ?: return
        viewModelScope.launch {
            repo.ensureDefaultsSeeded()
            repo.configsFlow.collect { configs ->
                _uiState.update { it.copy(notificationConfigs = configs.associateBy { c -> c.prayerType }) }
            }
        }
    }

    private suspend fun syncPrayerAlarmsIfConfigured() {
        val scheduler = notificationScheduler ?: return
        val settings = prayerRepository.getSettings()
        notificationRepository?.let { repo ->
            val configs = repo.getAllConfigs()
            scheduler.syncAllPrayerAlarms(settings, configs)
        }
        sunnahReminderRepository?.let { sunnahRepo ->
            val sunnahSettings = sunnahRepo.getSettings()
            scheduler.syncAllSunnahAlarms(settings, sunnahSettings)
        }
    }

    private fun observeSettings() {
        viewModelScope.launch {
            prayerRepository.settingsFlow.collect { settings ->
                recomputeForNow(settings = settings, isLoading = false)
            }
        }
    }

    private fun startClockTicker() {
        viewModelScope.launch {
            while (isActive) {
                delay(1000L)
                val currentSettings = _uiState.value.settings
                if (currentSettings.isCitySelected) {
                    recomputeForNow(settings = currentSettings, isLoading = false)
                }
            }
        }
    }

    private fun recomputeForNow(settings: PrayerSettings, isLoading: Boolean) {
        val nowInstant = Instant.now()
        val schedule = prayerRepository.calculateSchedule(settings, nowInstant)
        if (schedule == null) {
            _uiState.update {
                it.copy(
                    settings = settings,
                    schedule = null,
                    countdownText = "00:00:00",
                    remainingReadableAr = "",
                    sunriseCountdownText = null,
                    isLoading = isLoading
                )
            }
            return
        }

        val zoneId = try {
            ZoneId.of(schedule.timeZoneId)
        } catch (_: Exception) {
            ZoneId.of(PrayerSettings.DEFAULT_EGYPT_TIMEZONE)
        }
        val nowZoned = nowInstant.atZone(zoneId)
        val remaining = schedule.nextPrayerStatus.remainingDuration(nowZoned)
        val sunriseRemaining = schedule.nextPrayerStatus.upcomingSunriseTime?.let { sunrise ->
            val diff = Duration.between(nowZoned.toInstant(), sunrise.toInstant())
            if (!diff.isNegative) ArabicPrayerFormatter.formatCountdown(diff) else null
        }

        _uiState.update {
            it.copy(
                settings = settings,
                schedule = schedule,
                countdownText = ArabicPrayerFormatter.formatCountdown(remaining),
                remainingReadableAr = ArabicPrayerFormatter.formatRemainingReadableAr(remaining),
                sunriseCountdownText = sunriseRemaining,
                isLoading = isLoading
            )
        }
    }

    fun onCitySearchQueryChanged(query: String) {
        _uiState.update {
            it.copy(
                citySearchQuery = query,
                filteredCities = EgyptCitiesCatalog.search(query)
            )
        }
    }

    fun selectManualCity(city: EgyptCity) {
        viewModelScope.launch {
            prayerRepository.selectManualCity(city)
            syncPrayerAlarmsIfConfigured()
            _uiState.update {
                it.copy(
                    citySearchQuery = "",
                    filteredCities = EgyptCitiesCatalog.cities,
                    statusMessageAr = "تم حفظ المدينة: ${city.cityNameAr} (${city.governorateNameAr})"
                )
            }
        }
    }

    fun detectLocationViaGps(context: Context) {
        if (_uiState.value.isLocatingGps) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLocatingGps = true, statusMessageAr = null) }
            when (val result = OfflineLocationHelper.fetchCurrentLocation(context)) {
                is GpsLocationResult.Success -> {
                    val saved = prayerRepository.saveGpsLocation(result.latitude, result.longitude)
                    syncPrayerAlarmsIfConfigured()
                    _uiState.update {
                        it.copy(
                            isLocatingGps = false,
                            statusMessageAr = "تم تحديد الموقع محليًا: ${saved.displayLocationAr}"
                        )
                    }
                }
                is GpsLocationResult.Failure -> {
                    _uiState.update {
                        it.copy(
                            isLocatingGps = false,
                            statusMessageAr = result.messageAr
                        )
                    }
                }
            }
        }
    }

    fun reportLocationPermissionDenied() {
        _uiState.update {
            it.copy(
                isLocatingGps = false,
                statusMessageAr = "تحديد الموقع اختياري تمامًا. يمكنك اختيار محافظتك ومدينتك يدويًا من القائمة."
            )
        }
    }

    fun updateCalculationMethod(method: CalculationMethodOption) {
        viewModelScope.launch {
            prayerRepository.updateCalculationMethod(method)
            syncPrayerAlarmsIfConfigured()
        }
    }

    fun updateMadhab(madhab: MadhabOption) {
        viewModelScope.launch {
            prayerRepository.updateMadhab(madhab)
            syncPrayerAlarmsIfConfigured()
        }
    }

    fun adjustPrayerMinutes(prayerType: PrayerType, delta: Int) {
        val current = _uiState.value.settings.adjustments.forPrayer(prayerType)
        val next = current + delta
        viewModelScope.launch {
            prayerRepository.updateAdjustment(prayerType, next)
            syncPrayerAlarmsIfConfigured()
        }
    }

    fun resetAdjustments() {
        viewModelScope.launch {
            prayerRepository.resetAdjustments()
            syncPrayerAlarmsIfConfigured()
            _uiState.update { it.copy(statusMessageAr = "تمت إعادة ضبط جميع التعديلات اليدوية إلى الصفر") }
        }
    }

    fun clearStatusMessage() {
        _uiState.update { it.copy(statusMessageAr = null) }
    }

    class Factory(
        private val prayerRepository: PrayerRepository,
        private val notificationRepository: PrayerNotificationRepository? = null,
        private val notificationScheduler: PrayerNotificationScheduler? = null,
        private val sunnahReminderRepository: SunnahReminderRepository? = null
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return PrayerTimesViewModel(
                prayerRepository = prayerRepository,
                notificationRepository = notificationRepository,
                notificationScheduler = notificationScheduler,
                sunnahReminderRepository = sunnahReminderRepository
            ) as T
        }
    }
}
