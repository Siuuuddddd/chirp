package com.siddhesh.chirp.api.dto

import com.fasterxml.jackson.annotation.JsonProperty
import com.siddhesh.chirp.domain.type.UserId
import jakarta.validation.constraints.Size

data class CreateChatRequest(
    @field:Size(
        min = 1,
        message = "Must provide at least one other participant",
    )
    @JsonProperty("other_user_ids")
    val otherUserIds: List<UserId>,
)
