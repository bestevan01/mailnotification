package online.applefarm.user.adapter.out.messaging

import online.applefarm.user.domain.model.User

data class UserCreatedEventPayload(
    val userId: String,
    val name: String,
    val email: String
) {
    companion object {
        fun from(user: User): UserCreatedEventPayload = UserCreatedEventPayload(
            userId = user.userId.toString(),
            name = user.name,
            email = user.email
        )
    }
}
