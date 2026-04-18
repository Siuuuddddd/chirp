package com.siddhesh.chirp.api.dto

import com.fasterxml.jackson.annotation.JsonProperty
import jakarta.validation.constraints.NotBlank
import com.siddhesh.chirp.api.util.Password

data class ResetPasswordRequest(
    @field:NotBlank
    @JsonProperty("token")
    val token: String,

    @field:Password
    @JsonProperty("password")
    val newPassword: String
)
