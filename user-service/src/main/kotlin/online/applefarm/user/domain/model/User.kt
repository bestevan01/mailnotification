package online.applefarm.user.domain.model

import java.util.*

data class User(
    val userId: UUID,
    val name: String,
    val email: String
) {
    companion object {
        private val EMAIL_REGEX = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)+$")

        fun create(name: String, email: String): User {
            require(name.isNotBlank()) { "이름은 비어 있을 수 없습니다." }

            val trimmedEmail = email.trim()
            require(email.isNotBlank()) { "이메일은 비어 있을 수 없습니다." }
            require(EMAIL_REGEX.matches(trimmedEmail)) { "올바른 이메일 형식이 아닙니다." }
            
            return User(
                userId = UUID.randomUUID(),
                name = name.trim(),
                email = email.trim()
            )
        }
    }
}