package com.siddhesh.chirp.domain.exception

import com.siddhesh.chirp.domain.type.UserId

class ChatParticipantNotFoundException(
    private val id: UserId,
) : RuntimeException(
        " \"The chat participant with the ID \$id was not found.\"",
    )
