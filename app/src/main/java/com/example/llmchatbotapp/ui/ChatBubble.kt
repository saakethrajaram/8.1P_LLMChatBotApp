package com.example.llmchatbotapp.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.llmchatbotapp.data.ChatMessage
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ChatBubble(message: ChatMessage) {

    val alignment = if (message.isUser) Alignment.End else Alignment.Start

    val bubbleColor = if (message.isUser)
        androidx.compose.ui.graphics.Color(0xFFDCF8C6)
    else
        androidx.compose.ui.graphics.Color(0xFFEFEFEF)

    val time = SimpleDateFormat("hh:mm a", Locale.getDefault())
        .format(Date(message.timestamp))

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = alignment
    ) {
        Column(
            modifier = Modifier
                .padding(8.dp)
                .background(bubbleColor, RoundedCornerShape(16.dp))
                .padding(12.dp)
                .widthIn(max = 280.dp)
        ) {
            Text(text = message.message)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = time)
        }
    }
}
