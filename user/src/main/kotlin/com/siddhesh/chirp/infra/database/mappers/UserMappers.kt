package com.siddhesh.chirp.infra.database.mappers

import com.siddhesh.chirp.domain.model.User
import com.siddhesh.chirp.infra.database.entities.UserEntity

fun UserEntity.toUser() : User {
    return User(
        id = id!!,
        username = username,
        email = email,
        hasEmailVerified = hasVerifiedEmail
    )
}