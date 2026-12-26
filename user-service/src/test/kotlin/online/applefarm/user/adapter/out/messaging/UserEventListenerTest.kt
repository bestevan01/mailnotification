package online.applefarm.user.adapter.out.messaging

import io.mockk.*
import online.applefarm.user.application.port.out.UserEventPublishPort
import online.applefarm.user.application.service.UserCreatedInternalEvent
import online.applefarm.user.domain.model.User
import org.junit.jupiter.api.Test
import java.util.*

class UserEventListenerTest {

    private val userEventPublishPort: UserEventPublishPort = mockk()
    private val listener = UserEventListener(userEventPublishPort)

    @Test
    fun `내부 이벤트 수신 시 MQ 발행 포트를 호출한다`() {
        val user = User(UUID.randomUUID(), "김수형", "test@example.com")
        every { userEventPublishPort.publishUserCreated(user) } just runs

        listener.onUserCreated(UserCreatedInternalEvent(user))

        verify(exactly = 1) { userEventPublishPort.publishUserCreated(user) }
    }
}
