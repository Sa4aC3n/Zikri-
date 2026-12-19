package com.example.prayer.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.prayer.data.PrayerRepository
import com.example.prayer.data.SunnahReminderRepository
import com.example.prayer.domain.DailySunnahWindows
import com.example.prayer.domain.PrayerSettings
import com.example.prayer.domain.PrayerSoundMode
import com.example.prayer.domain.QiyamReminderMode
import com.example.prayer.domain.SunnahReminderSettings
import com.example.prayer.domain.SunnahTimeValidation
import com.example.prayer.domain.SunnahTimesCalculator
import com.example.prayer.notifications.PrayerNotificationScheduler
import com.example.tracker.reminders.TrackerReminderScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SunnahRemindersUiState(
    val prayerSettings: PrayerSettings = PrayerSettings(),
    val sunnahSettings: SunnahReminderSettings = SunnahReminderSettings(),
    val dailyWindows: DailySunnahWindows? = null,
    val duhaPrimaryValidation: SunnahTimeValidation? = null,
    val duhaSecondValidation: SunnahTimeValidation? = null,
    val qiyamValidation: SunnahTimeValidation? = null,
    val witrValidation: SunnahTimeValidation? = null,
    val statusMessageAr: String? = null,
    val isLoading: Boolean = true
)

