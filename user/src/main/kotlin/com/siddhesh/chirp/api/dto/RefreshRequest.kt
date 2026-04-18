package com.siddhesh.chirp.api.dto

import com.fasterxml.jackson.annotation.JsonProperty
import com.siddhesh.chirp.domain.type.UserId

data class RefreshRequest(
    @JsonProperty("refresh_token")
    val refreshToken: String,
)
