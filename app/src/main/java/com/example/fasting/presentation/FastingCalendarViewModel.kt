package com.example.fasting.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.fasting.data.FastingRepository
import com.example.fasting.domain.FastingCalendarDay
import com.example.fasting.domain.FastingCalendarEngine
import com.example.fasting.domain.FastingSettings
import com.example.fasting.domain.HijriMonthYear
import com.example.fasting.notifications.FastingReminderScheduler
import com.example.prayer.data.PrayerRepository
import com.example.prayer.domain.PrayerSoundMode
import com.example.tracker.reminders.TrackerReminderScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class FastingCalendarUiState(
    val displayedMonth: HijriMonthYear = FastingCalendarEngine.currentHijriMonthYear(),
    val monthDays: List<FastingCalendarDay> = emptyList(),
    val upcomingDays: List<FastingCalendarDay> = emptyList(),
    val settings: FastingSettings = FastingSettings(),
    val statusMessageAr: String? = null,
    val isLoading: Boolean = true
)

class FastingCalendarViewModel(
    private val fastingRepository: FastingRepository,
    private val prayerRepository: PrayerRepository,
    private val fastingScheduler: FastingReminderScheduler,
    private val todayProvider: () -> LocalDate = { LocalDate.now() }
) : ViewModel() {

    private val _displayedMonthOverride = MutableStateFlow<HijriMonthYear?>(null)
    private val _statusMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<FastingCalendarUiState> = combine(
        fastingRepository.settingsFlow,
        _displayedMonthOverride,
        _statusMessage
    ) { settings, monthOverride, message ->
        val today = todayProvider()
        val displayed = monthOverride ?: FastingCalendarEngine.currentHijriMonthYear(today, settings.hijriDayOffset)
        val monthDays = FastingCalendarEngine.buildHijriMonthDays(
            hijriYear = displayed.hijriYear,
            hijriMonth = displayed.hijriMonth,
            hijriDayOffset = settings.hijriDayOffset,
            today = today
        )
        val upcoming = FastingCalendarEngine.upcomingRecommendedFastingDays(
            fromDate = today,
            hijriDayOffset = settings.hijriDayOffset,
            lookaheadDays = 35,
            maxResults = 6
        )

        FastingCalendarUiState(
            displayedMonth = displayed,
            monthDays = monthDays,
            upcomingDays = upcoming,
            settings = settings,
            statusMessageAr = message,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = FastingCalendarUiState()
    )

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun goToPreviousHijriMonth() {
        _displayedMonthOverride.value = FastingCalendarEngine.previousHijriMonth(uiState.value.displayedMonth)
    }

    fun goToNextHijriMonth() {
        _displayedMonthOverride.value = FastingCalendarEngine.nextHijriMonth(uiState.value.displayedMonth)
    }

    fun goToCurrentHijriMonth() {
        _displayedMonthOverride.value = null
    }

    private fun updateAndSync(
        feedbackAr: String? = null,
        transform: (FastingSettings) -> FastingSettings
    ) {
        viewModelScope.launch {
            val updated = fastingRepository.updateSettings(transform)
            val prayerSettings = prayerRepository.getSettings()
            fastingScheduler.syncFastingReminders(updated, prayerSettings)
            if (feedbackAr != null) {
                _statusMessage.value = feedbackAr
            }
        }
    }

    fun setHijriDayOffset(offset: Int) {
        val clamped = offset.coerceIn(-2, 2)
        updateAndSync("تم تعديل التاريخ الهجري (${if (clamped > 0) "+$clamped" else "$clamped"} يوم) وإعادة جدولة التذكيرات.") {
            it.copy(hijriDayOffset = clamped)
        }
    }

    fun setMondayThursdayEnabled(enabled: Boolean) {
        updateAndSync(
            if (enabled) "تم تفعيل تذكيرات صيام الاثنين والخميس." else "تم إيقاف تذكيرات الاثنين والخميس."
        ) { it.copy(mondayThursdayEnabled = enabled) }
    }

    fun setMondayEveningEnabled(enabled: Boolean) {
        updateAndSync { it.copy(mondayEveningEnabled = enabled) }
    }

    fun setThursdayEveningEnabled(enabled: Boolean) {
        updateAndSync { it.copy(thursdayEveningEnabled = enabled) }
    }

    fun setWhiteDaysEnabled(enabled: Boolean) {
        updateAndSync(
            if (enabled) "تم تفعيل تذكيرات الأيام البيض (13 و14 و15)." else "تم إيقاف تذكيرات الأيام البيض."
        ) { it.copy(whiteDaysEnabled = enabled) }
    }

    fun setWhiteDaysDay12EveningEnabled(enabled: Boolean) {
        updateAndSync { it.copy(whiteDaysDay12EveningEnabled = enabled) }
    }

    fun setWhiteDaysEachEveEnabled(enabled: Boolean) {
        updateAndSync { it.copy(whiteDaysEachEveEnabled = enabled) }
    }

    fun setFajrDayReminderEnabled(enabled: Boolean) {
        updateAndSync { it.copy(fajrDayReminderEnabled = enabled) }
    }

    fun setEveningReminderTime(hour: Int, minute: Int) {
        val hhmm = TrackerReminderScheduler.formatTimeHHmm(hour, minute)
        updateAndSync("تم تحديث وقت التذكير المسائي إلى ${TrackerReminderScheduler.formatTimeArabic12h(hhmm)}.") {
            it.copy(eveningReminderTimeHHmm = hhmm)
        }
    }

    fun setSoundMode(mode: PrayerSoundMode) {
        updateAndSync { it.copy(soundMode = mode) }
    }

    fun setVibrate(vibrate: Boolean) {
        updateAndSync { it.copy(vibrate = vibrate) }
    }

    class Factory(
        private val fastingRepository: FastingRepository,
        private val prayerRepository: PrayerRepository,
        private val fastingScheduler: FastingReminderScheduler
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return FastingCalendarViewModel(fastingRepository, prayerRepository, fastingScheduler) as T
        }
    }
}
