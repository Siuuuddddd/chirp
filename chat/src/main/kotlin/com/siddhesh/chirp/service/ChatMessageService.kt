package com.siddhesh.chirp.service

import com.siddhesh.chirp.api.dto.ChatMessageDto
import com.siddhesh.chirp.api.mappers.toChatMessageDto
import com.siddhesh.chirp.domain.event.MessageDeletedEvent
import com.siddhesh.chirp.domain.events.chat.ChatEvent
import com.siddhesh.chirp.domain.exception.ChatNotFoundException
import com.siddhesh.chirp.domain.exception.ChatParticipantNotFoundException
import com.siddhesh.chirp.domain.exception.ForbiddenException
import com.siddhesh.chirp.domain.exception.MessageNotFoundException
import com.siddhesh.chirp.domain.models.ChatMessage
import com.siddhesh.chirp.domain.type.ChatId
import com.siddhesh.chirp.domain.type.ChatMessageId
import com.siddhesh.chirp.domain.type.UserId
import com.siddhesh.chirp.infra.database.entities.ChatMessageEntity
import com.siddhesh.chirp.infra.mappers.toChatMessage
import com.siddhesh.chirp.infra.message_queue.EventPublisher
import com.siddhesh.chirp.infra.repositories.ChatMessageRepository
import com.siddhesh.chirp.infra.repositories.ChatParticipantRepository
import com.siddhesh.chirp.infra.repositories.ChatRepository
import jakarta.transaction.Transactional
import org.springframework.cache.annotation.CacheEvict
import org.springframework.context.ApplicationEventPublisher
import org.springframework.data.domain.PageRequest
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import java.time.Instant

@Service
class ChatMessageService(
    private val chatRepository: ChatRepository,
    private val chatMessageRepository: ChatMessageRepository,
    private val chatParticipantRepository: ChatParticipantRepository,
    private val applicationEventPublisher: ApplicationEventPublisher,
    private val eventPublisher: EventPublisher
) {


    @Transactional
    @CacheEvict(
        value = ["messages"],
        key = "#chatId"
    )
    fun sendMessage(
        chatId: ChatId,
        senderId: UserId,
        content: String,
        messageId: ChatMessageId? = null
    ): ChatMessage {

        val chat = chatRepository.findChatById(chatId, senderId)
            ?: throw ChatNotFoundException()

        val sender = chatParticipantRepository.findByIdOrNull(senderId)
            ?: throw ChatParticipantNotFoundException(senderId)

        val savedMessage = chatMessageRepository.saveAndFlush(
            ChatMessageEntity(
                id = messageId,
                content = content.trim(),
                chatId = chatId,
                chat = chat,
                sender = sender
            )
        )
        eventPublisher.publish(
            event = ChatEvent.NewMessage(
                senderId = sender.userId,
                senderUsername = sender.username,
                recipientIds = chat.participants.map { it.userId }.toSet(),
                chatId = chatId,
                message = savedMessage.content

            )
        )
        return savedMessage.toChatMessage()
    }

    @Transactional
    fun deleteMessage(
        messageId: ChatMessageId,
        requestUserId: UserId
    ){
        val message = chatMessageRepository.findByIdOrNull(messageId)
            ?: throw ChatNotFoundException()

        if (message.sender.userId != requestUserId) {
            throw ForbiddenException()
        }

        chatMessageRepository.delete(message)

        applicationEventPublisher.publishEvent(
            MessageDeletedEvent(
                messageId = messageId,
                chatId = message.chatId
            )
        )
        evictMessagesCache(message.chatId)

    }

    @CacheEvict(
        value = ["messages"],
        key = "#chatId"
    )
    fun evictMessagesCache(chatId: ChatId){
//        no op Let spring handle the cache evict
    }
}