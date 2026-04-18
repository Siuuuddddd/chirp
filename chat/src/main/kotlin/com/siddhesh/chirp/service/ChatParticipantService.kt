package com.siddhesh.chirp.service

import com.siddhesh.chirp.domain.models.ChatParticipant
import com.siddhesh.chirp.domain.type.UserId
import com.siddhesh.chirp.infra.mappers.toChatParticipant
import com.siddhesh.chirp.infra.mappers.toChatParticipantEntity
import com.siddhesh.chirp.infra.repositories.ChatParticipantRepository
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service

@Service
class ChatParticipantService(
    private val chatParticipantRepository: ChatParticipantRepository,
) {
    fun createChatParticipant(chatParticipant: ChatParticipant) {
        chatParticipantRepository.save(
            chatParticipant.toChatParticipantEntity(),
        )
    }

    fun findChatParticipantById(userId: UserId): ChatParticipant? = chatParticipantRepository.findByIdOrNull(userId)?.toChatParticipant()

    fun findChatParticipantByEmailOrUsername(query: String): ChatParticipant? {
        val normalizedQuery = query.lowercase().trim()
        return chatParticipantRepository
            .findByEmailOrUsername(
                query = normalizedQuery,
            )?.toChatParticipant()
    }
}
