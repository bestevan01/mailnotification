package online.applefarm.notification.application.service

import io.mockk.*
import online.applefarm.notification.application.port.`in`.SendWelcomeEmailCommand
import online.applefarm.notification.application.port.out.EmailSendPort
import org.junit.jupiter.api.Test

class NotificationServiceTest {

    private val emailSendPort: EmailSendPort = mockk()
    private val notificationService = NotificationService(emailSendPort)

    @Test
    fun `환영 이메일 발송 요청 시 EmailSendPort를 정확히 1회 호출한다`() {
        val command = SendWelcomeEmailCommand(
            userId = "86c2a04e-0f7a-4154-aeec-565cfeae4d8e",
            name = "김수형",
            email = "test@example.com"
        )
        every { emailSendPort.sendWelcomeEmail(command.userId, command.name, command.email) } just runs

        notificationService.sendWelcomeEmail(command)

        verify(exactly = 1) {
            emailSendPort.sendWelcomeEmail(
                "86c2a04e-0f7a-4154-aeec-565cfeae4d8e",
                "김수형",
                "test@example.com"
            )
        }
    }
}
