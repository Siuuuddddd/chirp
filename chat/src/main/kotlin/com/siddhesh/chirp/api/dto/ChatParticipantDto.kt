package com.siddhesh.chirp.api.dto

import com.fasterxml.jackson.annotation.JsonProperty
import com.siddhesh.chirp.domain.type.UserId

data class ChatParticipantDto(
    @JsonProperty("user_id")
    val userId: UserId,
    @JsonProperty("username")
    val username: String,
    @JsonProperty("email")
    val email: String,
    @JsonProperty("profile_picture_url")
    val profilePictureUrl: String?,
)
