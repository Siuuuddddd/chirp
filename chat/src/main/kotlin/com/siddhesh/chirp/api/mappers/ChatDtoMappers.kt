package com.siddhesh.chirp.api.mappers

import com.siddhesh.chirp.api.dto.ChatDto
import com.siddhesh.chirp.api.dto.ChatMessageDto
import com.siddhesh.chirp.api.dto.ChatParticipantDto
import com.siddhesh.chirp.domain.models.Chat
import com.siddhesh.chirp.domain.models.ChatMessage
import com.siddhesh.chirp.domain.models.ChatParticipant
import com.siddhesh.chirp.infra.database.entities.ChatEntity
import com.siddhesh.chirp.infra.database.entities.ChatMessageEntity
import com.siddhesh.chirp.infra.database.entities.ChatParticipantEntity

fun Chat.toChatDto(): ChatDto =
    ChatDto(
        id = id,
        participants =
            participants.map {
                it.toChatParticipantDto()
            },
        lastActivityAt = lastActivityAt,
        lastMessage = lastMessage?.toChatMessageDto(),
        creator = creator.toChatParticipantDto(),
    )

fun ChatMessage.toChatMessageDto(): ChatMessageDto =
    ChatMessageDto(
        id = id,
        chatId = chatId,
        content = content,
        createdAt = createdAt,
        senderId = sender.userId,
    )

fun ChatParticipant.toChatParticipantDto(): ChatParticipantDto =
    ChatParticipantDto(
        userId = userId,
        username = username,
        email = email,
        profilePictureUrl = profilePictureUrl,
    )
