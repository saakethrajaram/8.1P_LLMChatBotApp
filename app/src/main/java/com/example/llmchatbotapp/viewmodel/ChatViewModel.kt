package com.example.llmchatbotapp.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.llmchatbotapp.api.ChatRequest
import com.example.llmchatbotapp.api.ChatResponse
import com.example.llmchatbotapp.api.LLMService
import com.example.llmchatbotapp.api.Message
import com.example.llmchatbotapp.data.ChatDatabase
import com.example.llmchatbotapp.data.ChatMessage
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class ChatViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = ChatDatabase.getDatabase(application).chatDao()
    private val _username = MutableStateFlow("")

    @OptIn(ExperimentalCoroutinesApi::class)
    val messages = _username.flatMapLatest { name ->
        if (name.isEmpty()) flowOf(emptyList())
        else dao.getMessagesForUser(name)
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.groq.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val service = retrofit.create(LLMService::class.java)

    private val apiKey = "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"

    fun setUsername(name: String) {
        _username.value = name
    }

    fun sendMessage(userMessage: String) {
        val currentUsername = _username.value
        if (currentUsername.isEmpty()) return

        viewModelScope.launch {
            val userChat = ChatMessage(
                username = currentUsername,
                message = userMessage,
                isUser = true,
                timestamp = System.currentTimeMillis()
            )

            dao.insertMessage(userChat)

            try {
                // Fetch recent history for context (e.g., last 10 messages)
                val history = messages.value.takeLast(10).map {
                    Message(
                        role = if (it.isUser) "user" else "assistant",
                        content = it.message
                    )
                }

                val apiMessages = mutableListOf(
                    Message("system", "You are a helpful chatbot assistant.")
                )
                apiMessages.addAll(history)
                // Note: userChat is already in 'messages.value' because of the Flow, 
                // but flatMapLatest might be slightly delayed. 
                // Actually, 'messages' is a StateFlow, it should be up to date.
                // However, to be safe and ensure the *current* message is always last:
                if (history.lastOrNull()?.content != userMessage) {
                    apiMessages.add(Message("user", userMessage))
                }

                val response: ChatResponse = service.sendMessage(
                    authorization = "Bearer $apiKey",
                    request = ChatRequest(
                        messages = apiMessages
                    )
                )

                val botReply = response.choices.firstOrNull()?.message?.content
                    ?: "Sorry, I could not generate a response."

                dao.insertMessage(
                    ChatMessage(
                        username = currentUsername,
                        message = botReply,
                        isUser = false,
                        timestamp = System.currentTimeMillis()
                    )
                )

            } catch (e: Exception) {
                dao.insertMessage(
                    ChatMessage(
                        username = currentUsername,
                        message = "API error: ${e.message}",
                        isUser = false,
                        timestamp = System.currentTimeMillis()
                    )
                )
            }
        }
    }

    fun clearChat() {
        val currentUsername = _username.value
        if (currentUsername.isNotEmpty()) {
            viewModelScope.launch {
                dao.clearChatForUser(currentUsername)
            }
        }
    }
}
