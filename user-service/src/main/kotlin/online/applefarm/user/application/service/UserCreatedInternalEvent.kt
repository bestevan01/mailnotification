package online.applefarm.user.application.service

import online.applefarm.user.domain.model.User

data class UserCreatedInternalEvent(val user: User)
