package br.org.edu.ifrn.carros.messaging;

import br.org.edu.ifrn.carros.events.CarroEvento;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@org.springframework.boot.autoconfigure.condition.ConditionalOnProperty(name="app.audit.enabled", havingValue="true", matchIfMissing=true)
public class CarroEventoPublisher {

    private static final Logger loggerAplicacao =
            LoggerFactory.getLogger(CarroEventoPublisher.class);

    private final RabbitTemplate clienteRabbit;
    private final ObjectMapper mapeadorJson;
    private final String nomeFilaEventos;

    public CarroEventoPublisher(
            RabbitTemplate clienteRabbit,
            ObjectMapper mapeadorJson,
            @Value("${app.rabbitmq.fila}") String nomeFilaEventos
    ) {
        this.clienteRabbit = clienteRabbit;
        this.mapeadorJson = mapeadorJson;
        this.nomeFilaEventos = nomeFilaEventos;
    }

    @TransactionalEventListener
    public void publicar(CarroEvento eventoAtual) {
        try {
            String conteudoJson = mapeadorJson.writeValueAsString(eventoAtual);

            clienteRabbit.convertAndSend("", nomeFilaEventos, conteudoJson, mensagemRabbit -> {
                mensagemRabbit.getMessageProperties()
                        .setDeliveryMode(MessageDeliveryMode.PERSISTENT);

                return mensagemRabbit;
            });

            loggerAplicacao.info(
                    "Publicação solicitada: evento={} acao={} carroId={}",
                    eventoAtual.eventoId(),
                    eventoAtual.acao(),
                    eventoAtual.carroId()
            );
        } catch (JsonProcessingException | AmqpException falhaEnvio) {
            loggerAplicacao.error(
                    "Operação salva no banco, mas publicação falhou. evento={}",
                    eventoAtual.eventoId(),
                    falhaEnvio
            );
        }
    }
}