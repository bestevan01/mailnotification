package online.applefarm.user.application.service

import online.applefarm.user.application.port.`in`.CreateUserCommand
import online.applefarm.user.application.port.`in`.UserUseCase
import online.applefarm.user.application.port.out.UserRepositoryPort
import online.applefarm.user.domain.model.User
import org.springframework.context.ApplicationEventPublisher
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.*

@Service
class UserService(
    private val userRepositoryPort: UserRepositoryPort,
    private val applicationEventPublisher: ApplicationEventPublisher
) : UserUseCase {

    @Transactional
    override fun createUser(command: CreateUserCommand): User {
        val newUser = User.create(name = command.name, email = command.email)

        if (userRepositoryPort.existsByEmail(newUser.email)) {
            throw IllegalArgumentException("이미 사용 중인 이메일입니다.")
        }

        val savedUser = userRepositoryPort.save(newUser)

        // DB 트랜잭션 커밋 이후에만 RabbitMQ로 발행되도록 내부 이벤트 발행
        applicationEventPublisher.publishEvent(UserCreatedInternalEvent(savedUser))

        return savedUser
    }

    @Transactional(readOnly = true)
    override fun findUserById(id: UUID): User? {
        return userRepositoryPort.findById(id)
    }

    @Transactional(readOnly = true)
    override fun findAllUsers(): List<User> {
        return userRepositoryPort.findAll()
    }
}