package com.example.llmchatbotapp.api

data class ChatResponse(
    val choices: List<Choice>
)

data class Choice(
    val message: Message
)