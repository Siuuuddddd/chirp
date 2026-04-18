package com.siddhesh.chirp.api.dto

import com.fasterxml.jackson.annotation.JsonProperty
import com.siddhesh.chirp.domain.type.UserId
import jakarta.validation.constraints.Size

data class AddParticipantToChatDto(
    @field:Size(
        min = 1,
        message = "Must provide at least one user to add",
    )
    @JsonProperty("user_ids")
    val userIds: List<UserId>,
)
