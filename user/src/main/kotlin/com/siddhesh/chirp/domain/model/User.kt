package com.siddhesh.chirp.domain.model


import com.siddhesh.chirp.domain.type.UserId
import java.util.UUID

data class User(
    val id: UserId,
    val username: String,
    val email: String,
    val hasEmailVerified: Boolean
)
