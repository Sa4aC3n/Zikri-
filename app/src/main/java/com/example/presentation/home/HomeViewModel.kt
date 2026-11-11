package com.example.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.PrepopulatedData
import com.example.data.repository.DhikrRepository
import com.example.data.repository.PreferencesRepository
import com.example.domain.model.DhikrCategory
import com.example.domain.model.DhikrItem
import com.example.domain.model.UserStats
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HomeUiState(
    val categories: List<DhikrCategory> = PrepopulatedData.categories,
    val dailyDhikr: DhikrItem? = null,
    val morningCount: Int = 0,
    val eveningCount: Int = 0,
    val totalRecitationsToday: Int = 0,
    val dailyGoalProgress: Float = 0f,
    val searchQuery: String = "",
    val searchResults: List<DhikrItem> = emptyList(),
    val isSearching: Boolean = false
)

class HomeViewModel(
    private val dhikrRepository: DhikrRepository,
    private val preferencesRepository: PreferencesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    val userStats: StateFlow<UserStats> = dhikrRepository.getUserStats()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserStats()
        )

    val fontSizeScale = preferencesRepository.fontSizeScale
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 1.0f
        )

    init {
        loadInitialData()
    }

    private fun loadInitialData() {
        viewModelScope.launch {
            dhikrRepository.getAllVerifiedDhikr().collect { items ->
                val random = items.find { it.title.contains("سبحان الله وبحمده (100 مرة)") } ?: items.firstOrNull()
                val primaryItems = items.filter { it.categoryId in setOf("morning", "evening", "after_prayer", "sleep") }
                val targetList = if (primaryItems.isNotEmpty()) primaryItems else items
                val completedCount = targetList.count { it.completedTodayCount >= it.repeatCount && it.repeatCount > 0 }
                val totalRecitations = items.sumOf { it.completedTodayCount }
                val progress = if (targetList.isNotEmpty()) {
                    (completedCount.toFloat() / targetList.size.toFloat()).coerceIn(0f, 1f)
                } else 0f

                _uiState.value = _uiState.value.copy(
                    dailyDhikr = random,
                    totalRecitationsToday = totalRecitations,
                    dailyGoalProgress = progress
                )
            }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.value = _uiState.value.copy(
            searchQuery = query,
            isSearching = query.isNotBlank()
        )
        if (query.isNotBlank()) {
            viewModelScope.launch {
                dhikrRepository.searchDhikr(query).collect { results ->
                    _uiState.value = _uiState.value.copy(searchResults = results)
                }
            }
        } else {
            _uiState.value = _uiState.value.copy(searchResults = emptyList())
        }
    }

    fun toggleFavorite(item: DhikrItem) {
        viewModelScope.launch {
            dhikrRepository.toggleFavorite(item.id, !item.isFavorite)
        }
    }

    fun incrementCounter(item: DhikrItem) {
        viewModelScope.launch {
            dhikrRepository.incrementCounter(item.id, item.repeatCount)
        }
    }

    class Factory(
        private val dhikrRepository: DhikrRepository,
        private val preferencesRepository: PreferencesRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return HomeViewModel(dhikrRepository, preferencesRepository) as T
        }
    }
}
