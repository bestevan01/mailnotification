package online.applefarm.user.domain.model

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource

class UserTest {
    @Test
    fun `유효한 이름과 이메일로 유저 생성 시 공백이 제거되고 UUID가 부여된다`() {
        val user = User.create(name = "   김수형   ", email = "   bestevan01@gmail.com   ")

        assertNotNull(user.userId)
        assertEquals("김수형", user.name)
        assertEquals("bestevan01@gmail.com", user.email)
    }

    @Test
    fun `이름이 비어 있으면 예외가 발생한다`() {
        assertThrows(IllegalArgumentException::class.java) {
            User.create(name = "   ", email = "bestevan01@gmail.com")
        }
    }

    @Test
    fun `이메일이 비어 있으면 예외가 발생한다`() {
        assertThrows(IllegalArgumentException::class.java) {
            User.create(name = "김수형", email = "")
        }
    }

    @ParameterizedTest(name = "유효한 이메일 형식이면 유저를 생성한다: {0}")
    @ValueSource(
        strings = [
            "hong@example.com",
            "hong.gil+test@example.co.kr",
            "hong_01@test-domain.com",
            "bestevan01@gmail.com"
        ]
    )
    fun `유효한 이메일 형식으로 유저를 생성할 수 있다`(email: String) {
        val user = User.create(name = "김수형", email = email)

        assertEquals(email, user.email)
    }

    @ParameterizedTest(name = "잘못된 이메일 형식이면 예외가 발생한다: {0}")
    @ValueSource(
        strings = [
            "not-an-email",
            "hong@",
            "@example.com",
            "hong@example",        // 도메인에 점이 없음
            "hong @example.com",   // 공백 포함
            "hong@@example.com",   // @가 두 개
            "hong@example..com",   // 도메인 점이 연속
            "hong@example.com."    // 끝의 점
        ]
    )
    fun `잘못된 이메일 형식이면 예외가 발생한다`(email: String) {
        assertThrows(IllegalArgumentException::class.java) {
            User.create(name = "김수형", email = email)
        }
    }

}