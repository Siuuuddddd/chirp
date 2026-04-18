package com.siddhesh.chirp.infra.config

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.context.annotation.Configuration

@Configuration
@ConfigurationProperties(prefix = "chirp.nginx")
data class NginxConfig(
    var trustedIps: List<String> = emptyList(),
    var requiredProxy: Boolean = false
)