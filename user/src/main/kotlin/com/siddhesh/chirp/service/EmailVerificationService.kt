package com.siddhesh.chirp.service

import jakarta.transaction.Transactional
import org.springframework.beans.factory.annotation.Value
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Service
import com.siddhesh.chirp.domain.events.user.UserEvent
import com.siddhesh.chirp.domain.exception.InvalidTokenException
import com.siddhesh.chirp.domain.exception.UserNotFoundException
import com.siddhesh.chirp.domain.model.EmailVerificationToken
import com.siddhesh.chirp.infra.database.entities.EmailVerificationTokenEntity
import com.siddhesh.chirp.infra.database.mappers.toEmailVerificationToken
import com.siddhesh.chirp.infra.database.mappers.toUser
import com.siddhesh.chirp.infra.database.repositories.EmailVerificationTokenRepository
import com.siddhesh.chirp.infra.database.repositories.UserRepository
import com.siddhesh.chirp.infra.message_queue.EventPublisher
import java.time.Instant
@Service
class EmailVerificationService(
    private val emailVerificationRepository: EmailVerificationTokenRepository,
    private val userRepository: UserRepository,
    @param:Value("\${chirp.email.verification.expiry-hours}") private val expiryHours: Long,
    private val eventPublisher: EventPublisher
) {

    @Transactional
    fun resendVerificationEmail(email: String){
        val token = createVerificationToken(email)

        if (emailVerificationRepository.existsById(token.id)){
            return
        }
        eventPublisher.publish(
            event = UserEvent.RequestResendVerification(
                userId = token.user.id,
                email = token.user.email,
                username = token.user.username,
                verificationToken = token.token
            )
        )
        throw Exception()
    }
    @Transactional
    fun createVerificationToken(email: String): EmailVerificationToken {
        val userEntity = userRepository.findByEmail(email)
            ?: throw UserNotFoundException()
        emailVerificationRepository.invalidateActiveTokensForUser(userEntity)
        val token = EmailVerificationTokenEntity(
            expiresAt = Instant.now().plusSeconds(86400),
            user = userEntity
        )

        return emailVerificationRepository.save(token).toEmailVerificationToken()
    }

    @Transactional
    fun verifyEmail(token: String) {
        val verificationToken = emailVerificationRepository.findByToken(token)
            ?: throw InvalidTokenException("Invalid token")

        if (verificationToken.isUsed) {
            throw InvalidTokenException("Token is already used")
        }
        if (verificationToken.isExpired) {
            throw InvalidTokenException("Token is expired")
        }

        emailVerificationRepository.save(
            verificationToken.apply {
                this.usedAt = Instant.now()
            }
        )

        userRepository.save(
            verificationToken.user.apply {
                this.hasVerifiedEmail = true
            }
        ).toUser()

        eventPublisher.publish(
            event = UserEvent.Verified(
                userId = verificationToken.user.id!!,
                email = verificationToken.user.email,
                username = verificationToken.user.username,
            )
        )

    }

    @Scheduled(cron = "0 0 3 * * *")
    fun cleanupExpiredTokens() {
        emailVerificationRepository.deleteByExpiresAtLessThan(
            now = Instant.now()
        )
    }

}