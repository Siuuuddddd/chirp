package com.siddhesh.chirp.domain.exception

class RateLimitException(
    val resetsInSeconds: Long
):RuntimeException("Rate limit exceeded.Pls try again $resetsInSeconds seconds")