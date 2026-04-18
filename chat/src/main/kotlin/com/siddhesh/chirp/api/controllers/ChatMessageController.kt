package com.siddhesh.chirp.api.controllers

import com.siddhesh.chirp.api.util.requestUserId
import com.siddhesh.chirp.domain.type.ChatMessageId
import com.siddhesh.chirp.service.ChatMessageService
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestController
@RequestMapping("/api/messages")
class ChatMessageController(
    private val chatMessageService: ChatMessageService
) {
    @DeleteMapping("/{messageId}")
    fun deleteMessage(
       @PathVariable("messageId") messageId: ChatMessageId
    ){
        chatMessageService.deleteMessage(messageId, requestUserId)
    }
}