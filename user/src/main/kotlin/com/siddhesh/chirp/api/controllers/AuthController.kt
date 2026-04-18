package com.siddhesh.chirp.api.controllers  // ← Check this!

import jakarta.validation.Valid
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import com.siddhesh.chirp.api.config.IpRateLimit
import com.siddhesh.chirp.api.dto.AuthenticatedUserDto
import com.siddhesh.chirp.api.dto.ChangePasswordRequest
import com.siddhesh.chirp.api.dto.EmailRequest
import com.siddhesh.chirp.api.dto.LoginRequest
import com.siddhesh.chirp.api.dto.RefreshRequest
import com.siddhesh.chirp.api.dto.RegisterRequest
import com.siddhesh.chirp.api.dto.ResetPasswordRequest
import com.siddhesh.chirp.api.dto.UserDto
import com.siddhesh.chirp.api.mappers.toAuthenticatedUserDto
import com.siddhesh.chirp.api.mappers.toUserDto
import com.siddhesh.chirp.api.util.requestUserId
import com.siddhesh.chirp.infra.rate_limiting.EmailRateLimiter
import com.siddhesh.chirp.infra.rate_limiting.IpRateLimiter
import com.siddhesh.chirp.service.AuthService
import com.siddhesh.chirp.service.EmailVerificationService
import com.siddhesh.chirp.service.PasswordResetService
import kotlin.time.DurationUnit

@RestController
@RequestMapping("/api/auth")
class AuthController(
    private val authService: AuthService,
    private val emailVerificationService: EmailVerificationService,
    private val passwordResetService: PasswordResetService,
    private val emailRateLimiter: EmailRateLimiter,
    private val ipRateLimiter: IpRateLimiter
) {

    @PostMapping("/register")
    @IpRateLimit(
        requests = 10,
        duration = 1L,
        unit = DurationUnit.HOURS
    )
    fun register(
        @Valid @RequestBody body: RegisterRequest,
    ): UserDto {
        return authService.register(
            email = body.email,
            username = body.username,
            password = body.password
        ).toUserDto()
    }

    @PostMapping("/login")
    @IpRateLimit(
        requests = 10,
        duration = 1L,
        unit = DurationUnit.HOURS
    )
    fun login(
        @RequestBody body: LoginRequest,
    ): AuthenticatedUserDto {
        return authService.login(
            email = body.email,
            password = body.password
        ).toAuthenticatedUserDto()
    }

    @PostMapping("/logout")
    @IpRateLimit(
        requests = 10,
        duration = 1L,
        unit = DurationUnit.HOURS
    )
    fun refreshToken(
        @RequestBody body: RefreshRequest,
    ) {
        authService.logout(body.refreshToken)

    }

    @PostMapping("/resend-verification")
    @IpRateLimit(
        requests = 10,
        duration = 1L,
        unit = DurationUnit.HOURS
    )
    fun resendVerification(
        @Valid @RequestBody body: EmailRequest
    ) {
        emailRateLimiter.rateLimit(body.email) {
            emailVerificationService.resendVerificationEmail(body.email)
        }
    }

    @GetMapping("/verify")
    fun verifyEmail(
        @RequestParam token: String
    ) {
        emailVerificationService.verifyEmail(token)

    }

    @PostMapping("/forget-password")
    @IpRateLimit(
        requests = 10,
        duration = 1L,
        unit = DurationUnit.HOURS
    )
    fun forgetPassword(
        @Valid @RequestBody body: EmailRequest,
    ) {
        passwordResetService.requestPasswordReset(body.email)
    }


    @PostMapping("/reset-password")
    fun resetPassword(
        @Valid @RequestBody body: ResetPasswordRequest,
    ) {
        passwordResetService.resetPassword(
            token = body.token,
            newPassword = body.newPassword
        )
    }

    @PostMapping("/change-password")
    fun changePassword(
        @Valid @RequestBody body: ChangePasswordRequest,
    ) {
        passwordResetService.changePassword(
            userId = requestUserId,
            oldPassword = body.oldPassword,
            newPassword = body.newPassword
        )
    }


}