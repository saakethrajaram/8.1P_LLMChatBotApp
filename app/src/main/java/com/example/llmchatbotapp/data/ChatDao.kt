package com.example.llmchatbotapp.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ChatDao {

    @Insert
    suspend fun insertMessage(message: ChatMessage)

    @Query("SELECT * FROM chat_messages WHERE username = :username ORDER BY timestamp ASC")
    fun getMessagesForUser(username: String): Flow<List<ChatMessage>>

    @Query("DELETE FROM chat_messages WHERE username = :username")
    suspend fun clearChatForUser(username: String)
}
