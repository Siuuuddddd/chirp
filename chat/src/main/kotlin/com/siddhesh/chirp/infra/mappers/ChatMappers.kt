package com.siddhesh.chirp.infra.mappers

import com.siddhesh.chirp.domain.models.Chat
import com.siddhesh.chirp.domain.models.ChatMessage
import com.siddhesh.chirp.domain.models.ChatParticipant
import com.siddhesh.chirp.infra.database.entities.ChatEntity
import com.siddhesh.chirp.infra.database.entities.ChatMessageEntity
import com.siddhesh.chirp.infra.database.entities.ChatParticipantEntity

fun ChatEntity.toChat(lastMessage: ChatMessage? = null): Chat =
    Chat(
        id = id!!,
        participants =
            participants
                .map {
                    it.toChatParticipant()
                }.toSet(),
        creator = creator!!.toChatParticipant(),
        lastActivityAt = lastMessage?.createdAt ?: createdAt,
        createdAt = createdAt,
        lastMessage = lastMessage,
    )

fun ChatParticipantEntity.toChatParticipant(): ChatParticipant =
    ChatParticipant(
        userId = userId,
        username = username,
        email = email,
        profilePictureUrl = profilePictureUrl,
    )

fun ChatParticipant.toChatParticipantEntity(): ChatParticipantEntity =
    ChatParticipantEntity(
        userId = userId,
        username = username,
        email = email,
        profilePictureUrl = profilePictureUrl,
    )

fun ChatMessageEntity.toChatMessage(): ChatMessage{
    return ChatMessage(
        id = id!!,
        chatId = chatId,
        sender = sender.toChatParticipant(),
        content = content,
        createdAt = createdAt,
    )
}