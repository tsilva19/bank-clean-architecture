package br.com.banco.infrastructure.messaging.producer;

import br.com.banco.domain.port.out.BoletoMessagePort;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class BoletoMessageAdapter implements BoletoMessagePort {

    private final RabbitTemplate rabbitTemplate;

    @Value("${banco.rabbitmq.exchange}")
    private String exchange;

    @Value("${banco.rabbitmq.routing-key.boleto}")
    private String routingKey;

    public BoletoMessageAdapter(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @Override
    public void publicarBoleto(Long boletoId) {
        rabbitTemplate.convertAndSend(exchange, routingKey, boletoId);
        System.out.printf("[BoletoMessageAdapter] Boleto %d publicado na fila%n", boletoId);
    }
}
