package online.applefarm.notification.application.port.`in`

data class SendWelcomeEmailCommand(
    val userId: String,
    val name: String,
    val email: String
)

interface SendNotificationUseCase {
    fun sendWelcomeEmail(command: SendWelcomeEmailCommand)
}
