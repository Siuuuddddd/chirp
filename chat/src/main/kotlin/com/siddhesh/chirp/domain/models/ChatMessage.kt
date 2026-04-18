package com.siddhesh.chirp.domain.models

import com.siddhesh.chirp.domain.type.ChatId
import com.siddhesh.chirp.domain.type.ChatMessageId
import java.time.Instant

data class ChatMessage(
    val id: ChatMessageId,
    val chatId: ChatId,
    val sender: ChatParticipant,
    val content: String,
    val createdAt: Instant,
)
