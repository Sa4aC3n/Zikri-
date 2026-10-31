package com.example.presentation.detail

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

data class DhikrDetailUiState(
    val items: List<DhikrItem> = emptyList(),
    val currentIndex: Int = 0,
    val isLoading: Boolean = true,
    val categoryTitle: String = "الأذكار",
    val showCelebration: Boolean = false
)

class DhikrDetailViewModel(
    private val dhikrRepository: DhikrRepository,
    private val preferencesRepository: PreferencesRepository,
    private val categoryId: String?,
    private val initialDhikrId: Long?
) : ViewModel() {

    private val _uiState = MutableStateFlow(DhikrDetailUiState())
    val uiState: StateFlow<DhikrDetailUiState> = _uiState.asStateFlow()

    val fontScale = preferencesRepository.fontSizeScale
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 1.0f
        )

    val isVibrationEnabled = preferencesRepository.isVibrationEnabled
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = true
        )

    val isSoundEnabled = preferencesRepository.isSoundEnabled
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = false
        )

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            if (categoryId != null && categoryId.isNotBlank()) {
                dhikrRepository.getDhikrByCategory(categoryId).collect { list ->
                    val startIndex = if (initialDhikrId != null) {
                        list.indexOfFirst { it.id == initialDhikrId }.coerceAtLeast(0)
                    } else 0

                    _uiState.value = _uiState.value.copy(
                        items = list,
                        currentIndex = startIndex,
                        isLoading = false
                    )
                }
            } else if (initialDhikrId != null) {
                dhikrRepository.getDhikrById(initialDhikrId).collect { item ->
                    if (item != null) {
                        _uiState.value = _uiState.value.copy(
                            items = listOf(item),
                            currentIndex = 0,
                            isLoading = false
                        )
                    }
                }
            } else {
                dhikrRepository.getAllVerifiedDhikr().collect { list ->
                    _uiState.value = _uiState.value.copy(
                        items = list,
                        currentIndex = 0,
                        isLoading = false
                    )
                }
            }
        }
    }

    fun onIndexChanged(newIndex: Int) {
        if (newIndex in _uiState.value.items.indices) {
            _uiState.value = _uiState.value.copy(
                currentIndex = newIndex,
                showCelebration = false
            )
        }
    }

    fun incrementCounter() {
        val currentItems = _uiState.value.items
        val index = _uiState.value.currentIndex
        if (index in currentItems.indices) {
            val item = currentItems[index]
            val newCompleted = item.completedTodayCount + 1
            viewModelScope.launch {
                dhikrRepository.incrementCounter(item.id, item.repeatCount)
                if (newCompleted == item.repeatCount) {
                    _uiState.value = _uiState.value.copy(showCelebration = true)
                }
            }
        }
    }

    fun resetCounter() {
        val currentItems = _uiState.value.items
        val index = _uiState.value.currentIndex
        if (index in currentItems.indices) {
            val item = currentItems[index]
            viewModelScope.launch {
                dhikrRepository.resetCounter(item.id)
                _uiState.value = _uiState.value.copy(showCelebration = false)
            }
        }
    }

    fun toggleFavorite() {
        val currentItems = _uiState.value.items
        val index = _uiState.value.currentIndex
        if (index in currentItems.indices) {
            val item = currentItems[index]
            viewModelScope.launch {
                dhikrRepository.toggleFavorite(item.id, !item.isFavorite)
            }
        }
    }

    fun setFontSizeScale(scale: Float) {
        viewModelScope.launch {
            preferencesRepository.setFontSizeScale(scale)
        }
    }

    fun dismissCelebration() {
        _uiState.value = _uiState.value.copy(showCelebration = false)
    }

    class Factory(
        private val dhikrRepository: DhikrRepository,
        private val preferencesRepository: PreferencesRepository,
        private val categoryId: String?,
        private val initialDhikrId: Long?
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return DhikrDetailViewModel(dhikrRepository, preferencesRepository, categoryId, initialDhikrId) as T
        }
    }
}
