package com.siddhesh.chirp.infra.database.repositories

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import com.siddhesh.chirp.infra.database.entities.PasswordResetTokenEntity
import com.siddhesh.chirp.infra.database.entities.UserEntity
import java.time.Instant

interface PasswordResetTokenRepository: JpaRepository<PasswordResetTokenEntity, Long> {
    fun findByToken(token: String): PasswordResetTokenEntity?
    fun deleteByExpiresAtLessThan(now: Instant)

    @Modifying
    @Query("""
        UPDATE PasswordResetTokenEntity p
        SET p.usedAt = CURRENT_TIMESTAMP()
        WHERE p.user = :user
        """)
    fun invalidateActiveTokensForUser(@Param("user") user: UserEntity)
}