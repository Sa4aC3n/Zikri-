package com.example.presentation.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.repository.DhikrRepository
import com.example.data.repository.PreferencesRepository
import com.example.domain.model.Authenticity
import com.example.domain.model.DhikrItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DhikrListUiState(
    val categoryId: String,
    val categoryTitle: String,
    val items: List<DhikrItem> = emptyList(),
    val filteredItems: List<DhikrItem> = emptyList(),
    val selectedFilter: String = "ALL", // "ALL", "SAHIH", "QURAN", "GENERAL", "FAVORITES"
    val isLoading: Boolean = true
)

class DhikrListViewModel(
    private val dhikrRepository: DhikrRepository,
    private val preferencesRepository: PreferencesRepository,
    private val categoryId: String,
    private val categoryTitle: String
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        DhikrListUiState(categoryId = categoryId, categoryTitle = categoryTitle)
    )
    val uiState: StateFlow<DhikrListUiState> = _uiState.asStateFlow()

    val fontScale = preferencesRepository.fontSizeScale
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 1.0f
        )

    init {
        loadCategoryItems()
    }

    private fun loadCategoryItems() {
        viewModelScope.launch {
            dhikrRepository.getDhikrByCategory(categoryId).collect { list ->
                _uiState.value = _uiState.value.copy(
                    items = list,
                    filteredItems = filterList(list, _uiState.value.selectedFilter),
                    isLoading = false
                )
            }
        }
    }

    fun setFilter(filter: String) {
        _uiState.value = _uiState.value.copy(
            selectedFilter = filter,
            filteredItems = filterList(_uiState.value.items, filter)
        )
    }

    private fun filterList(list: List<DhikrItem>, filter: String): List<DhikrItem> {
        return when (filter) {
            "SAHIH" -> list.filter { it.authenticity == Authenticity.SAHIH }
            "QURAN" -> list.filter { it.authenticity == Authenticity.QURANIC || it.sourceType.name == "QURAN" }
            "GENERAL" -> list.filter { it.authenticity == Authenticity.MUTHAR || it.authenticity == Authenticity.GENERAL }
            "FAVORITES" -> list.filter { it.isFavorite }
            else -> list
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
        private val preferencesRepository: PreferencesRepository,
        private val categoryId: String,
        private val categoryTitle: String
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return DhikrListViewModel(dhikrRepository, preferencesRepository, categoryId, categoryTitle) as T
        }
    }
}