class SunnahRemindersViewModel(
    private val prayerRepository: PrayerRepository,
    private val sunnahRepository: SunnahReminderRepository,
    private val sunnahCalculator: SunnahTimesCalculator,
    private val scheduler: PrayerNotificationScheduler
) : ViewModel() {

    private val _statusMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<SunnahRemindersUiState> = combine(
        prayerRepository.settingsFlow,
        sunnahRepository.settingsFlow,
        _statusMessage
    ) { prayerSettings, sunnahSettings, message ->
        val windows = if (prayerSettings.isCitySelected) {
            sunnahCalculator.calculateDailyWindows(prayerSettings)
        } else {
            null
        }

        val duhaPrimaryVal = windows?.let {
            sunnahCalculator.validateDuhaManualTime(sunnahSettings.duhaPrimaryTimeHHmm, it.duhaWindow)
        }
        val duhaSecondVal = windows?.let {
            sunnahCalculator.validateDuhaManualTime(sunnahSettings.duhaSecondTimeHHmm, it.duhaWindow)
        }
        val qiyamVal = windows?.let {
            sunnahCalculator.resolveQiyamTriggerTime(sunnahSettings, it.nightQiyamWindow)
        }
        val witrVal = windows?.let {
            sunnahCalculator.resolveTimeInsideOvernightWindow(
                timeHHmm = sunnahSettings.witrTimeHHmm,
                windowStart = it.witrWindow.startIsha,
                windowEnd = it.witrWindow.endFajr,
                windowNameAr = "صلاة الوتر"
            )
        }

        SunnahRemindersUiState(
            prayerSettings = prayerSettings,
            sunnahSettings = sunnahSettings,
            dailyWindows = windows,
            duhaPrimaryValidation = duhaPrimaryVal,
            duhaSecondValidation = duhaSecondVal,
            qiyamValidation = qiyamVal,
            witrValidation = witrVal,
            statusMessageAr = message,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SunnahRemindersUiState()
    )

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    private fun updateAndSync(
        feedbackAr: String? = null,
        transform: (SunnahReminderSettings) -> SunnahReminderSettings
    ) {
        viewModelScope.launch {
            val updated = sunnahRepository.updateSettings(transform)
            val prayerSettings = prayerRepository.getSettings()
            scheduler.syncAllSunnahAlarms(prayerSettings, updated)
            if (feedbackAr != null) {
                _statusMessage.value = feedbackAr
            }
        }
    }

    // ===== Duha =====

    fun setDuhaEnabled(enabled: Boolean) {
        updateAndSync(
            feedbackAr = if (enabled) "تم تفعيل تذكير صلاة الضحى." else "تم إيقاف تذكير صلاة الضحى."
        ) { it.copy(duhaEnabled = enabled) }
    }

    fun setDuhaPrimaryTime(hour: Int, minute: Int) {
        val hhmm = TrackerReminderScheduler.formatTimeHHmm(hour, minute)
        updateAndSync("تم تحديث وقت تذكير الضحى.") { it.copy(duhaPrimaryTimeHHmm = hhmm) }
    }

    fun adjustDuhaPrimaryIntoLegalWindow() {
        val mid = uiState.value.dailyWindows?.duhaWindow?.recommendedMidTime ?: return
        val hhmm = SunnahTimesCalculator.formatTimeHHmm(mid)
        updateAndSync("تم ضبط وقت الضحى داخل النافذة الشرعية تلقائيًا.") {
            it.copy(duhaPrimaryTimeHHmm = hhmm)
        }
    }

    fun setDuhaSecondEnabled(enabled: Boolean) {
        updateAndSync { it.copy(duhaSecondEnabled = enabled) }
    }

    fun setDuhaSecondTime(hour: Int, minute: Int) {
        val hhmm = TrackerReminderScheduler.formatTimeHHmm(hour, minute)
        updateAndSync { it.copy(duhaSecondTimeHHmm = hhmm) }
    }

    fun setDuhaSoundMode(mode: PrayerSoundMode) {
        updateAndSync { it.copy(duhaSoundMode = mode) }
    }

    fun setDuhaVibrate(vibrate: Boolean) {
        updateAndSync { it.copy(duhaVibrate = vibrate) }
    }

    // ===== Qiyam & Last Third =====

    fun setQiyamEnabled(enabled: Boolean) {
        updateAndSync(
            feedbackAr = if (enabled) "تم تفعيل تذكير قيام الليل." else "تم إيقاف تذكير قيام الليل."
        ) { it.copy(qiyamEnabled = enabled) }
    }

    fun setQiyamMode(mode: QiyamReminderMode) {
        updateAndSync { it.copy(qiyamMode = mode) }
    }

    fun setQiyamMinutesBeforeLastThird(minutes: Int) {
        updateAndSync { it.copy(qiyamMinutesBeforeLastThird = minutes) }
    }

    fun setQiyamCustomTime(hour: Int, minute: Int) {
        val hhmm = TrackerReminderScheduler.formatTimeHHmm(hour, minute)
        updateAndSync { it.copy(qiyamCustomTimeHHmm = hhmm) }
    }

    fun setQiyamSoundMode(mode: PrayerSoundMode) {
        updateAndSync { it.copy(qiyamSoundMode = mode) }
    }

    fun setQiyamVibrate(vibrate: Boolean) {
        updateAndSync { it.copy(qiyamVibrate = vibrate) }
    }

    // ===== Witr =====

    fun setWitrEnabled(enabled: Boolean) {
        updateAndSync(
            feedbackAr = if (enabled) "تم تفعيل تذكير صلاة الوتر." else "تم إيقاف تذكير صلاة الوتر."
        ) { it.copy(witrEnabled = enabled) }
    }

    fun setWitrTime(hour: Int, minute: Int) {
        val hhmm = TrackerReminderScheduler.formatTimeHHmm(hour, minute)
        updateAndSync { it.copy(witrTimeHHmm = hhmm) }
    }

    fun setWitrSoundMode(mode: PrayerSoundMode) {
        updateAndSync { it.copy(witrSoundMode = mode) }
    }

    fun setWitrVibrate(vibrate: Boolean) {
        updateAndSync { it.copy(witrVibrate = vibrate) }
    }

    // ===== Rawatib =====

    fun setRawatibEnabled(enabled: Boolean) {
        updateAndSync(
            feedbackAr = if (enabled) "تم تفعيل تذكيرات السنن الرواتب." else "تم إيقاف تذكيرات السنن الرواتب."
        ) { it.copy(rawatibEnabled = enabled) }
    }

    fun setRawatibSlot(
        fajrBefore: Boolean? = null,
        dhuhrBefore: Boolean? = null,
        dhuhrAfter: Boolean? = null,
        maghribAfter: Boolean? = null,
        ishaAfter: Boolean? = null
    ) {
        updateAndSync { current ->
            current.copy(
                rawatibFajrBefore = fajrBefore ?: current.rawatibFajrBefore,
                rawatibDhuhrBefore = dhuhrBefore ?: current.rawatibDhuhrBefore,
                rawatibDhuhrAfter = dhuhrAfter ?: current.rawatibDhuhrAfter,
                rawatibMaghribAfter = maghribAfter ?: current.rawatibMaghribAfter,
                rawatibIshaAfter = ishaAfter ?: current.rawatibIshaAfter
            )
        }
    }

    fun setRawatibSoundMode(mode: PrayerSoundMode) {
        updateAndSync { it.copy(rawatibSoundMode = mode) }
    }

    fun setRawatibVibrate(vibrate: Boolean) {
        updateAndSync { it.copy(rawatibVibrate = vibrate) }
    }

    class Factory(
        private val prayerRepository: PrayerRepository,
        private val sunnahRepository: SunnahReminderRepository,
        private val sunnahCalculator: SunnahTimesCalculator,
        private val scheduler: PrayerNotificationScheduler
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SunnahRemindersViewModel(
                prayerRepository = prayerRepository,
                sunnahRepository = sunnahRepository,
                sunnahCalculator = sunnahCalculator,
                scheduler = scheduler
            ) as T
        }
    }
}
