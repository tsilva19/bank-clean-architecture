package br.com.banco.infrastructure.messaging.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    @Value("${banco.rabbitmq.exchange}")
    private String exchangeName;

    @Value("${banco.rabbitmq.queue.boleto}")
    private String boletoQueueName;

    @Value("${banco.rabbitmq.routing-key.boleto}")
    private String boletoRoutingKey;

    @Bean
    public DirectExchange bancoExchange() {
        return new DirectExchange(exchangeName, true, false);
    }

    @Bean
    public Queue boletoQueue() {
        return QueueBuilder.durable(boletoQueueName).build();
    }

    @Bean
    public Binding boletoBinding(Queue boletoQueue, DirectExchange bancoExchange) {
        return BindingBuilder.bind(boletoQueue).to(bancoExchange).with(boletoRoutingKey);
    }

    @Bean
    public Jackson2JsonMessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(messageConverter());
        return template;
    }

    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(
            ConnectionFactory connectionFactory) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(messageConverter());
        return factory;
    }
}
