package com.siddhesh.chirp.domain.exception

import com.siddhesh.chirp.domain.type.ChatMessageId

class MessageNotFoundException(private val id: ChatMessageId) : RuntimeException(
    "Message with $id Doesn't Exist"
)