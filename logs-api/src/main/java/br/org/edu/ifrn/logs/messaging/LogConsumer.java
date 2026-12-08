package br.org.edu.ifrn.logs.messaging;

import br.org.edu.ifrn.logs.events.AdmResposta;
import br.org.edu.ifrn.logs.events.CarroEvento;
import br.org.edu.ifrn.logs.events.ModuloEvento;
import br.org.edu.ifrn.logs.model.LogOperacao;
import br.org.edu.ifrn.logs.repository.LogOperacaoRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Value;
import java.nio.charset.StandardCharsets;

@Component
public class LogConsumer {
    private static final Logger loggerAplicacao = LoggerFactory.getLogger(LogConsumer.class);
    private final ObjectMapper conversorJson;
    private final LogOperacaoRepository repositorioDados;
    private final RabbitTemplate mensageriaRabbit;
    private final String filaRetorno;

    public LogConsumer(ObjectMapper conversorJson, LogOperacaoRepository repositorioDados, RabbitTemplate mensageriaRabbit,
                       @Value("${app.rabbitmq.fila-resposta-adm}") String filaRetorno) {
        this.conversorJson = conversorJson;
        this.repositorioDados = repositorioDados;
        this.mensageriaRabbit = mensageriaRabbit;
        this.filaRetorno = filaRetorno;
    }

    @RabbitListener(queues = "${app.rabbitmq.fila}")
    public void receber(Message mensagemRabbit) throws JsonProcessingException {
        String conteudoJson = new String(mensagemRabbit.getBody(), StandardCharsets.UTF_8);
        JsonNode arvoreJson = conversorJson.readTree(conteudoJson);
        if (arvoreJson == null || !arvoreJson.isObject()
                || !arvoreJson.hasNonNull("eventoId") || !arvoreJson.get("eventoId").isTextual()
                || !arvoreJson.get("eventoId").asText().matches("[0-9a-fA-F-]{36}")
                || !arvoreJson.hasNonNull("acao") || !arvoreJson.get("acao").isTextual()
                || arvoreJson.get("acao").asText().isBlank() || arvoreJson.get("acao").asText().length() > 255
                || !arvoreJson.hasNonNull("ocorridoEm") || !arvoreJson.get("ocorridoEm").isTextual()) {
            throw new IllegalArgumentException("Mensagem de auditoria inválida.");
        }
        java.util.UUID.fromString(arvoreJson.get("eventoId").asText());
        boolean layoutAnterior = !arvoreJson.hasNonNull("modulo");
        LogOperacao registroAuditoria;
        String identificadorEvento;
        String moduloOrigem;
        if (layoutAnterior) {
            CarroEvento eventoAtual = conversorJson.treeToValue(arvoreJson, CarroEvento.class);
            identificadorEvento = eventoAtual.eventoId();
            moduloOrigem = "CARROS";
            registroAuditoria = new LogOperacao(eventoAtual);
        } else {
            ModuloEvento eventoAtual = conversorJson.treeToValue(arvoreJson, ModuloEvento.class);
            identificadorEvento = eventoAtual.eventoId();
            moduloOrigem = eventoAtual.modulo();
            registroAuditoria = new LogOperacao(eventoAtual);
        }
        if (identificadorEvento == null || identificadorEvento.isBlank()) {
            throw new IllegalArgumentException("Mensagem sem eventoId.");
        }
        if (!repositorioDados.existsById(identificadorEvento)) {
            repositorioDados.saveAndFlush(registroAuditoria);
            loggerAplicacao.info("Log salvo: modulo={} acao={} evento={}",
            moduloOrigem, registroAuditoria.getAcao(), identificadorEvento);
        } else {
            loggerAplicacao.info("Evento ja registrado: {}", identificadorEvento);
        }

        String destinoRetorno = mensagemRabbit.getMessageProperties().getReplyTo();
        if ("ADM".equals(moduloOrigem) && filaRetorno.equals(destinoRetorno)) {
            String retornoProcessamento = conversorJson.writeValueAsString(new AdmResposta(
            identificadorEvento, "CONFIRMADO", "Operacao registrada no modulo Log"));
            mensageriaRabbit.convertAndSend("", filaRetorno, retornoProcessamento);
            loggerAplicacao.info("Resposta enviada ao ADM: evento={}", identificadorEvento);
        }
    }
}
