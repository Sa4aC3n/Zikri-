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

    private var hasInitializedIndex = false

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
            val resolvedCategoryId = when {
                !categoryId.isNullOrBlank() -> categoryId
                initialDhikrId != null -> dhikrRepository.getDhikrOnce(initialDhikrId)?.categoryId
                else -> null
            }

            if (!resolvedCategoryId.isNullOrBlank()) {
                dhikrRepository.getDhikrByCategory(resolvedCategoryId).collect { list ->
                    if (list.isNotEmpty()) {
                        updateListPreservingIndex(list)
                    } else if (initialDhikrId != null) {
                        val fallback = dhikrRepository.getDhikrOnce(initialDhikrId)
                        if (fallback != null) {
                            updateListPreservingIndex(listOf(fallback))
                        }
                    } else {
                        _uiState.value = _uiState.value.copy(items = emptyList(), isLoading = false)
                    }
                }
            } else if (initialDhikrId != null) {
                dhikrRepository.getDhikrById(initialDhikrId).collect { item ->
                    if (item != null) {
                        updateListPreservingIndex(listOf(item))
                    } else {
                        _uiState.value = _uiState.value.copy(items = emptyList(), isLoading = false)
                    }
                }
            } else {
                dhikrRepository.getAllVerifiedDhikr().collect { list ->
                    updateListPreservingIndex(list)
                }
            }
        }
    }

    private fun updateListPreservingIndex(list: List<DhikrItem>) {
        if (list.isEmpty()) {
            _uiState.value = _uiState.value.copy(
                items = emptyList(),
                currentIndex = 0,
                isLoading = false
            )
            return
        }

        val currentState = _uiState.value
        val resolvedIndex = if (!hasInitializedIndex) {
            hasInitializedIndex = true
            if (initialDhikrId != null) {
                list.indexOfFirst { it.id == initialDhikrId }.coerceAtLeast(0)
            } else {
                0
            }
        } else {
            val activeItemId = currentState.items.getOrNull(currentState.currentIndex)?.id
            val matchedIndex = if (activeItemId != null) {
                list.indexOfFirst { it.id == activeItemId }
            } else {
                -1
            }
            if (matchedIndex >= 0) {
                matchedIndex
            } else {
                currentState.currentIndex.coerceIn(0, list.lastIndex)
            }
        }

        _uiState.value = currentState.copy(
            items = list,
            currentIndex = resolvedIndex,
            isLoading = false
        )
    }

    fun onIndexChanged(newIndex: Int) {
        val currentState = _uiState.value
        if (newIndex in currentState.items.indices && newIndex != currentState.currentIndex) {
            _uiState.value = currentState.copy(
                currentIndex = newIndex,
                showCelebration = false
            )
        }
    }

    fun incrementCounter() {
        val currentItem = _uiState.value.items.getOrNull(_uiState.value.currentIndex) ?: return
        incrementCounterFor(currentItem.id)
    }

    fun incrementCounterFor(dhikrId: Long) {
        val item = _uiState.value.items.firstOrNull { it.id == dhikrId } ?: return
        val targetRepeat = item.repeatCount.coerceAtLeast(1)
        val newCompleted = item.completedTodayCount + 1
        viewModelScope.launch {
            dhikrRepository.incrementCounter(item.id, targetRepeat)
            if (newCompleted == targetRepeat) {
                _uiState.value = _uiState.value.copy(showCelebration = true)
            }
        }
    }

    fun resetCounter() {
        val currentItem = _uiState.value.items.getOrNull(_uiState.value.currentIndex) ?: return
        resetCounterFor(currentItem.id)
    }

    fun resetCounterFor(dhikrId: Long) {
        viewModelScope.launch {
            dhikrRepository.resetCounter(dhikrId)
            _uiState.value = _uiState.value.copy(showCelebration = false)
        }
    }

    fun toggleFavorite() {
        val currentItem = _uiState.value.items.getOrNull(_uiState.value.currentIndex) ?: return
        toggleFavoriteFor(currentItem.id)
    }

    fun toggleFavoriteFor(dhikrId: Long) {
        val item = _uiState.value.items.firstOrNull { it.id == dhikrId } ?: return
        viewModelScope.launch {
            dhikrRepository.toggleFavorite(item.id, !item.isFavorite)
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
