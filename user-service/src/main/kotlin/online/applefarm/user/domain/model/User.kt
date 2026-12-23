package online.applefarm.user.domain.model

import java.util.UUID

data class User(
    val userId: UUID,
    val name: String,
    val email: String
) {
    companion object {
        fun create(name: String, email: String): User {
            require(name.isNotBlank()) { "이름은 비어 있을 수 없습니다." }
            require(email.isNotBlank()) { "이메일은 비어 있을 수 없습니다." }
            return User(
                userId = UUID.randomUUID(),
                name = name.trim(),
                email = email.trim()
            )
        }
    }
}