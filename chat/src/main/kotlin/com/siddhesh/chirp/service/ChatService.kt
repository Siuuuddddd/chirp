package com.siddhesh.chirp.service

import com.siddhesh.chirp.api.dto.ChatMessageDto
import com.siddhesh.chirp.api.mappers.toChatMessageDto
import com.siddhesh.chirp.domain.event.ChatParticipantJoinedEvent
import com.siddhesh.chirp.domain.event.ChatParticipantLeftEvent
import com.siddhesh.chirp.domain.exception.ChatNotFoundException
import com.siddhesh.chirp.domain.exception.ChatParticipantNotFoundException
import com.siddhesh.chirp.domain.exception.ForbiddenException
import com.siddhesh.chirp.domain.exception.InvalidChatSizeException
import com.siddhesh.chirp.domain.models.Chat
import com.siddhesh.chirp.domain.models.ChatMessage
import com.siddhesh.chirp.domain.type.ChatId
import com.siddhesh.chirp.domain.type.UserId
import com.siddhesh.chirp.infra.database.entities.ChatEntity
import com.siddhesh.chirp.infra.mappers.toChat
import com.siddhesh.chirp.infra.mappers.toChatMessage
import com.siddhesh.chirp.infra.repositories.ChatMessageRepository
import com.siddhesh.chirp.infra.repositories.ChatParticipantRepository
import com.siddhesh.chirp.infra.repositories.ChatRepository
import org.springframework.cache.annotation.Cacheable
import org.springframework.context.ApplicationEventPublisher
import org.springframework.data.domain.PageRequest
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant

@Service
class ChatService(
    private val chatRepository: ChatRepository,
    private val chatParticipantRepository: ChatParticipantRepository,
    private val chatMessageRepository: ChatMessageRepository,
    private val applicationEventPublisher: ApplicationEventPublisher,
) {

    //    a single page of chat which is shown when u open  any chat
    @Cacheable(
        value = ["messages"],
        key = "#chatId",
        condition = "#before == null && #pageSize <= 50",
        sync = true
    )
    fun getChatMessages(
        chatId: ChatId,
        before: Instant?,
        pageSize: Int,
    ): List<ChatMessageDto> {
        return chatMessageRepository
            .findByChatIdBefore(
                chatId = chatId,
                before = before ?: Instant.now(),
                pageable = PageRequest.of(0, pageSize)
            )
            .content
            .reversed()
            .map { it.toChatMessage().toChatMessageDto() }
    }

     fun getChatById(
        chatId: ChatId,
        requestUserId: UserId,
    ): Chat? {
        return chatRepository.findChatById(
            chatId,
            requestUserId
        )?.toChat(lastMessageForChat(chatId))
    }

     fun findChatsByUser(userId: UserId): List<Chat> {
        val chatEntities = chatRepository.findAllByUserId(userId)
        val chatIds = chatEntities.mapNotNull { it.id }
        val latestMessages = chatMessageRepository.findLatestMessagesByChatIds(chatIds.toSet()).associateBy { it.chatId }

        return chatEntities.map{
            it.toChat(
                lastMessage = latestMessages[it.id]?.toChatMessage(),
            )
        }.sortedByDescending { it.lastActivityAt }

    }

    @Transactional
    fun createChat(
        creatorId: UserId,
        otherUserIds: Set<UserId>,
    ): Chat {
        val otherParticipants =
            chatParticipantRepository.findByUserIdIn(
                userIds = otherUserIds,
            )

        val allParticipants = (otherParticipants + creatorId)
        if (allParticipants.size < 2) {
            throw InvalidChatSizeException()
        }

        val creator =
            chatParticipantRepository.findByIdOrNull(creatorId)
                ?: throw ChatParticipantNotFoundException(creatorId)

        return chatRepository
            .save(
                ChatEntity(
                    creatorId = creatorId, // <--- Fixed: Added missing creatorId parameter
                    creator = creator,
                    participants = setOf(creator) + otherParticipants,
                ),
            ).toChat(lastMessage = null)
    }

    @Transactional
    fun addParticipantsToChat(
        requestUserId: UserId,
        chatId: ChatId,
        userIds: Set<UserId>,
    ): Chat {
        val chat = chatRepository.findByIdOrNull(chatId) ?: throw ChatNotFoundException()

        val lastMessage = lastMessageForChat(chatId)

        val isRequestingUserInChat = chat.participants.any {
            it.userId == requestUserId
        }
        if (!isRequestingUserInChat) throw ForbiddenException()

        val users = userIds.map { userId ->
            chatParticipantRepository.findByIdOrNull(userId) ?: throw ChatParticipantNotFoundException(userId)
        }

        val updatedChat = chatRepository.save(
            chat.apply {
                this.participants = chat.participants + users
            }
        ).toChat(lastMessage)

        applicationEventPublisher.publishEvent(
            ChatParticipantJoinedEvent(
                chatId = chatId,
                userIds = userIds
            )
        )

        return updatedChat
    }

    @Transactional
    fun removeParticipantFromChat(
        chatId: ChatId,
        userId: UserId,
    ) {
        val chat = chatRepository.findByIdOrNull(chatId)
            ?: throw ChatNotFoundException()
        val participant = chat.participants.find { it.userId == userId }
            ?: throw ChatParticipantNotFoundException(userId)

        val newParticipantsSize = chat.participants.size - 1
        if (newParticipantsSize == 0) {
            chatRepository.deleteById(chatId)
            return
        }

        chatRepository.save(
            chat.apply {
                this.participants = chat.participants - participant
            }
        )

        applicationEventPublisher.publishEvent(
            ChatParticipantLeftEvent(
                chatId = chatId,
                userId = userId
            )
        )
    }


    private fun lastMessageForChat(chatId: ChatId): ChatMessage? {
        return chatMessageRepository.findLatestMessagesByChatIds(setOf(chatId)).firstOrNull()?.toChatMessage()

    }
}
