package online.applefarm.notification.adapter.`in`.messaging

import online.applefarm.notification.application.port.`in`.SendNotificationUseCase
import online.applefarm.notification.application.port.`in`.SendWelcomeEmailCommand
import org.slf4j.LoggerFactory
import org.springframework.amqp.rabbit.annotation.RabbitListener
import org.springframework.messaging.handler.annotation.Header
import org.springframework.stereotype.Component

@Component
class UserCreatedEventConsumer(
    private val sendNotificationUseCase: SendNotificationUseCase
) {
    private val logger = LoggerFactory.getLogger(javaClass)

    @RabbitListener(queues = ["\${app.rabbitmq.queue}"])
    fun consume(
        payload: UserCreatedEventPayload,
        @Header(name = "x-event-version", required = false) eventVersion: String?,
        @Header(name = "x-event-id", required = false) eventId: String?
    ) {
        logger.info(
            "Received user.created event. version={}, eventId={}, userId={}",
            eventVersion ?: "unknown", eventId ?: "unknown", payload.userId
        )

        sendNotificationUseCase.sendWelcomeEmail(
            SendWelcomeEmailCommand(
                userId = payload.userId,
                name = payload.name,
                email = payload.email
            )
        )
    }
}
