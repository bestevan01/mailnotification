package online.applefarm.user.adapter.out.messaging

import online.applefarm.user.application.port.out.UserEventPublishPort
import online.applefarm.user.application.service.UserCreatedInternalEvent
import org.springframework.stereotype.Component
import org.springframework.transaction.event.TransactionPhase
import org.springframework.transaction.event.TransactionalEventListener

@Component
class UserEventListener(
    private val userEventPublishPort: UserEventPublishPort
) {
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    fun onUserCreated(event: UserCreatedInternalEvent) {
        userEventPublishPort.publishUserCreated(event.user)
    }
}