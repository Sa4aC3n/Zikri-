package com.example.islamiccontent.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.islamiccontent.data.IslamicLibraryRepository
import com.example.islamiccontent.domain.IslamicLibraryItem
import com.example.islamiccontent.domain.LibraryCategory
import com.example.islamiccontent.domain.LibraryContentType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class IslamicLibraryUiState(
    val allApprovedCount: Int = 0,
    val filteredItems: List<IslamicLibraryItem> = emptyList(),
    val selectedType: LibraryContentType? = null,
    val selectedCategory: LibraryCategory? = null,
    val bookmarkedOnly: Boolean = false,
    val searchQuery: String = "",
    val isLoading: Boolean = true
)

class IslamicLibraryViewModel(
    private val repository: IslamicLibraryRepository
) : ViewModel() {

    private val _selectedType = MutableStateFlow<LibraryContentType?>(null)
    private val _selectedCategory = MutableStateFlow<LibraryCategory?>(null)
    private val _bookmarkedOnly = MutableStateFlow(false)
    private val _searchQuery = MutableStateFlow("")

    val uiState: StateFlow<IslamicLibraryUiState> = combine(
        repository.approvedItemsFlow,
        _selectedType,
        _selectedCategory,
        _bookmarkedOnly,
        _searchQuery
    ) { items, typeFilter, catFilter, bookmarkedOnly, query ->
        val trimmedQuery = query.trim()
        val filtered = items.filter { item ->
            val matchType = typeFilter == null || item.contentType == typeFilter
            val matchCat = catFilter == null || item.category == catFilter
            val matchBookmark = !bookmarkedOnly || item.isBookmarked
            val matchQuery = trimmedQuery.isEmpty() ||
                item.titleAr.contains(trimmedQuery, ignoreCase = true) ||
                item.fullTextAr.contains(trimmedQuery, ignoreCase = true) ||
                item.sourceBookAr.contains(trimmedQuery, ignoreCase = true) ||
                (item.narratorAr?.contains(trimmedQuery, ignoreCase = true) == true) ||
                (item.speakerNameAr?.contains(trimmedQuery, ignoreCase = true) == true)
            matchType && matchCat && matchBookmark && matchQuery
        }

        IslamicLibraryUiState(
            allApprovedCount = items.size,
            filteredItems = filtered,
            selectedType = typeFilter,
            selectedCategory = catFilter,
            bookmarkedOnly = bookmarkedOnly,
            searchQuery = query,
            isLoading = items.isEmpty()
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = IslamicLibraryUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureCuratedSeeded()
        }
    }

    fun selectType(type: LibraryContentType?) {
        _selectedType.value = type
        if (type != null) {
            _selectedCategory.value = null
        }
    }

    fun selectCategory(category: LibraryCategory?) {
        _selectedCategory.value = if (_selectedCategory.value == category) null else category
    }

    fun toggleBookmarkedOnly() {
        _bookmarkedOnly.value = !_bookmarkedOnly.value
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun toggleBookmark(item: IslamicLibraryItem) {
        viewModelScope.launch {
            repository.toggleBookmark(item.id, !item.isBookmarked)
        }
    }

    fun observeItem(id: String) = repository.observeById(id)

    class Factory(
        private val repository: IslamicLibraryRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return IslamicLibraryViewModel(repository) as T
        }
    }
}
