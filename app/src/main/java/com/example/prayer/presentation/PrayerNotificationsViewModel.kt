package com.example.prayer.presentation

import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.prayer.data.PrayerNotificationRepository
import com.example.prayer.data.PrayerRepository
import com.example.prayer.domain.PrayerContentPreference
import com.example.prayer.domain.PrayerNotificationConfig
import com.example.prayer.domain.PrayerSettings
import com.example.prayer.domain.PrayerSoundMode
import com.example.prayer.domain.PrayerType
import com.example.prayer.notifications.PrayerNotificationScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class PrayerNotificationsUiState(
    val prayerSettings: PrayerSettings = PrayerSettings(),
    val configs: List<PrayerNotificationConfig> = PrayerNotificationConfig.defaultForAllObligatory(),
    val hasNotificationPermission: Boolean = true,
    val canScheduleExactAlarms: Boolean = true,
    val scheduledAlarmsCount: Int = 0,
    val statusMessageAr: String? = null,
    val isLoading: Boolean = true
) {
    val enabledPrayersCount: Int
        get() = configs.count { it.enabled && (it.notifyAtTime || it.preReminderMinutes > 0) }
}

class PrayerNotificationsViewModel(
    private val prayerRepository: PrayerRepository,
    private val notificationRepository: PrayerNotificationRepository,
    private val scheduler: PrayerNotificationScheduler
) : ViewModel() {

    private val _permissionRefreshTick = MutableStateFlow(0)
    private val _scheduledCount = MutableStateFlow(0)
    private val _statusMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<PrayerNotificationsUiState> = combine(
        prayerRepository.settingsFlow,
        notificationRepository.configsFlow,
        _permissionRefreshTick,
        _scheduledCount,
        _statusMessage
    ) { settings, configs, _, scheduledCount, message ->
        PrayerNotificationsUiState(
            prayerSettings = settings,
            configs = configs,
            hasNotificationPermission = scheduler.hasNotificationPermission(),
            canScheduleExactAlarms = scheduler.canScheduleExactAlarms(),
            scheduledAlarmsCount = scheduledCount,
            statusMessageAr = message,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = PrayerNotificationsUiState(
            hasNotificationPermission = scheduler.hasNotificationPermission(),
            canScheduleExactAlarms = scheduler.canScheduleExactAlarms()
        )
    )

    init {
        viewModelScope.launch {
            notificationRepository.ensureDefaultsSeeded()
            resyncAllAlarmsInternal(showFeedback = false)
        }
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun buildExactAlarmSettingsIntent(): Intent? = scheduler.buildExactAlarmSettingsIntent()

    fun refreshPermissionsAndResync() {
        _permissionRefreshTick.value += 1
        viewModelScope.launch {
            resyncAllAlarmsInternal(showFeedback = true)
        }
    }

    fun setPrayerEnabled(prayerType: PrayerType, enabled: Boolean) {
        viewModelScope.launch {
            notificationRepository.setEnabled(prayerType, enabled)
            resyncAllAlarmsInternal(
                customMessage = if (enabled) {
                    "تم تفعيل إشعار ${prayerType.subtitleAr}."
                } else {
                    "تم إيقاف إشعار ${prayerType.subtitleAr}."
                }
            )
        }
    }

    fun setNotifyAtTime(prayerType: PrayerType, notifyAtTime: Boolean) {
        viewModelScope.launch {
            notificationRepository.setNotifyAtTime(prayerType, notifyAtTime)
            resyncAllAlarmsInternal(showFeedback = false)
        }
    }

    fun setPreReminderMinutes(prayerType: PrayerType, minutes: Int) {
        viewModelScope.launch {
            notificationRepository.setPreReminderMinutes(prayerType, minutes)
            resyncAllAlarmsInternal(
                customMessage = if (minutes > 0) {
                    "تم ضبط تذكير قبل ${prayerType.subtitleAr} بـ $minutes دقيقة."
                } else {
                    "تم إيقاف التذكير المسبق لـ ${prayerType.subtitleAr}."
                }
            )
        }
    }

    fun setSoundMode(prayerType: PrayerType, mode: PrayerSoundMode) {
        viewModelScope.launch {
            notificationRepository.setSoundMode(prayerType, mode)
            resyncAllAlarmsInternal(showFeedback = false)
        }
    }

    fun setVibrate(prayerType: PrayerType, vibrate: Boolean) {
        viewModelScope.launch {
            notificationRepository.setVibrate(prayerType, vibrate)
            resyncAllAlarmsInternal(showFeedback = false)
        }
    }

    fun setContentPreference(prayerType: PrayerType, preference: PrayerContentPreference) {
        viewModelScope.launch {
            notificationRepository.setContentPreference(prayerType, preference)
            resyncAllAlarmsInternal(showFeedback = false)
        }
    }

    fun sendTestNotification(prayerType: PrayerType = PrayerType.FAJR) {
        viewModelScope.launch {
            val settings = prayerRepository.getSettings()
            val config = notificationRepository.getConfig(prayerType)
            val sent = scheduler.sendTestPrayerNotification(
                prayerType = prayerType,
                config = config,
                cityNameAr = settings.cityNameAr
            )
            _permissionRefreshTick.value += 1
            _statusMessage.value = if (sent) {
                "تم إرسال إشعار تجريبي لـ ${prayerType.subtitleAr} بمحتوى موثق؛ اضغط على الإشعار لعرض التفاصيل والمصدر."
            } else {
                "تعذر إرسال الإشعار التجريبي؛ يرجى منح إذن الإشعارات أولًا."
            }
        }
    }

    private suspend fun resyncAllAlarmsInternal(
        showFeedback: Boolean = false,
        customMessage: String? = null
    ) {
        val settings = prayerRepository.getSettings()
        val configs = notificationRepository.getAllConfigs()
        val syncResult = scheduler.syncAllPrayerAlarms(settings, configs)
        _scheduledCount.value = syncResult.scheduledAlarms.size
        _permissionRefreshTick.value += 1

        if (customMessage != null) {
            _statusMessage.value = when {
                !syncResult.cityConfigured -> "$customMessage (يرجى اختيار مدينتك من مواقيت الصلاة لتفعيل الجدولة)"
                !syncResult.hasNotificationPermission -> "$customMessage (يرجى السماح بالإشعارات لظهورها)"
                else -> customMessage
            }
        } else if (showFeedback) {
            _statusMessage.value = when {
                !syncResult.cityConfigured -> "لم يتم اختيار المدينة بعد؛ اختر مدينتك لجدولة مواقيت الصلاة."
                !syncResult.hasNotificationPermission -> "إذن الإشعارات مرفوض حاليًا."
                !syncResult.usedExactAlarms -> "تمت إعادة الجدولة بنمط مرن (قد يتأخر الإشعار بضع دقائق دون إذن المنبه الدقيق)."
                else -> "تمت إعادة جدولة ${syncResult.scheduledAlarms.size} تنبيهًا بدقة عالية."
            }
        }
    }

    class Factory(
        private val prayerRepository: PrayerRepository,
        private val notificationRepository: PrayerNotificationRepository,
        private val scheduler: PrayerNotificationScheduler
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return PrayerNotificationsViewModel(prayerRepository, notificationRepository, scheduler) as T
        }
    }
}
