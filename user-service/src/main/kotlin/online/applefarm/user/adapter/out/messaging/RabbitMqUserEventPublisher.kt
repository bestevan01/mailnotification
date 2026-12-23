package online.applefarm.user.adapter.out.messaging

import online.applefarm.user.application.port.out.UserEventPublishPort
import online.applefarm.user.domain.model.User
import org.slf4j.LoggerFactory
import org.springframework.amqp.rabbit.core.RabbitTemplate
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import java.time.Instant
import java.util.UUID

@Component
class RabbitMqUserEventPublisher(
    private val rabbitTemplate: RabbitTemplate,
    @Value("\${app.rabbitmq.exchange}")
    private val exchangeName: String,
    @Value("\${app.rabbitmq.routing-key.user-created}")
    private val routingKey: String
) : UserEventPublishPort {

    private val logger = LoggerFactory.getLogger(javaClass)

    override fun publishUserCreated(user: User) {
        val payload = UserCreatedEventPayload.from(user)
        val eventId = UUID.randomUUID().toString()

        rabbitTemplate.convertAndSend(exchangeName, routingKey, payload) { message ->
            message.messageProperties.headers["x-event-version"] = "v1"
            message.messageProperties.headers["x-event-id"] = eventId
            message.messageProperties.headers["x-occurred-at"] = Instant.now().toString()
            message
        }

        logger.info(
            "Published user created event. exchange={}, routingKey={}, eventId={}, userId={}",
            exchangeName, routingKey, eventId, payload.userId
        )
    }
}
