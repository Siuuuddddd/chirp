package com.siddhesh.chirp.domain.events.chat

import com.siddhesh.chirp.domain.events.ChirpEvent
import com.siddhesh.chirp.domain.type.ChatId
import com.siddhesh.chirp.domain.type.UserId
import java.time.Instant
import java.util.UUID

sealed class ChatEvent(
    override val eventId: String = UUID.randomUUID().toString(),
    override val exchange: String = ChatEventsConstants.CHAT_EXCHANGE,
    override val occurredAt: Instant = Instant.now(),
) : ChirpEvent {

    data class NewMessage(
        val senderId: UserId,
        val senderUsername: String,
        val recipientIds: Set<UserId>,
        val chatId: ChatId,
        val message: String,
        override val eventKey: String = ChatEventsConstants.CHAT_NEW_MESSAGE,
    ): ChatEvent(), ChirpEvent


    data class Created(
        val chatId: ChatId,
        val creatorId: UserId,
        val participantIds: Set<UserId>,
        override val eventKey: String = ChatEventsConstants.CHAT_CREATED_KEY,
    ) : ChatEvent(),
        ChirpEvent

    data class ParticipantAdded(
        val chatId: ChatId,
        val addedById: UserId,
        val newParticipantIds: Set<UserId>,
        override val eventKey: String = ChatEventsConstants.CHAT_PARTICIPANT_ADDED_KEY,
    ) : ChatEvent(),
        ChirpEvent

    data class MessageSent(
        val chatId: ChatId,
        val messageId: String,
        val senderId: UserId,
        val senderUsername: String,
        val recipientIds: Set<UserId>,
        val content: String,
        override val eventKey: String = ChatEventsConstants.CHAT_MESSAGE_SENT_KEY,
    ) : ChatEvent(),
        ChirpEvent
}
