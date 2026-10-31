package com.example.presentation.ai

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.repository.AiAssistantRepository
import com.example.data.repository.AiMessage
import com.example.data.repository.DhikrRepository
import com.example.domain.model.DhikrItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AiAssistantUiState(
    val messages: List<AiMessage> = emptyList(),
    val inputText: String = "",
    val isLoading: Boolean = false
)

class AiAssistantViewModel(
    private val aiAssistantRepository: AiAssistantRepository,
    private val dhikrRepository: DhikrRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AiAssistantUiState())
    val uiState: StateFlow<AiAssistantUiState> = _uiState.asStateFlow()

    init {
        // Welcome message
        _uiState.value = _uiState.value.copy(
            messages = listOf(
                AiMessage(
                    id = "welcome",
                    text = "السلام عليكم ورحمة الله وبركاته 🌿\n\nأنا «رفيق الذكر»، مساعدك الذكي الموثوق للأذكار والأدعية.\n\nيمكنك سؤالي عن أي ذكر أو دعاء لأي مناسبة أو حال، وسأجيبك حصرًا من الأحاديث النبوية الصحيحة والآيات القرآنية الموثقة بالسند، دون أي اختلاق أو تخمين.",
                    isUser = false
                )
            )
        )
    }

    fun onInputTextChanged(text: String) {
        _uiState.value = _uiState.value.copy(inputText = text)
    }

    fun sendMessage(query: String? = null) {
        val textToSend = query ?: _uiState.value.inputText.trim()
        if (textToSend.isBlank() || _uiState.value.isLoading) return

        val userMessage = AiMessage(
            id = System.currentTimeMillis().toString(),
            text = textToSend,
            isUser = true
        )

        _uiState.value = _uiState.value.copy(
            messages = _uiState.value.messages + userMessage,
            inputText = "",
            isLoading = true
        )

        viewModelScope.launch {
            val response = aiAssistantRepository.askAssistant(textToSend)
            _uiState.value = _uiState.value.copy(
                messages = _uiState.value.messages + response,
                isLoading = false
            )
        }
    }

    fun toggleFavorite(item: DhikrItem) {
        viewModelScope.launch {
            dhikrRepository.toggleFavorite(item.id, !item.isFavorite)
        }
    }

    class Factory(
        private val aiAssistantRepository: AiAssistantRepository,
        private val dhikrRepository: DhikrRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AiAssistantViewModel(aiAssistantRepository, dhikrRepository) as T
        }
    }
}
