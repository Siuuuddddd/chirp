package com.siddhesh.chirp.api.mappers

import com.siddhesh.chirp.api.dto.AuthenticatedUserDto
import com.siddhesh.chirp.api.dto.UserDto
import com.siddhesh.chirp.domain.model.AuthenticatedUser
import com.siddhesh.chirp.domain.model.User


fun AuthenticatedUser.toAuthenticatedUserDto(): AuthenticatedUserDto {
    return AuthenticatedUserDto(
        user = user.toUserDto(),
        accessToken = accessToken,
        refreshToken = refreshToken
    )
}

fun User.toUserDto(): UserDto {
    return UserDto(
        id = id,
        email = email,
        username = username,
        hasVerifiedEmail = hasEmailVerified
    )
}