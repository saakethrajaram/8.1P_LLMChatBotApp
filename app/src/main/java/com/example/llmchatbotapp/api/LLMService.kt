package com.example.llmchatbotapp.api

import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

interface LLMService {

    @POST("openai/v1/chat/completions")
    suspend fun sendMessage(
        @Header("Authorization") authorization: String,
        @Body request: ChatRequest
    ): ChatResponse
}