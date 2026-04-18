package com.siddhesh.chirp.service

import jakarta.transaction.Transactional
import org.springframework.beans.factory.annotation.Value
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import com.siddhesh.chirp.domain.events.user.UserEvent
import com.siddhesh.chirp.domain.exception.InvalidCredentialsException
import com.siddhesh.chirp.domain.exception.InvalidTokenException
import com.siddhesh.chirp.domain.exception.SamePasswordException
import com.siddhesh.chirp.domain.exception.UserNotFoundException
import com.siddhesh.chirp.domain.type.UserId
import com.siddhesh.chirp.infra.database.entities.PasswordResetTokenEntity
import com.siddhesh.chirp.infra.database.repositories.PasswordResetTokenRepository
import com.siddhesh.chirp.infra.database.repositories.RefreshTokenRepository
import com.siddhesh.chirp.infra.database.repositories.UserRepository
import com.siddhesh.chirp.infra.message_queue.EventPublisher
import com.siddhesh.chirp.infra.security.PasswordEncoder
import java.time.Instant
import java.time.temporal.ChronoUnit

@Service
class PasswordResetService(
    private val userRepository: UserRepository,
    private val passwordResetTokenRepository: PasswordResetTokenRepository,
    private val passwordEncoder: PasswordEncoder,
    private val eventPublisher: EventPublisher,
    private val refreshTokenRepository: RefreshTokenRepository,
    @param:Value("\${chirp.email.reset-password.expiry-minutes}") private val expiryMinutes: Long
) {
    //    user clicks on forgetPassword button and enters his email
    @Transactional
    fun requestPasswordReset(email: String) {
        val user = userRepository.findByEmail(email) ?: return

        passwordResetTokenRepository.invalidateActiveTokensForUser(user)

        val token = PasswordResetTokenEntity(
            user = user,
            expiresAt = Instant.now().plus(expiryMinutes, ChronoUnit.MINUTES),
        )
        passwordResetTokenRepository.save(token)

        eventPublisher.publish(
            event = UserEvent.RequestResetPassword(
                userId = user.id!!,
                email = user.email,
                username = user.username,
                passwordResetToken = token.token,
                expiresInMinutes = expiryMinutes
            )
        )


    }

    // user clicks on the link of the email recieved to change the password
    fun resetPassword(token: String, newPassword: String) {
        val resetToken = passwordResetTokenRepository.findByToken(token)
            ?: throw InvalidTokenException("Invalid Password Reset Token")

        if (resetToken.isUsed) {
            throw InvalidTokenException("Token is already used")
        }
        if (resetToken.isExpired) {
            throw InvalidTokenException("Token is expired")
        }

        val user = resetToken.user

        if (passwordEncoder.matches(newPassword, user.hashedPassword)) {
            throw SamePasswordException()
        }
        val hashedNewPassword = passwordEncoder.encode(newPassword)
        userRepository.save(
            user.apply {
                this.hashedPassword = hashedNewPassword
            }
        )
        passwordResetTokenRepository.save(
            resetToken.apply {
                this.expiresAt = Instant.now()
            }
        )
        refreshTokenRepository.deleteByUserId(user.id!!)
    }


    @Transactional
    fun changePassword(userId: UserId, newPassword: String, oldPassword: String) {
        val user = userRepository.findByIdOrNull(userId) ?: throw UserNotFoundException()

        if (!passwordEncoder.matches(oldPassword, user.hashedPassword)) {
            throw InvalidCredentialsException()
        }
        if (oldPassword == newPassword) {
            throw SamePasswordException()
        }
        refreshTokenRepository.deleteByUserId(user.id!!)

        val newHashedNewPassword = passwordEncoder.encode(newPassword)
        userRepository.save(
            user.apply {
                this.hashedPassword = newHashedNewPassword
            }
        )

    }

}