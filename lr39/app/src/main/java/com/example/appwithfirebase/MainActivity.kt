package com.example.appwithfirebase

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.appwithfirebase.ui.theme.AppWithFirebaseTheme

class MainActivity : ComponentActivity() {
    private val viewModel: MessageViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AppWithFirebaseTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MessageApp(viewModel)
                }
            }
        }
    }
}

@Composable
fun MessageApp(viewModel: MessageViewModel) {
    val currentMessage by viewModel.currentMessage.collectAsState()
    val savedMessage by viewModel.savedMessage.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Заголовок
        Text(
            text = "Firebase Messenger",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Поле ввода сообщения
        Text(
            text = "Введите сообщение:",
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium
        )

        Spacer(modifier = Modifier.height(8.dp))

        BasicTextField(
            value = currentMessage,
            onValueChange = { viewModel.updateMessage(it) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            decorationBox = { innerTextField ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (currentMessage.isEmpty()) {
                        Text(
                            "Напишите что-нибудь...",
                            color = Color.Gray
                        )
                    }
                    innerTextField()
                }
            }
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Кнопка сохранения
        Button(
            onClick = { viewModel.saveMessage() },
            modifier = Modifier.fillMaxWidth(0.8f),
            enabled = currentMessage.isNotEmpty() && !isLoading
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    color = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Text("Сохранить в Firebase")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Кнопка загрузки
        Button(
            onClick = { viewModel.loadLastMessage() },
            modifier = Modifier.fillMaxWidth(0.8f),
            enabled = !isLoading
        ) {
            Text("Загрузить последнее сообщение")
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Отображение сохраненного сообщения
        Text(
            text = "Сохраненное сообщение:",
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium
        )

        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (savedMessage.isNotEmpty()) savedMessage else "Нажмите кнопку загрузки",
                fontSize = 18.sp,
                color = if (savedMessage.isNotEmpty()) MaterialTheme.colorScheme.primary else Color.Gray,
                fontWeight = if (savedMessage.isNotEmpty()) FontWeight.Bold else FontWeight.Normal
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MessageAppPreview() {
    AppWithFirebaseTheme {
        // MessageApp(viewModel = MessageViewModel()) // Для превью
    }
}