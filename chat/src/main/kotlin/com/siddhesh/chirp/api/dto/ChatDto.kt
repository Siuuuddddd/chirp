package com.siddhesh.chirp.api.dto

import com.fasterxml.jackson.annotation.JsonProperty
import com.siddhesh.chirp.domain.type.ChatId
import java.time.Instant

data class ChatDto(
    @JsonProperty("id")
    val id: ChatId,
    @JsonProperty("participants")
    val participants: List<ChatParticipantDto>,
    @JsonProperty("last_activity_at")
    val lastActivityAt: Instant,
    @JsonProperty("last_message")
    val lastMessage: ChatMessageDto?,
    @JsonProperty("creator")
    val creator: ChatParticipantDto,
)
