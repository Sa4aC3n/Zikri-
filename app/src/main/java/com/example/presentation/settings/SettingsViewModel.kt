package com.example.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.core.notifications.DhikrNotificationTone
import com.example.core.notifications.SoundSelectionMode
import com.example.data.repository.PreferencesRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val preferencesRepository: PreferencesRepository
) : ViewModel() {

    val themeMode: StateFlow<String> = preferencesRepository.themeMode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "LIGHT")

    val themePalette: StateFlow<String> = preferencesRepository.themePalette
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "EMERALD")

    val isGlowingEnabled: StateFlow<Boolean> = preferencesRepository.isGlowingEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val fontSizeScale: StateFlow<Float> = preferencesRepository.fontSizeScale
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 1.0f)

    val isVibrationEnabled: StateFlow<Boolean> = preferencesRepository.isVibrationEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val isSoundEnabled: StateFlow<Boolean> = preferencesRepository.isSoundEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val isNotificationSoundEnabled: StateFlow<Boolean> = preferencesRepository.isNotificationSoundEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val notificationSoundMode: StateFlow<String> = preferencesRepository.notificationSoundMode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SoundSelectionMode.SMART_RANDOM.id)

    val avoidImmediateToneRepeat: StateFlow<Boolean> = preferencesRepository.avoidImmediateToneRepeat
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val notificationTone: StateFlow<String> = preferencesRepository.notificationTone
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DhikrNotificationTone.DEFAULT.id)

    val isNotificationsEnabled: StateFlow<Boolean> = preferencesRepository.isNotificationsEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val morningTime: StateFlow<String> = preferencesRepository.morningTime
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "06:00")

    val eveningTime: StateFlow<String> = preferencesRepository.eveningTime
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "17:30")

    val sleepTime: StateFlow<String> = preferencesRepository.sleepTime
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "22:00")

    fun setThemeMode(mode: String) {
        viewModelScope.launch { preferencesRepository.setThemeMode(mode) }
    }

    fun setThemePalette(palette: String) {
        viewModelScope.launch { preferencesRepository.setThemePalette(palette) }
    }

    fun setGlowingEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setGlowingEnabled(enabled) }
    }

    fun setFontSizeScale(scale: Float) {
        viewModelScope.launch { preferencesRepository.setFontSizeScale(scale) }
    }

    fun setVibrationEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setVibrationEnabled(enabled) }
    }

    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setSoundEnabled(enabled) }
    }

    fun setNotificationSoundEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setNotificationSoundEnabled(enabled) }
    }

    fun setNotificationSoundMode(mode: SoundSelectionMode) {
        viewModelScope.launch { preferencesRepository.setNotificationSoundMode(mode) }
    }

    fun setAvoidImmediateToneRepeat(avoid: Boolean) {
        viewModelScope.launch { preferencesRepository.setAvoidImmediateToneRepeat(avoid) }
    }

    fun setNotificationTone(tone: DhikrNotificationTone) {
        viewModelScope.launch { preferencesRepository.setNotificationTone(tone) }
    }

    fun resetNotificationSoundDefaults() {
        viewModelScope.launch { preferencesRepository.resetNotificationSoundDefaults() }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setNotificationsEnabled(enabled) }
    }

    class Factory(
        private val preferencesRepository: PreferencesRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SettingsViewModel(preferencesRepository) as T
        }
    }
}
