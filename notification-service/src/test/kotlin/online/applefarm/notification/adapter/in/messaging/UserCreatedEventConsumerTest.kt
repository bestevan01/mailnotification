package online.applefarm.notification.adapter.`in`.messaging

import io.mockk.*
import online.applefarm.notification.application.port.`in`.SendNotificationUseCase
import online.applefarm.notification.application.port.`in`.SendWelcomeEmailCommand
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test

class UserCreatedEventConsumerTest {

    private val sendNotificationUseCase: SendNotificationUseCase = mockk()
    private val consumer = UserCreatedEventConsumer(sendNotificationUseCase)

    @Test
    fun `RabbitMQ 메시지 수신 시 SendNotificationUseCase에 커맨드를 전달한다`() {
        val payload = UserCreatedEventPayload(
            userId = "86c2a04e-0f7a-4154-aeec-565cfeae4d8e",
            name = "김수형",
            email = "test@example.com"
        )
        val expectedCommand = SendWelcomeEmailCommand(
            userId = payload.userId,
            name = payload.name,
            email = payload.email
        )
        every { sendNotificationUseCase.sendWelcomeEmail(expectedCommand) } just runs

        consumer.consume(payload, eventVersion = "v1", eventId = "event-123")

        verify(exactly = 1) { sendNotificationUseCase.sendWelcomeEmail(expectedCommand) }
    }

    @Test
    fun `헤더가 없어도(null) UseCase에 커맨드를 전달한다`() {
        val payload = UserCreatedEventPayload(
            userId = "86c2a04e-0f7a-4154-aeec-565cfeae4d8e",
            name = "김수형",
            email = "test@example.com"
        )
        every { sendNotificationUseCase.sendWelcomeEmail(any()) } just runs

        consumer.consume(payload, eventVersion = null, eventId = null)

        verify(exactly = 1) {
            sendNotificationUseCase.sendWelcomeEmail(
                SendWelcomeEmailCommand(payload.userId, payload.name, payload.email)
            )
        }
    }

    @Test
    fun `UseCase가 예외를 던지면 Consumer도 예외를 전파한다`() {
        val payload = UserCreatedEventPayload(
            userId = "86c2a04e-0f7a-4154-aeec-565cfeae4d8e",
            name = "김수형",
            email = "test@example.com"
        )
        every { sendNotificationUseCase.sendWelcomeEmail(any()) } throws RuntimeException("email failed")

        assertThrows(RuntimeException::class.java) {
            consumer.consume(payload, eventVersion = "v1", eventId = "event-123")
        }
    }
}
