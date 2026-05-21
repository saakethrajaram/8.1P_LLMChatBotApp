package com.example.llmchatbotapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.llmchatbotapp.ui.ChatScreen
import com.example.llmchatbotapp.ui.LoginScreen
import com.example.llmchatbotapp.ui.theme.LLMChatbotAppTheme
import com.example.llmchatbotapp.viewmodel.ChatViewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            LLMChatbotAppTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    var loggedIn by remember { mutableStateOf(false) }
                    var username by remember { mutableStateOf("") }

                    val chatViewModel: ChatViewModel = viewModel()

                    if (!loggedIn) {
                        LoginScreen { enteredName ->
                            username = enteredName
                            chatViewModel.setUsername(enteredName)
                            loggedIn = true
                        }
                    } else {
                        ChatScreen(
                            username = username,
                            viewModel = chatViewModel
                        )
                    }
                }
            }
        }
    }
}
