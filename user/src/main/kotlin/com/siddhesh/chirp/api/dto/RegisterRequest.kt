package com.siddhesh.chirp.api.dto

import com.fasterxml.jackson.annotation.JsonProperty
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.Pattern
import org.hibernate.validator.constraints.Length
import com.siddhesh.chirp.api.util.Password

data class RegisterRequest(
    @field:Email(message = "Must be a valid email address")
    @JsonProperty("email")
    val email: String,

    @field:Length(min = 3, max = 20, message = "Username length must be between 3 and 20 characters")
    @JsonProperty("username")
    val username: String,

    @field:Password
    @JsonProperty("password")
    val password: String
)