package com.siddhesh.chirp.domain.exception

class InvalidChatSizeException :
    RuntimeException(
        "There must be at least 2 unique participants",
    )
