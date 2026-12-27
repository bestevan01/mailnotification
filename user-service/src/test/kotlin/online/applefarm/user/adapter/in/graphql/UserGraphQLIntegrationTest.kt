package online.applefarm.user.adapter.`in`.graphql

import io.mockk.every
import online.applefarm.user.application.port.`in`.CreateUserCommand
import online.applefarm.user.application.port.`in`.UserUseCase
import online.applefarm.user.domain.model.User
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.graphql.tester.AutoConfigureGraphQlTester
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.context.annotation.Import
import org.springframework.graphql.execution.ErrorType
import org.springframework.graphql.test.tester.GraphQlTester
import org.springframework.test.context.TestPropertySource
import java.util.*

@SpringBootTest
@AutoConfigureGraphQlTester
@Import(UserUseCaseMockConfig::class)
@TestPropertySource(
    properties = [
        "spring.datasource.url=jdbc:h2:mem:graphql-test;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.rabbitmq.host=localhost",
        "spring.rabbitmq.port=5672",
        "spring.rabbitmq.username=guest",
        "spring.rabbitmq.password=guest"
    ]
)
class UserGraphQLIntegrationTest {

    @Autowired
    lateinit var graphQlTester: GraphQlTester

    @Autowired
    lateinit var userUseCase: UserUseCase

    @Test
    fun `createUser 뮤테이션은 스키마를 통해 UseCase로 위임하고 결과를 반환한다`() {
        val expected = User(
            userId = UUID.fromString("86c2a04e-0f7a-4154-aeec-565cfeae4d8e"),
            name = "홍길동",
            email = "hong@example.com"
        )
        every { userUseCase.createUser(CreateUserCommand("홍길동", "hong@example.com")) } returns expected

        graphQlTester.document(
            """
            mutation {
                createUser(input: { name: "홍길동", email: "hong@example.com" }) {
                    userId
                    name
                    email
                }
            }
            """.trimIndent()
        )
            .execute()
            .path("createUser.userId")
            .entity(String::class.java)
            .isEqualTo(expected.userId.toString())

        graphQlTester.document(
            """
            mutation {
                createUser(input: { name: "홍길동", email: "hong@example.com" }) {
                    name
                    email
                }
            }
            """.trimIndent()
        )
            .execute()
            .path("createUser.name")
            .entity(String::class.java)
            .isEqualTo("홍길동")
    }

    @Test
    fun `findUser 쿼리는 스키마를 통해 UseCase로 위임한다`() {
        val userId = UUID.fromString("86c2a04e-0f7a-4154-aeec-565cfeae4d8e")
        val expected = User(userId, "김수형", "test@example.com")
        every { userUseCase.findUserById(userId) } returns expected

        graphQlTester.document(
            """
            query {
                findUser(userId: "$userId") {
                    userId
                    name
                    email
                }
            }
            """.trimIndent()
        )
            .execute()
            .path("findUser.email")
            .entity(String::class.java)
            .isEqualTo("test@example.com")
    }

    @Test
    fun `findUser가 null을 반환하면 응답의 findUser도 null이다`() {
        val userId = UUID.randomUUID()
        every { userUseCase.findUserById(userId) } returns null

        graphQlTester.document(
            """
            query {
                findUser(userId: "$userId") {
                    userId
                }
            }
            """.trimIndent()
        )
            .execute()
            .path("findUser")
            .valueIsNull()
    }

    @Test
    fun `findAllUsers 쿼리는 저장된 모든 유저를 반환한다`() {
        every { userUseCase.findAllUsers() } returns listOf(
            User(UUID.randomUUID(), "유저1", "user1@example.com"),
            User(UUID.randomUUID(), "유저2", "user2@example.com")
        )

        graphQlTester.document(
            """
            query {
                findAllUsers {
                    userId
                    name
                }
            }
            """.trimIndent()
        )
            .execute()
            .path("findAllUsers")
            .entityList(Map::class.java)
            .hasSize(2)
    }

    @Test
    fun `중복 이메일 등 IllegalArgumentException은 BAD_REQUEST로 응답한다`() {
        every { userUseCase.createUser(any()) } throws
                IllegalArgumentException("이미 사용 중인 이메일입니다.")

        graphQlTester.document(
            """
        mutation {
            createUser(input: { name: "홍길동", email: "hong@example.com" }) {
                userId
            }
        }
        """.trimIndent()
        )
            .execute()
            .errors()
            .satisfy { errors ->
                assertEquals(1, errors.size)
                assertEquals("이미 사용 중인 이메일입니다.", errors[0].message)
                assertEquals(ErrorType.BAD_REQUEST, errors[0].errorType)
            }
    }

    @Test
    fun `잘못된 UUID 형식의 findUser도 BAD_REQUEST로 응답한다`() {
        graphQlTester.document(
            """
        query {
            findUser(userId: "not-a-uuid") {
                userId
            }
        }
        """.trimIndent()
        )
            .execute()
            .errors()
            .satisfy { errors ->
                assertEquals(1, errors.size)
                assertEquals("유효하지 않은 userId 형식입니다: not-a-uuid", errors[0].message)
                assertEquals(ErrorType.BAD_REQUEST, errors[0].errorType)
            }
    }

}