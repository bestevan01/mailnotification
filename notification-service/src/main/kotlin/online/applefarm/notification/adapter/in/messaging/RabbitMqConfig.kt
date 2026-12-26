package online.applefarm.notification.adapter.`in`.messaging

import org.springframework.amqp.core.Binding
import org.springframework.amqp.core.BindingBuilder
import org.springframework.amqp.core.Queue
import org.springframework.amqp.core.TopicExchange
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter
import org.springframework.amqp.support.converter.MessageConverter
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class RabbitMqConfig(
    @Value("\${app.rabbitmq.exchange}")
    private val exchangeName: String,
    @Value("\${app.rabbitmq.queue}")
    private val queueName: String,
    @Value("\${app.rabbitmq.routing-key.user-created}")
    private val routingKey: String
) {
    @Bean
    fun userExchange(): TopicExchange = TopicExchange(exchangeName)

    @Bean
    fun userCreatedQueue(): Queue = Queue(queueName, true)

    @Bean
    fun userCreatedBinding(
        userCreatedQueue: Queue,
        userExchange: TopicExchange
    ): Binding = BindingBuilder
        .bind(userCreatedQueue)
        .to(userExchange)
        .with(routingKey)

    @Bean
    fun messageConverter(): MessageConverter = Jackson2JsonMessageConverter()
}
