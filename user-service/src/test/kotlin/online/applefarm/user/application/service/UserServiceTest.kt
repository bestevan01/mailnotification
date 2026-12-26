package online.applefarm.user.application.service

import io.mockk.*
import online.applefarm.user.application.port.`in`.CreateUserCommand
import online.applefarm.user.application.port.out.UserRepositoryPort
import online.applefarm.user.domain.model.User
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.springframework.context.ApplicationEventPublisher
import java.util.*

class UserServiceTest {

    private val userRepositoryPort: UserRepositoryPort = mockk()
    private val applicationEventPublisher: ApplicationEventPublisher = mockk()
    private val userService = UserService(userRepositoryPort, applicationEventPublisher)

    @Test
    fun `신규 유저 생성 시 DB 저장 후 내부 이벤트가 1회 발행된다`() {
        val command = CreateUserCommand(name = "김수형", email = "test@example.com")
        val savedUserSlot = slot<User>()
        val eventSlot = slot<UserCreatedInternalEvent>()

        every { userRepositoryPort.save(capture(savedUserSlot)) } answers { savedUserSlot.captured }
        every { applicationEventPublisher.publishEvent(capture(eventSlot)) } just runs
        every { userRepositoryPort.existsByEmail("test@example.com") } returns false

        val result = userService.createUser(command)

        assertEquals("김수형", result.name)
        assertEquals("test@example.com", result.email)
        assertEquals(result, eventSlot.captured.user)
        verify(exactly = 1) { userRepositoryPort.save(any()) }
        verify(exactly = 1) { applicationEventPublisher.publishEvent(any<UserCreatedInternalEvent>()) }
    }

    @Test
    fun `존재하는 userId로 조회 시 유저를 반환한다`() {
        val userId = UUID.randomUUID()
        val expected = User(userId = userId, name = "김수형", email = "test@example.com")
        every { userRepositoryPort.findById(userId) } returns expected

        val result = userService.findUserById(userId)

        assertEquals(expected, result)
        verify(exactly = 1) { userRepositoryPort.findById(userId) }
    }

    @Test
    fun `존재하지 않는 userId로 조회 시 null을 반환한다`() {
        val userId = UUID.randomUUID()
        every { userRepositoryPort.findById(userId) } returns null

        val result = userService.findUserById(userId)

        assertNull(result)
    }

    @Test
    fun `전체 유저 목록 조회 시 저장된 모든 유저를 반환한다`() {
        val users = listOf(
            User(UUID.randomUUID(), "유저1", "user1@example.com"),
            User(UUID.randomUUID(), "유저2", "user2@example.com")
        )
        every { userRepositoryPort.findAll() } returns users

        val result = userService.findAllUsers()

        assertEquals(2, result.size)
        assertEquals(users, result)
    }

    @Test
    fun `DB 저장 실패 시 내부 이벤트가 발행되지 않는다`() {
        every { userRepositoryPort.save(any()) } throws RuntimeException("DB error")
        every { userRepositoryPort.existsByEmail("test@example.com") } returns false

        assertThrows(RuntimeException::class.java) {
            userService.createUser(CreateUserCommand(name = "김수형", email = "test@example.com"))
        }

        verify(exactly = 0) { applicationEventPublisher.publishEvent(any()) }
    }

    @Test
    fun `이미 사용 중인 이메일이면 저장하지 않고 예외가 발생한다`() {
        every { userRepositoryPort.existsByEmail("test@example.com") } returns true

        assertThrows(IllegalArgumentException::class.java) {
            userService.createUser(CreateUserCommand(name = "김수형", email = "test@example.com"))
        }

        verify(exactly = 0) { userRepositoryPort.save(any()) }
        verify(exactly = 0) { applicationEventPublisher.publishEvent(any()) }
    }
}
