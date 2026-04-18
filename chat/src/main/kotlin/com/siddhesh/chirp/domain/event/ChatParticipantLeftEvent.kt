package com.siddhesh.chirp.domain.event

import com.siddhesh.chirp.domain.type.ChatId
import com.siddhesh.chirp.domain.type.UserId

data class ChatParticipantLeftEvent(
    val chatId: ChatId,
    val userId: UserId

)
