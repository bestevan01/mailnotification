package online.applefarm.notification.adapter.out.email

import online.applefarm.notification.application.port.out.EmailSendPort
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component

@Component
class EmailSendLogAdapter : EmailSendPort {

    private val logger = LoggerFactory.getLogger(javaClass)

    override fun sendWelcomeEmail(userId: String, name: String, email: String) {
        logger.info(
            "이메일 발송 완료 - userId={}, name={}, email={}",
            userId, name, email
        )
    }
}
