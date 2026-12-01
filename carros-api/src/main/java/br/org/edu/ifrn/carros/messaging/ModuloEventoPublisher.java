package br.org.edu.ifrn.carros.messaging;

import br.org.edu.ifrn.carros.events.ModuloEvento;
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
public class ModuloEventoPublisher {
    private static final Logger loggerAplicacao = LoggerFactory.getLogger(ModuloEventoPublisher.class);
    private final RabbitTemplate mensageriaRabbit;
    private final ObjectMapper conversorJson;
    private final String nomeFilaEventos;
    private final String nomeFilaRetorno;

    public ModuloEventoPublisher(RabbitTemplate mensageriaRabbit, ObjectMapper conversorJson,
    @Value("${app.rabbitmq.fila}") String nomeFilaEventos,
    @Value("${app.rabbitmq.fila-resposta-adm}") String nomeFilaRetorno) {
        this.mensageriaRabbit = mensageriaRabbit;
        this.conversorJson = conversorJson;
        this.nomeFilaEventos = nomeFilaEventos;
        this.nomeFilaRetorno = nomeFilaRetorno;
    }

    @TransactionalEventListener
    public void publicar(ModuloEvento eventoAtual) {
        try {
            String conteudoJson = conversorJson.writeValueAsString(eventoAtual);
            mensageriaRabbit.convertAndSend("", nomeFilaEventos, conteudoJson, mensagemRabbit -> {
                mensagemRabbit.getMessageProperties().setDeliveryMode(MessageDeliveryMode.PERSISTENT);
                if ("ADM".equals(eventoAtual.modulo())) {
                    mensagemRabbit.getMessageProperties().setReplyTo(nomeFilaRetorno);
                    mensagemRabbit.getMessageProperties().setCorrelationId(eventoAtual.eventoId());
                }
                return mensagemRabbit;
            });
            loggerAplicacao.info("Evento enviado: modulo={} acao={} id={}",
            eventoAtual.modulo(), eventoAtual.acao(), eventoAtual.eventoId());
        } catch (JsonProcessingException | AmqpException falhaEnvio) {
            loggerAplicacao.error("Dados salvos, mas nao foi possivel publicar o evento {}", eventoAtual.eventoId(), falhaEnvio);
        }
    }
}
