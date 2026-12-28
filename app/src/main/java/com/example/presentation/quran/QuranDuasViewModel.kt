package com.example.presentation.quran

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.repository.DhikrRepository
import com.example.data.repository.PreferencesRepository
import com.example.domain.model.DhikrItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class QuranDuasUiState(
    val duas: List<DhikrItem> = emptyList(),
    val isLoading: Boolean = true
)

class QuranDuasViewModel(
    private val dhikrRepository: DhikrRepository,
    private val preferencesRepository: PreferencesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(QuranDuasUiState())
    val uiState: StateFlow<QuranDuasUiState> = _uiState.asStateFlow()

    val fontScale = preferencesRepository.fontSizeScale
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 1.0f
        )

    init {
        loadDuas()
    }

    private fun loadDuas() {
        viewModelScope.launch {
            dhikrRepository.getQuranDuas().collect { list ->
                _uiState.value = _uiState.value.copy(
                    duas = list,
                    isLoading = false
                )
            }
        }
    }

    fun toggleFavorite(item: DhikrItem) {
        viewModelScope.launch {
            dhikrRepository.toggleFavorite(item.id, !item.isFavorite)
        }
    }

    fun incrementCounter(item: DhikrItem) {
        viewModelScope.launch {
            dhikrRepository.incrementCounter(item.id, item.repeatCount.coerceAtLeast(1))
        }
    }

    class Factory(
        private val dhikrRepository: DhikrRepository,
        private val preferencesRepository: PreferencesRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return QuranDuasViewModel(dhikrRepository, preferencesRepository) as T
        }
    }
}
