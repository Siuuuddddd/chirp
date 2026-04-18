package com.siddhesh.chirp.infra.database.mappers

import com.siddhesh.chirp.domain.model.EmailVerificationToken
import com.siddhesh.chirp.infra.database.entities.EmailVerificationTokenEntity


fun EmailVerificationTokenEntity.toEmailVerificationToken(): EmailVerificationToken {
    return EmailVerificationToken(
        id = id,
        token = token,
        user = user.toUser()
    )
}