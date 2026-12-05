package com.example.puffinai.features.full.chat

import java.util.UUID
import kotlin.coroutines.EmptyCoroutineContext.get

enum class ChatRole { USER, ASSISTANT}

data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val role: ChatRole,
    val content: String,
    val timestamp: Long = System.currentTimeMillis(),
) {
    val isFromUser: Boolean get() = role == ChatRole.USER
}