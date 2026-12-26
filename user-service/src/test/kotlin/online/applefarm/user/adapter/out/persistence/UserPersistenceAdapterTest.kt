package online.applefarm.user.adapter.out.persistence

import online.applefarm.user.domain.model.User
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest
import org.springframework.context.annotation.Import
import org.springframework.test.context.TestPropertySource
import java.util.*

@DataJpaTest
@Import(UserPersistenceAdapter::class)
@TestPropertySource(
    properties = [
        "spring.datasource.url=jdbc:h2:mem:persistence-test;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.show-sql=false"
    ]
)
class UserPersistenceAdapterTest {

    @Autowired
    lateinit var adapter: UserPersistenceAdapter

    @Test
    fun `save 후 findById로 같은 유저를 조회할 수 있다`() {
        val user = User(
            userId = UUID.fromString("86c2a04e-0f7a-4154-aeec-565cfeae4d8e"),
            name = "김수형",
            email = "test@example.com"
        )

        adapter.save(user)

        assertEquals(user, adapter.findById(user.userId))
    }

    @Test
    fun `save는 저장된 유저를 그대로 반환한다`() {
        val user = User(
            userId = UUID.fromString("86c2a04e-0f7a-4154-aeec-565cfeae4d8e"),
            name = "김수형",
            email = "test@example.com"
        )

        assertEquals(user, adapter.save(user))
    }

    @Test
    fun `존재하지 않는 id로 findById를 호출하면 null을 반환한다`() {
        assertNull(adapter.findById(UUID.randomUUID()))
    }

    @Test
    fun `findAll은 저장된 모든 유저를 반환한다`() {
        val user1 = User(UUID.randomUUID(), "유저1", "user1@example.com")
        val user2 = User(UUID.randomUUID(), "유저2", "user2@example.com")
        adapter.save(user1)
        adapter.save(user2)

        val result = adapter.findAll()

        assertEquals(2, result.size)
        assertTrue(result.contains(user1))
        assertTrue(result.contains(user2))
    }

    @Test
    fun `save한 이메일로 existsByEmail을 호출하면 true를 반환한다`() {
        val user = User(UUID.randomUUID(), "김수형", "test@example.com")
        adapter.save(user)
        assertTrue(adapter.existsByEmail("test@example.com"))
    }

    @Test
    fun `저장되지 않은 이메일로 existsByEmail을 호출하면 false를 반환한다`() {
        assertFalse(adapter.existsByEmail("none@example.com"))
    }
}