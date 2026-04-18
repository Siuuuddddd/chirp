package com.siddhesh.chirp.api.util

import org.springframework.security.core.context.SecurityContextHolder
import com.siddhesh.chirp.domain.exception.UnauthorizedException
import com.siddhesh.chirp.domain.type.UserId
import java.util.UUID

val requestUserId: UserId
    get() = SecurityContextHolder.getContext().authentication?.principal as? UserId
        ?: throw UnauthorizedException()