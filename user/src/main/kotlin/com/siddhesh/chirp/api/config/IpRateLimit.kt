package com.siddhesh.chirp.api.config

import java.time.temporal.ChronoUnit
import java.util.concurrent.TimeUnit
import kotlin.time.DurationUnit


annotation class IpRateLimit(
    val requests:Int = 60,
    val duration:Long = 1L,
    val unit: DurationUnit = DurationUnit.MINUTES
)
