package com.siddhesh.chirp.infra.messaging

import com.siddhesh.chirp.domain.events.user.UserEvent
import com.siddhesh.chirp.domain.models.ChatParticipant
import com.siddhesh.chirp.infra.message_queue.MessageQueues
import com.siddhesh.chirp.service.ChatParticipantService
import org.springframework.amqp.rabbit.annotation.RabbitListener
import org.springframework.stereotype.Component

@Component
class ChatUserEventListener(
    private val chatParticipantService: ChatParticipantService,
) {
    @RabbitListener(queues = [MessageQueues.CHAT_USER_EVENTS])
    fun handleUserEvent(event: UserEvent) {
        when (event) {
            is UserEvent.Verified -> {
                chatParticipantService.createChatParticipant(
                    chatParticipant =
                        ChatParticipant(
                            userId = event.userId,
                            username = event.username,
                            email = event.email, // Fixed: was event.username
                            profilePictureUrl = null,
                        ),
                )
            }

            else -> {
                Unit
            }
        }
    }
}
