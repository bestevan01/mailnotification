package online.applefarm.user.adapter.`in`.graphql

import online.applefarm.user.application.port.`in`.CreateUserCommand
import online.applefarm.user.application.port.`in`.UserUseCase
import online.applefarm.user.domain.model.User
import org.springframework.graphql.data.method.annotation.Argument
import org.springframework.graphql.data.method.annotation.MutationMapping
import org.springframework.graphql.data.method.annotation.QueryMapping
import org.springframework.stereotype.Controller
import java.util.*

data class CreateUserInput(
    val name: String,
    val email: String
)

@Controller
class UserGraphQLController(
    private val userUseCase: UserUseCase
) {
    @MutationMapping
    fun createUser(@Argument input: CreateUserInput): User {
        return userUseCase.createUser(
            CreateUserCommand(
                name = input.name,
                email = input.email
            )
        )
    }

    @QueryMapping
    fun findUser(@Argument userId: String): User? {
        val uuid = try {
            UUID.fromString(userId)
        } catch (e: IllegalArgumentException) {
            throw IllegalArgumentException("유효하지 않은 userId 형식입니다: $userId")
        }
        return userUseCase.findUserById(uuid)
    }

    @QueryMapping
    fun findAllUsers(): List<User> {
        return userUseCase.findAllUsers()
    }
}