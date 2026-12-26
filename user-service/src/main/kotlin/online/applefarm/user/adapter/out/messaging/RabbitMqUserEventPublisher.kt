package online.applefarm.user.adapter.out.messaging

import online.applefarm.user.application.port.out.UserEventPublishPort
import online.applefarm.user.domain.model.User
import org.slf4j.LoggerFactory
import org.springframework.amqp.rabbit.connection.CorrelationData
import org.springframework.amqp.rabbit.core.RabbitTemplate
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import java.time.Instant
import java.util.*
import java.util.concurrent.TimeUnit
import java.util.concurrent.TimeoutException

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
        val correlationData = CorrelationData(eventId)

        rabbitTemplate.convertAndSend(
            exchangeName, routingKey, payload,
            { message ->
                message.messageProperties.headers["x-event-version"] = "v1"
                message.messageProperties.headers["x-event-id"] = eventId
                message.messageProperties.headers["x-occurred-at"] = Instant.now().toString()
                message
            }, correlationData
        )

        try {
            val confirm = correlationData.future.get(5, TimeUnit.SECONDS)
            val returned = correlationData.returned

            if (returned != null) {
                logger.warn(
                    "Broker returned unroutable message. exchange={}, routingKey={}, eventId={}, userId={}, replyCode={}, replyText={}",
                    exchangeName, routingKey, eventId, payload.userId,
                    returned.replyCode, returned.replyText
                )
                return
            }

            if (confirm.isAck()) {
                logger.info(
                    "Broker confirmed user created event. exchange={}, routingKey={}, eventId={}, userId={}",
                    exchangeName, routingKey, eventId, payload.userId
                )
            } else {
                logger.warn(
                    "Broker NACKed user created event. eventId={}, userId={}, reason={}",
                    eventId, payload.userId, confirm.reason
                )
            }
        } catch (e: TimeoutException) {
            logger.warn("Broker confirm timeout. eventId={}, userId={}", eventId, payload.userId)
        } catch (e: Exception) {
            logger.error("Failed to publish user created event. eventId={}, userId={}", eventId, payload.userId, e)
        }
    }
}
