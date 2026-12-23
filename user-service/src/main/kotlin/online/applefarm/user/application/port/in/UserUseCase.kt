package online.applefarm.user.application.port.`in`

import online.applefarm.user.domain.model.User
import java.util.*

data class CreateUserCommand(
    val name: String, val email: String
)

interface UserUseCase {
    fun createUser(command: CreateUserCommand): User
    fun findUserById(id: UUID): User?
    fun findAllUsers(): List<User>
}
