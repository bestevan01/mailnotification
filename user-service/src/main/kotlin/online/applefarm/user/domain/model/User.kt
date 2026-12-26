package online.applefarm.user.domain.model

import java.util.*

data class User(
    val userId: UUID,
    val name: String,
    val email: String
) {
    companion object {
        private val MAX_NAME_LENGTH = 100
        private val MAX_EMAIL_LENGTH = 255
        private val EMAIL_REGEX = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)+$")

        fun create(name: String, email: String): User {
            val trimmedName = name.trim()
            val normalizedEmail = email.trim().lowercase(Locale.ROOT)

            require(trimmedName.isNotBlank()) { "이름은 비어 있을 수 없습니다." }
            require(trimmedName.length <= MAX_NAME_LENGTH) {
                "이름은 ${MAX_NAME_LENGTH}자 이내여야 합니다."
            }

            require(normalizedEmail.isNotBlank()) { "이메일은 비어 있을 수 없습니다." }
            require(normalizedEmail.length <= MAX_EMAIL_LENGTH) {
                "이메일은 ${MAX_EMAIL_LENGTH}자 이내여야 합니다."
            }
            require(EMAIL_REGEX.matches(normalizedEmail)) { "올바른 이메일 형식이 아닙니다." }

            return User(
                userId = UUID.randomUUID(),
                name = trimmedName,
                email = normalizedEmail
            )
        }
    }
}