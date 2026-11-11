package com.example.presentation.sebha

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.repository.DhikrRepository
import com.example.data.repository.PreferencesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SebhaUiState(
    val currentDhikrText: String = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ",
    val sessionCount: Int = 0,
    val targetCount: Int = 33, // 33, 100, 1000, or 0 (free/open)
    val lapCount: Int = 0,
    val totalSessionCount: Int = 0,
    val showCelebration: Boolean = false,
    val presets: List<String> = listOf(
        "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ",
        "الْحَمْدُ لِلَّهِ",
        "لَا إِلَهَ إِلَّا اللَّهُ",
        "اللَّهُ أَكْبَرُ",
        "أَسْتَغْفِرُ اللَّهَ وَأَتُوبُ إِلَيْهِ",
        "اللَّهُمَّ صَلِّ وَسَلِّمْ عَلَى نَبِيِّنَا مُحَمَّدٍ",
        "لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ",
        "سُبْحَانَ اللَّهِ الْعَظِيمِ وَبِحَمْدِهِ",
        "تَسْبِيحٌ حُرٌّ (مَفْتُوحٌ)"
    )
)

class DigitalSebhaViewModel(
    private val dhikrRepository: DhikrRepository,
    private val preferencesRepository: PreferencesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SebhaUiState())
    val uiState: StateFlow<SebhaUiState> = _uiState.asStateFlow()

    val isVibrationEnabled: StateFlow<Boolean> = preferencesRepository.isVibrationEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    fun onBeadTap(onTargetReached: () -> Unit = {}) {
        _uiState.update { current ->
            val newTotal = current.totalSessionCount + 1
            val newCount = current.sessionCount + 1

            if (current.targetCount > 0 && newCount >= current.targetCount) {
                onTargetReached()
                current.copy(
                    sessionCount = 0,
                    lapCount = current.lapCount + 1,
                    totalSessionCount = newTotal,
                    showCelebration = true
                )
            } else {
                current.copy(
                    sessionCount = newCount,
                    totalSessionCount = newTotal,
                    showCelebration = false
                )
            }
        }

        // Persist real count directly to Room DB so it updates user stats and streak
        viewModelScope.launch {
            dhikrRepository.recordGeneralTasbih(1)
        }
    }

    fun setTarget(target: Int) {
        _uiState.update { it.copy(targetCount = target, sessionCount = 0, showCelebration = false) }
    }

    fun selectPreset(dhikr: String) {
        _uiState.update { it.copy(currentDhikrText = dhikr, sessionCount = 0, showCelebration = false) }
    }

    fun resetSession() {
        _uiState.update { it.copy(sessionCount = 0, showCelebration = false) }
    }

    fun resetAll() {
        _uiState.update { it.copy(sessionCount = 0, lapCount = 0, totalSessionCount = 0, showCelebration = false) }
    }

    fun dismissCelebration() {
        _uiState.update { it.copy(showCelebration = false) }
    }

    class Factory(
        private val dhikrRepository: DhikrRepository,
        private val preferencesRepository: PreferencesRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return DigitalSebhaViewModel(dhikrRepository, preferencesRepository) as T
        }
    }
}
