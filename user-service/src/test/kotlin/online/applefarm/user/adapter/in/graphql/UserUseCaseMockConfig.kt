package online.applefarm.user.adapter.`in`.graphql

import io.mockk.mockk
import online.applefarm.user.application.port.`in`.UserUseCase
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Primary

@TestConfiguration
class UserUseCaseMockConfig {
    @Bean
    @Primary
    fun userUseCase(): UserUseCase = mockk()
}