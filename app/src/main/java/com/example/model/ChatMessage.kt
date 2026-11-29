package com.example.model

data class ChatMessage(
    val id: String,
    val isFromUser: Boolean,
    val text: String,
    val timestamp: String = "09:41",
    val recommendations: List<Product> = emptyList()
)

