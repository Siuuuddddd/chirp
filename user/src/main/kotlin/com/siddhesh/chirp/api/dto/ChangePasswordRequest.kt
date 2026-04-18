package com.siddhesh.chirp.api.dto

import com.fasterxml.jackson.annotation.JsonProperty
import jakarta.validation.constraints.NotBlank
import com.siddhesh.chirp.api.util.Password

data class ChangePasswordRequest(
    @field:NotBlank
    @JsonProperty("old_password")
    val oldPassword: String,
    @field:Password
    @JsonProperty("password")
    val newPassword: String
)
