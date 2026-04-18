package com.siddhesh.chirp.api.config

import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import org.springframework.web.method.HandlerMethod
import org.springframework.web.servlet.HandlerInterceptor
import com.siddhesh.chirp.domain.exception.RateLimitException
import com.siddhesh.chirp.infra.rate_limiting.IpRateLimiter
import com.siddhesh.chirp.infra.rate_limiting.IpResolver
import kotlin.time.toDuration

@Component
class IpRateLimitInterceptor(
    private val ipRateLimiter: IpRateLimiter,
    private val ipResolver: IpResolver,
    @param:Value("\${chirp.rate-limit.ip.apply-limit}")
    private val applyLimit: Boolean
) : HandlerInterceptor {

    companion object {
        private val logger = LoggerFactory.getLogger(IpRateLimitInterceptor::class.java)
    }

    override fun preHandle(request: HttpServletRequest, response: HttpServletResponse, handler: Any): Boolean {
        if (handler is HandlerMethod && applyLimit) {
            val annotation = handler.getMethodAnnotation(IpRateLimit::class.java)
            if (annotation != null) {
                val clientIp = ipResolver.getClientIp(request)
                return try {
                    ipRateLimiter.withIpRateLimit(
                        ipAddress = clientIp,
                        resetsIn = annotation.duration.toDuration(annotation.unit),
                        maxRequestsPerIp = annotation.requests,
                        action = { true }
                    )
                } catch (e: RateLimitException) {
                    logger.warn("Rate limit exceeded for IP $clientIp")
                    response.status = 429
                    response.contentType = "application/json"
                    response.writer.write("""{"error":"Rate limit exceeded","retryAfter":${e.resetsInSeconds}}""")
                    false
                } catch (e: Exception) {
                    logger.error("Error in rate limit check for $clientIp", e)
                    response.sendError(500, "Internal Server Error")
                    false
                }
            }
        }
        return true
    }
}
