package com.example.ui.saarthi

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.data.network.Content
import com.example.data.network.GenerateContentRequest
import com.example.data.network.Part
import com.example.data.network.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ChatMessage(val text: String, val isUser: Boolean)

class SaarthiViewModel : ViewModel() {
    private val _messages = MutableStateFlow<List<ChatMessage>>(
        listOf(ChatMessage("Namaste! Main Saarthi hoon. Aap apne liye kya jaanna chahte hain?", false))
    )
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    fun sendMessage(userText: String, userContext: String) {
        val newMessage = ChatMessage(userText, true)
        _messages.value = _messages.value + newMessage
        _isLoading.value = true

        viewModelScope.launch {
            try {
                val prompt = "User Profile: $userContext\nUser Ask: $userText\nProvide a helpful, actionable response."
                val request = GenerateContentRequest(
                    contents = listOf(Content(parts = listOf(Part(text = prompt)))),
                    systemInstruction = Content(parts = listOf(Part(text = "You are Saarthi, an AI assistant for rural Indian citizens. Be brief, actionable, and use simple language. Mix Hindi and English (Hinglish) if helpful.")))
                )
                val response = RetrofitClient.service.generateContent(BuildConfig.GEMINI_API_KEY, request)
                val botText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: "Sorry, I couldn't understand."
                
                _messages.value = _messages.value + ChatMessage(botText, false)
            } catch (e: Exception) {
                _messages.value = _messages.value + ChatMessage("Error connecting to Saarthi.", false)
            } finally {
                _isLoading.value = false
            }
        }
    }
}
