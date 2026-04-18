package com.siddhesh.chirp.api.dto

import com.fasterxml.jackson.annotation.JsonProperty
import com.siddhesh.chirp.domain.type.UserId

data class UserDto(
    @JsonProperty("id")
    val id: UserId,

    @JsonProperty("email")
    val email: String,

    @JsonProperty("username")
    val username: String,

    @JsonProperty("has_verified_email")
    val hasVerifiedEmail: Boolean,
)