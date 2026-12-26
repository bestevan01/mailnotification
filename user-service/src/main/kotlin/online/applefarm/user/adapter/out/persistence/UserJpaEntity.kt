package online.applefarm.user.adapter.out.persistence

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import online.applefarm.user.domain.model.User
import org.hibernate.annotations.JdbcTypeCode
import org.hibernate.type.SqlTypes
import java.util.*

@Entity
@Table(name = "users")
class UserJpaEntity(
    @Id
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "user_id", columnDefinition = "char(36)", nullable = false, updatable = false)
    val userId: UUID,

    @Column(nullable = false, length = 100)
    val name: String,

    @Column(nullable = false, length = 255, unique = true)
    val email: String
) {
    fun toDomain(): User = User(
        userId = userId,
        name = name,
        email = email
    )

    companion object {
        fun from(user: User): UserJpaEntity = UserJpaEntity(
            userId = user.userId,
            name = user.name,
            email = user.email
        )
    }
}