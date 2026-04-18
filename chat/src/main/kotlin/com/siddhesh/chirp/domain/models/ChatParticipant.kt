package com.siddhesh.chirp.domain.models

import com.siddhesh.chirp.domain.type.UserId

data class ChatParticipant(
    val userId: UserId,
    val username: String,
    val email : String,
    val profilePictureUrl: String?
)
