package com.example.llmchatbotapp.api

data class ChatRequest(
    val model: String = "llama-3.1-8b-instant",
    val messages: List<Message>
)

data class Message(
    val role: String,
    val content: String
)