package com.siddhesh.chirp.api.controllers

import com.siddhesh.chirp.api.dto.ChatParticipantDto
import com.siddhesh.chirp.api.mappers.toChatParticipantDto
import com.siddhesh.chirp.service.ChatParticipantService
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ResponseStatusException

@RestController
@RequestMapping("/api/chat/participants")
class ChatParticipantController(
    private val chatParticipantService: ChatParticipantService,
) {
    @GetMapping
    fun getChatParticipantByUsernameOrEmail(
        @RequestParam query: String,
    ): ChatParticipantDto {
        // Corrected the method name call to match standard naming conventions
        val participant = chatParticipantService.findChatParticipantByEmailOrUsername(query)

        return participant?.toChatParticipantDto()
            ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "Participant not found")
    }
}
