package com.siddhesh.chirp.domain.event

import com.siddhesh.chirp.domain.type.ChatId
import com.siddhesh.chirp.domain.type.ChatMessageId

data class MessageDeletedEvent(
    val messageId: ChatMessageId,
    val chatId: ChatId
)
