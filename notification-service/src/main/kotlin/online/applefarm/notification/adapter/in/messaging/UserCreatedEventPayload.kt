package online.applefarm.notification.adapter.`in`.messaging

data class UserCreatedEventPayload(
    val userId: String,
    val name: String,
    val email: String
)
