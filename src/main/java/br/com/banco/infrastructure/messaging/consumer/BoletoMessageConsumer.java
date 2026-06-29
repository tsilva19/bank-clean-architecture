package br.com.banco.infrastructure.messaging.consumer;

import br.com.banco.domain.port.in.GerenciarBoletoUseCase;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class BoletoMessageConsumer {

    private final GerenciarBoletoUseCase boletoUseCase;

    public BoletoMessageConsumer(GerenciarBoletoUseCase boletoUseCase) {
        this.boletoUseCase = boletoUseCase;
    }

    /*
     * Equivalente ao @MessageDriven do EJB.
     * Consome mensagens da fila boleto.queue automaticamente.
     * Cada mensagem chega como Long (boletoId).
     */
    @RabbitListener(queues = "${banco.rabbitmq.queue.boleto}")
    public void onMessage(Long boletoId) {
        System.out.printf("[BoletoConsumer] [Thread: %s] Mensagem recebida: %d%n",
            Thread.currentThread().getName(), boletoId);

        boletoUseCase.processarAsync(boletoId);

        System.out.printf("[BoletoConsumer] Boleto %d enviado para processamento assíncrono%n",
            boletoId);
    }
}
