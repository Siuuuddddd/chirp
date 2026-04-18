package com.siddhesh.chirp.infra.database.entities

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Index
import jakarta.persistence.Table
import org.hibernate.annotations.CreationTimestamp
import com.siddhesh.chirp.domain.type.UserId
import java.time.Instant

@Entity
@Table(
    name = "refresh_tokens",
    schema = "user_service",
    indexes = [
        Index(name = "idx_refresh_tokens_user_id", columnList = "user_id"),
        Index(name = "idx_refresh_tokens_user_token", columnList = "user_id,hashed_token"),
    ]
)
class RefreshTokenEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long = 0,

    @Column(name = "user_id", nullable = false) // Explicitly map to snake_case
    var userId: UserId,

    @Column(name = "expires_at", nullable = false)
    var expiresAt: Instant,

    @Column(name = "hashed_token", nullable = false)
    var hashedToken: String,

    @CreationTimestamp
    @Column(name = "created_at")
    var createdAt: Instant = Instant.now()
)