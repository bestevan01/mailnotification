package online.applefarm.user.adapter.out.persistence

import online.applefarm.user.application.port.out.UserRepositoryPort
import online.applefarm.user.domain.model.User
import org.springframework.stereotype.Component
import java.util.*

@Component
class UserPersistenceAdapter(
    private val userJpaRepository: UserJpaRepository
) : UserRepositoryPort {
    override fun save(user: User): User {
        return userJpaRepository.save(UserJpaEntity.from(user)).toDomain()
    }

    override fun findById(id: UUID): User? {
        return userJpaRepository.findById(id).map { it.toDomain() }.orElse(null)
    }

    override fun findAll(): List<User> {
        return userJpaRepository.findAll().map { it.toDomain() }
    }

    override fun existsByEmail(email: String): Boolean {
        return userJpaRepository.existsByEmail(email)
    }
}