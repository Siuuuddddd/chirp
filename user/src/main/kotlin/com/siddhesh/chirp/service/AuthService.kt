package com.siddhesh.chirp.service

import jakarta.transaction.Transactional
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import com.siddhesh.chirp.domain.events.user.UserEvent
import com.siddhesh.chirp.domain.exception.EmailNotVerifiedException
import com.siddhesh.chirp.domain.exception.InvalidCredentialsException
import com.siddhesh.chirp.domain.exception.InvalidTokenException
import com.siddhesh.chirp.domain.exception.UserAlreadyExistsException
import com.siddhesh.chirp.domain.exception.UserNotFoundException
import com.siddhesh.chirp.domain.model.AuthenticatedUser
import com.siddhesh.chirp.domain.model.User
import com.siddhesh.chirp.domain.type.UserId
import com.siddhesh.chirp.infra.database.entities.RefreshTokenEntity
import com.siddhesh.chirp.infra.database.entities.UserEntity
import com.siddhesh.chirp.infra.database.mappers.toUser
import com.siddhesh.chirp.infra.database.repositories.RefreshTokenRepository
import com.siddhesh.chirp.infra.database.repositories.UserRepository
import com.siddhesh.chirp.infra.message_queue.EventPublisher
import com.siddhesh.chirp.infra.security.PasswordEncoder
import java.security.MessageDigest
import java.time.Instant
import java.util.Base64

@Service
class AuthService(
    private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder,
    private val jwtService: JwtService,
    private val refreshTokenRepository: RefreshTokenRepository,
    private val emailVerificationService: EmailVerificationService,
    private val eventPublisher: EventPublisher
) {
    @Transactional
    fun register(email: String, username: String, password: String): User {
        val trimmedEmail = email.trim()

        val user = userRepository.findByEmailOrUsername(
            email = trimmedEmail,
            username = username.trim()
        )
        if (user != null) {
            throw UserAlreadyExistsException()
        }

        val savedUser = userRepository.saveAndFlush(
            UserEntity(
                email = trimmedEmail,
                username = username.trim(),
                hashedPassword = passwordEncoder.encode(password)
            )
        ).toUser()

        val token = emailVerificationService.createVerificationToken(trimmedEmail)

        eventPublisher.publish(event = UserEvent.Created(
            userId = savedUser.id,
            email = savedUser.email,
            username = savedUser.username,
            verificationToken = token.token
        ))

        return savedUser
    }

    fun login(email: String, password: String): AuthenticatedUser {

        val user = userRepository.findByEmail(email.trim()) ?: throw InvalidCredentialsException()

        if (!passwordEncoder.matches(password, user.hashedPassword)) {
            throw InvalidCredentialsException()
        }


        if (!user.hasVerifiedEmail) {
            throw EmailNotVerifiedException()

        }
        return user.id?.let { userId ->
            val accessToken = jwtService.generateAccessToken(userId)
            val refreshToken = jwtService.generateRefreshToken(userId)

            storeRefreshToken(refreshToken, userId)

            AuthenticatedUser(
                user = user.toUser(),
                accessToken = accessToken,
                refreshToken = refreshToken
            )
        } ?: throw UserNotFoundException()
    }

    @Transactional
    fun refresh(refreshToken: String): AuthenticatedUser {
        // 1. Validate the token string
        if (!jwtService.validateRefreshToken(refreshToken)) {
            throw InvalidTokenException("Invalid refresh token")
        }

        // 2. Get user and verify they exist
        val userId = jwtService.getUserIdFromToken(refreshToken)
        val userEntity = userRepository.findByIdOrNull(userId)
            ?: throw UserNotFoundException()

        val hashed = hashToken(refreshToken)

        // 3. Verify the token exists in DB and rotate it
        val existingToken = refreshTokenRepository.findByUserIdAndHashedToken(
            userId = userId,
            hashedToken = hashed
        ) ?: throw InvalidTokenException("Refresh token not found or expired")

        refreshTokenRepository.deleteByUserIdAndHashedToken(
            userId = userId,
            hashedToken = hashed
        )

        // 4. Generate new pair
        val newAccessToken = jwtService.generateAccessToken(userId)
        val newRefreshToken = jwtService.generateRefreshToken(userId)

        storeRefreshToken(newRefreshToken, userId)

        // 5. Return the domain model
        return AuthenticatedUser(
            user = userEntity.toUser(),
            accessToken = newAccessToken,
            refreshToken = newRefreshToken
        )
    }

    @Transactional
    fun logout(refreshToken: String) {
        val user = jwtService.getUserIdFromToken(refreshToken)
        val hashed = hashToken(refreshToken)
        refreshTokenRepository.deleteByUserIdAndHashedToken(user, hashed)
    }

    private fun storeRefreshToken(token: String, userId: UserId) {
        val hashed = hashToken(token)
        val expiryMs = jwtService.refreshTokenValidityMs
        val expiresAt = Instant.now().plusMillis(expiryMs)

        refreshTokenRepository.save(
            RefreshTokenEntity(
                userId = userId,
                expiresAt = expiresAt,
                hashedToken = hashed
            )
        )
    }

    private fun hashToken(token: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hashBytes = digest.digest(token.toByteArray())
        return Base64.getEncoder().encodeToString(hashBytes)
    }
}