package com.siddhesh.chirp.infra.database.repositories

import org.springframework.data.jpa.repository.JpaRepository
import com.siddhesh.chirp.domain.type.UserId
import com.siddhesh.chirp.infra.database.entities.RefreshTokenEntity

interface RefreshTokenRepository: JpaRepository<RefreshTokenEntity, Long> {
    fun findByUserIdAndHashedToken(userId: UserId, hashedToken: String): RefreshTokenEntity?
    fun deleteByUserIdAndHashedToken(userId: UserId, hashedToken: String)
    fun deleteByUserId(userId: UserId)
}