package com.example.appwithfirebase

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.ktx.database
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class MessageViewModel : ViewModel() {
    private val database = Firebase.database
    private val messagesRef = database.getReference("messages")

    private val _currentMessage = MutableStateFlow("")
    val currentMessage: StateFlow<String> = _currentMessage

    private val _savedMessage = MutableStateFlow("")
    val savedMessage: StateFlow<String> = _savedMessage

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    fun updateMessage(message: String) {
        _currentMessage.value = message
    }

    private val _errorMessage = MutableStateFlow("")
    val errorMessage: StateFlow<String> = _errorMessage

    fun saveMessage() {
        val message = _currentMessage.value.trim()
        if (message.isNotEmpty()) {
            _isLoading.value = true
            _errorMessage.value = ""
            viewModelScope.launch {
                try {
                    val messageData = mapOf(
                        "text" to message,
                        "timestamp" to System.currentTimeMillis()
                    )
                    messagesRef.push().setValue(messageData)
                        .addOnSuccessListener {
                            _currentMessage.value = ""
                        }
                        .addOnFailureListener { exception ->
                            _errorMessage.value = "Ошибка сохранения: ${exception.message}"
                        }
                } catch (e: Exception) {
                    _errorMessage.value = "Ошибка: ${e.message}"
                } finally {
                    _isLoading.value = false
                }
            }
        }
    }

    fun loadLastMessage() {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                // Получаем последнее сообщение из Firebase
                messagesRef.limitToLast(1).addListenerForSingleValueEvent(
                    object : ValueEventListener {
                        override fun onDataChange(snapshot: DataSnapshot) {
                            if (snapshot.exists()) {
                                val lastMessage = snapshot.children.firstOrNull()
                                val text = lastMessage?.child("text")?.getValue(String::class.java)
                                _savedMessage.value = text ?: "Сообщений нет"
                            } else {
                                _savedMessage.value = "Сообщений нет"
                            }
                            _isLoading.value = false
                        }

                        override fun onCancelled(error: DatabaseError) {
                            _savedMessage.value = "Ошибка загрузки: ${error.message}"
                            _isLoading.value = false
                        }
                    }
                )
            } catch (e: Exception) {
                _savedMessage.value = "Ошибка: ${e.message}"
                _isLoading.value = false
            }
        }
    }
}