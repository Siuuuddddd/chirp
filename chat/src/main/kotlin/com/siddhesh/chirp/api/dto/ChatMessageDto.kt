package com.siddhesh.chirp.api.dto

import com.fasterxml.jackson.annotation.JsonProperty
import com.siddhesh.chirp.domain.type.ChatId
import com.siddhesh.chirp.domain.type.ChatMessageId
import com.siddhesh.chirp.domain.type.UserId
import java.time.Instant

data class ChatMessageDto(
    @JsonProperty("id")
    val id: ChatMessageId,
    @JsonProperty("chat_id")
    val chatId: ChatId,
    @JsonProperty("content")
    val content: String,
    @JsonProperty("created_at")
    val createdAt: Instant,
    @JsonProperty("sender_id")
    val senderId: UserId,
)
