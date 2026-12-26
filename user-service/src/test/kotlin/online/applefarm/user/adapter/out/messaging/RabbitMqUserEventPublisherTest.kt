package online.applefarm.user.adapter.out.messaging

import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import online.applefarm.user.domain.model.User
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.springframework.amqp.core.Message
import org.springframework.amqp.core.MessagePostProcessor
import org.springframework.amqp.core.MessageProperties
import org.springframework.amqp.core.ReturnedMessage
import org.springframework.amqp.rabbit.connection.CorrelationData
import org.springframework.amqp.rabbit.core.RabbitTemplate
import java.util.*

class RabbitMqUserEventPublisherTest {
    private val rabbitTemplate: RabbitTemplate = mockk()
    private val publisher = RabbitMqUserEventPublisher(
        rabbitTemplate = rabbitTemplate,
        exchangeName = "user.exchange",
        routingKey = "user.created.v1"
    )

    private val user = User(
        userId = UUID.fromString("86c2a04e-0f7a-4154-aeec-565cfeae4d8e"),
        name = "김수형",
        email = "test@example.com"
    )

    @Test
    fun `브로커 ACK 시 exchange, routingKey, payload, 헤더가 올바르게 발행된다`() {
        val payloadSlot = slot<UserCreatedEventPayload>()
        val postProcessorSlot = slot<MessagePostProcessor>()
        val correlationSlot = slot<CorrelationData>()

        every {
            rabbitTemplate.convertAndSend(
                any<String>(), any<String>(),
                capture(payloadSlot), capture(postProcessorSlot), capture(correlationSlot)
            )
        } answers {
            correlationSlot.captured.future.complete(CorrelationData.Confirm(true, null))
        }

        publisher.publishUserCreated(user)

        verify(exactly = 1) {
            rabbitTemplate.convertAndSend("user.exchange", "user.created.v1", any(), any(), any())
        }
        assertEquals(user.userId.toString(), payloadSlot.captured.userId)
        assertEquals(user.name, payloadSlot.captured.name)
        assertEquals(user.email, payloadSlot.captured.email)

        // MessagePostProcessor를 직접 적용해 헤더 검증
        val message = Message(ByteArray(0), MessageProperties())
        postProcessorSlot.captured.postProcessMessage(message)
        assertEquals("v1", message.messageProperties.headers["x-event-version"])
        assertEquals(correlationSlot.captured.id, message.messageProperties.headers["x-event-id"])
        assertTrue(message.messageProperties.headers.containsKey("x-occurred-at"))
    }

    @Test
    fun `브로커 NACK 시 예외 없이 발행이 종료된다`() {
        val correlationSlot = slot<CorrelationData>()
        every {
            rabbitTemplate.convertAndSend(
                any<String>(), any<String>(), any(), any(), capture(correlationSlot)
            )
        } answers {
            correlationSlot.captured.future.complete(CorrelationData.Confirm(false, "broker nack"))
        }

        // 성공 로그가 아닌 경고 로그 분기로 가더라도 예외가 발생하지 않아야 함
        publisher.publishUserCreated(user)

        verify(exactly = 1) {
            rabbitTemplate.convertAndSend("user.exchange", "user.created.v1", any(), any(), any())
        }
    }

    @Test
    fun `라우팅 실패 시 returned가 설정되면 ACK 여부와 무관하게 unroutable로 처리된다`() {
        val correlationSlot = slot<CorrelationData>()
        every {
            rabbitTemplate.convertAndSend(
                any<String>(), any<String>(), any(), any(), capture(correlationSlot)
            )
        } answers {
            val cd = correlationSlot.captured
            cd.setReturned(
                ReturnedMessage(
                    Message(ByteArray(0), MessageProperties()),
                    312, "NO_ROUTE", "user.exchange", "user.created.v1"
                )
            )
            // returned가 먼저 설정된 뒤 Future 완료
            cd.future.complete(CorrelationData.Confirm(true, null))
        }

        publisher.publishUserCreated(user)

        verify(exactly = 1) {
            rabbitTemplate.convertAndSend("user.exchange", "user.created.v1", any(), any(), any())
        }
    }

    @Test
    fun `브로커 Confirm이 오지 않으면 타임아웃으로 종료한다`() {
        every {
            rabbitTemplate.convertAndSend(any(), any(), any(), any(), any())
        } answers {
            // future를 완료하지 않음 -> 5초 후 TimeoutException
        }

        publisher.publishUserCreated(user)

        verify(exactly = 1) {
            rabbitTemplate.convertAndSend("user.exchange", "user.created.v1", any(), any(), any())
        }
    }
}