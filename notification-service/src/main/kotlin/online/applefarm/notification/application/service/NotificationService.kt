package online.applefarm.notification.application.service

import online.applefarm.notification.application.port.`in`.SendNotificationUseCase
import online.applefarm.notification.application.port.`in`.SendWelcomeEmailCommand
import online.applefarm.notification.application.port.out.EmailSendPort
import org.springframework.stereotype.Service

@Service
class NotificationService(
    private val emailSendPort: EmailSendPort
) : SendNotificationUseCase {

    override fun sendWelcomeEmail(command: SendWelcomeEmailCommand) {
        emailSendPort.sendWelcomeEmail(
            userId = command.userId,
            name = command.name,
            email = command.email
        )
    }
}
