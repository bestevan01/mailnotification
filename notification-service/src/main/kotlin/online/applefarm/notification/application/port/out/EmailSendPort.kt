package online.applefarm.notification.application.port.out

interface EmailSendPort {
    fun sendWelcomeEmail(userId: String, name: String, email: String)
}
