package com.siddhesh.chirp.domain.event

import com.siddhesh.chirp.domain.type.ChatId
import com.siddhesh.chirp.domain.type.UserId

data class ChatParticipantJoinedEvent(
    val chatId: ChatId,
    val userIds: Set<UserId>

)
