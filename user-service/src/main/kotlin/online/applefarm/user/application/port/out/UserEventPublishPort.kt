package online.applefarm.user.application.port.out

import online.applefarm.user.domain.model.User

interface UserEventPublishPort {
    fun publishUserCreated(user: User)
}