package com.example.nutricoach.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nutricoach.data.remote.BackendRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ChatMessage(
    val text: String,
    val isUser: Boolean,
    val sources: List<String> = emptyList()
)

class ChatbotViewModel(
    private val repository: BackendRepository = BackendRepository()
) : ViewModel() {
    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    fun sendMessage(question: String) {
        val cleanQuestion = question.trim()
        if (cleanQuestion.isBlank()) return

        Log.d("NutriCoachChat", "Sending question: $cleanQuestion")
        _messages.value = _messages.value + ChatMessage(text = cleanQuestion, isUser = true)
        _errorMessage.value = null
        _isLoading.value = true

        viewModelScope.launch {
            try {
                Log.d("NutriCoachChat", "Calling /chat")
                val response = repository.sendChatMessage(cleanQuestion)
                Log.d("NutriCoachChat", "Chat success: ${response.answer.take(50)}")
                _messages.value = _messages.value + ChatMessage(
                    text = response.answer.ifBlank { "Je n'ai pas trouvé de réponse pour le moment." },
                    isUser = false,
                    sources = response.sources
                )
                _errorMessage.value = null
            } catch (exception: Exception) {
                Log.e("NutriCoachChat", "Chat error", exception)
                val message = exception.message ?: exception.localizedMessage ?: "Erreur inconnue"
                _errorMessage.value = message
                _messages.value = _messages.value + ChatMessage(
                    text = "Erreur assistant: $message",
                    isUser = false
                )
            } finally {
                _isLoading.value = false
                Log.d("NutriCoachChat", "Loading finished")
            }
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }
}
