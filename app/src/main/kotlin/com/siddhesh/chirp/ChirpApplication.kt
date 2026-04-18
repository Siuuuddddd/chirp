package com.siddhesh.chirp

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.data.jpa.repository.config.EnableJpaRepositories
import org.springframework.data.redis.repository.configuration.EnableRedisRepositories

@SpringBootApplication(scanBasePackages = ["com.siddhesh.chirp"])
@EnableJpaRepositories(
    basePackages = [
        "com.siddhesh.chirp.infra.database.repositories",
        "com.siddhesh.chirp.infra.repositories"
    ]
)
@EnableRedisRepositories(
    basePackages = ["com.siddhesh.chirp.infra.redis.repositories"],
    considerNestedRepositories = false
)
class ChirpApplication

fun main(args: Array<String>) {
    runApplication<ChirpApplication>(*args)
}