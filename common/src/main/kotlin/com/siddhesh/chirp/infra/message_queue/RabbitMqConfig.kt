package com.siddhesh.chirp.infra.message_queue

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.databind.SerializationFeature
import com.fasterxml.jackson.databind.json.JsonMapper
import com.fasterxml.jackson.databind.jsontype.BasicPolymorphicTypeValidator
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule
import com.fasterxml.jackson.module.kotlin.kotlinModule
import com.siddhesh.chirp.domain.events.ChirpEvent
import com.siddhesh.chirp.domain.events.chat.ChatEventsConstants
import com.siddhesh.chirp.domain.events.user.UserEventConstants
import org.springframework.amqp.core.Binding
import org.springframework.amqp.core.BindingBuilder
import org.springframework.amqp.core.Queue
import org.springframework.amqp.core.TopicExchange
import org.springframework.amqp.rabbit.annotation.EnableRabbit
import org.springframework.amqp.rabbit.connection.ConnectionFactory
import org.springframework.amqp.rabbit.core.RabbitTemplate
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter
import org.springframework.amqp.support.converter.MessageConverter
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.transaction.annotation.EnableTransactionManagement

@Configuration
@EnableRabbit
@EnableTransactionManagement
class RabbitMqConfig {
    @Bean
    fun messageConverter(): Jackson2JsonMessageConverter {
        val polymorphicTypeValidator =
            BasicPolymorphicTypeValidator
                .builder()
                .allowIfBaseType(ChirpEvent::class.java)
                .allowIfSubType("java.util.")
                .allowIfSubType("kotlin.collections.")
                .build()

        val objectMapper =
            JsonMapper
                .builder()
                .addModule(kotlinModule())
                .addModule(JavaTimeModule())
                .polymorphicTypeValidator(polymorphicTypeValidator)
                .activateDefaultTyping(polymorphicTypeValidator, ObjectMapper.DefaultTyping.NON_FINAL)
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
                .build()

        return Jackson2JsonMessageConverter(objectMapper)
    }

    @Bean
    fun rabbitTemplate(
        connectionFactory: ConnectionFactory,
        messageConverter: MessageConverter,
    ): RabbitTemplate =
        RabbitTemplate(connectionFactory).apply {
            this.messageConverter = messageConverter
        }

    // ========== EXCHANGES ==========

    @Bean
    fun userExchange(): TopicExchange =
        TopicExchange(
            UserEventConstants.USER_EXCHANGE,
            true,
            false,
        )

    @Bean
    fun chatExchange(): TopicExchange =
        TopicExchange(
            ChatEventsConstants.CHAT_EXCHANGE,
            true,
            false,
        )

    // ========== USER EVENT QUEUES ==========

    @Bean
    fun chatUserEventsQueue(): Queue =
        Queue(
            MessageQueues.CHAT_USER_EVENTS,
            true,
        )

    @Bean
    fun notificationUserEventsQueue(): Queue =
        Queue(
            MessageQueues.NOTIFICATION_USER_EVENTS,
            true,
        )

    // ========== CHAT EVENT QUEUES ==========

    @Bean
    fun notificationChatEventsQueue(): Queue =
        Queue(
            MessageQueues.NOTIFICATION_CHAT_EVENTS,
            true,
        )

    @Bean
    fun websocketChatEventsQueue(): Queue =
        Queue(
            MessageQueues.WEBSOCKET_CHAT_EVENTS,
            true,
        )

    // ========== USER EVENT BINDINGS ==========

    @Bean
    fun notificationUserEventsBinding(
        notificationUserEventsQueue: Queue,
        userExchange: TopicExchange,
    ): Binding =
        BindingBuilder
            .bind(notificationUserEventsQueue)
            .to(userExchange)
            .with("user.*")

    @Bean
    fun chatUserEventsBinding(
        chatUserEventsQueue: Queue,
        userExchange: TopicExchange,
    ): Binding =
        BindingBuilder
            .bind(chatUserEventsQueue)
            .to(userExchange)
            .with("user.*")

    // ========== CHAT EVENT BINDINGS ==========

    @Bean
    fun notificationChatEventsBinding(
        notificationChatEventsQueue: Queue,
        chatExchange: TopicExchange,
    ): Binding =
        BindingBuilder
            .bind(notificationChatEventsQueue)
            .to(chatExchange)
            .with("chat.*")

    @Bean
    fun websocketChatEventsBinding(
        websocketChatEventsQueue: Queue,
        chatExchange: TopicExchange,
    ): Binding =
        BindingBuilder
            .bind(websocketChatEventsQueue)
            .to(chatExchange)
            .with("chat.*")
}
