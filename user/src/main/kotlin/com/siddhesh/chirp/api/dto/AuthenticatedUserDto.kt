package com.siddhesh.chirp.api.dto

import com.fasterxml.jackson.annotation.JsonProperty

data class AuthenticatedUserDto(
    @JsonProperty("user")
    val user: UserDto,

    @JsonProperty("access_token")
    val accessToken: String,

    @JsonProperty("refresh_token")
    val refreshToken: String,
)