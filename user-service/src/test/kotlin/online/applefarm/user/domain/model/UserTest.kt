package online.applefarm.user.domain.model

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test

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
}