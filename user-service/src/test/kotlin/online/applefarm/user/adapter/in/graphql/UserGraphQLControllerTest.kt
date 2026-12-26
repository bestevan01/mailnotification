package online.applefarm.user.adapter.`in`.graphql

import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import online.applefarm.user.application.port.`in`.CreateUserCommand
import online.applefarm.user.application.port.`in`.UserUseCase
import online.applefarm.user.domain.model.User
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertNull
import java.util.*

class UserGraphQLControllerTest {

    private val userUseCase: UserUseCase = mockk()
    private val controller = UserGraphQLController(userUseCase)

    @Test
    fun `createUser 뮤테이션 호출 시 UseCase에 위임하고 결과를 반환한다`() {
        val input = CreateUserInput(name = "홍길동", email = "hong@example.com")
        val expected = User(UUID.randomUUID(), input.name, input.email)
        every { userUseCase.createUser(CreateUserCommand(input.name, input.email)) } returns expected

        val result = controller.createUser(input)

        assertEquals(expected, result)
        verify(exactly = 1) { userUseCase.createUser(CreateUserCommand("홍길동", "hong@example.com")) }
    }

    @Test
    fun `findUser 쿼리 호출 시 문자열 UUID를 변환해 UseCase로 전달한다`() {
        val userId = UUID.randomUUID()
        val expected = User(userId, "홍길동", "hong@example.com")
        every { userUseCase.findUserById(userId) } returns expected

        val result = controller.findUser(userId.toString())

        assertEquals(expected, result)
    }

    @Test
    fun `findAllUsers 쿼리 호출 시 UseCase 결과를 그대로 반환한다`() {
        val users = listOf(
            User(UUID.randomUUID(), "유저1", "user1@example.com"),
            User(UUID.randomUUID(), "유저2", "user2@example.com")
        )
        every { userUseCase.findAllUsers() } returns users

        val result = controller.findAllUsers()

        assertEquals(users, result)
        verify(exactly = 1) { userUseCase.findAllUsers() }
    }

    @Test
    fun `findUser에 잘못된 UUID 문자열을 주면 예외가 발생하고 UseCase는 호출되지 않는다`() {
        assertThrows(IllegalArgumentException::class.java) {
            controller.findUser("not-a-uuid")
        }
        verify(exactly = 0) { userUseCase.findUserById(any()) }
    }

    @Test
    fun `존재하지 않는 userId로 findUser를 호출하면 null을 반환한다`() {
        val userId = UUID.randomUUID()
        every { userUseCase.findUserById(userId) } returns null

        assertNull(controller.findUser(userId.toString()))
    }
}
