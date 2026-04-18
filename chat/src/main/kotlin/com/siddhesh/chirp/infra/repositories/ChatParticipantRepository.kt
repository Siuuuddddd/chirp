package com.siddhesh.chirp.infra.repositories

import com.siddhesh.chirp.domain.type.UserId
import com.siddhesh.chirp.infra.database.entities.ChatParticipantEntity
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import java.util.UUID

interface ChatParticipantRepository : JpaRepository<ChatParticipantEntity, UUID> {
    // Find by userId (custom field, not primary key)
    fun findByUserId(userId: UserId): ChatParticipantEntity?

    // Find multiple by userIds
    fun findByUserIdIn(userIds: Set<UserId>): List<ChatParticipantEntity>

    // Search by email or username (case-insensitive)
    @Query(
        """
        SELECT p
        FROM ChatParticipantEntity p
        WHERE LOWER(p.username) = LOWER(:query) 
           OR LOWER(p.email) = LOWER(:query)
    """,
    )
    fun findByEmailOrUsername(query: String): ChatParticipantEntity?
}
