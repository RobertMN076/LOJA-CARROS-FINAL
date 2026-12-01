package br.org.edu.ifrn.carros.messaging;
import br.org.edu.ifrn.carros.events.AdmResposta;
import br.org.edu.ifrn.carros.services.AdmService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class AdmRespostaConsumer {
    private static final Logger loggerAplicacao = LoggerFactory.getLogger(AdmRespostaConsumer.class);
    private final AdmService gerenciadorNegocio;
    private final ObjectMapper conversorJson;
    public AdmRespostaConsumer(AdmService gerenciadorNegocio, ObjectMapper conversorJson) {
        this.gerenciadorNegocio = gerenciadorNegocio;
        this.conversorJson = conversorJson;
    }
    @RabbitListener(queues = "${app.rabbitmq.fila-resposta-adm}")
    public void receber(String conteudoJson) throws JsonProcessingException {
        AdmResposta retornoProcessamento = conversorJson.readValue(conteudoJson, AdmResposta.class);
        if ("CONFIRMADO".equals(retornoProcessamento.status())) {
            gerenciadorNegocio.confirmar(retornoProcessamento.eventoId());
            loggerAplicacao.info("ADM recebeu resposta: evento={} status={}", retornoProcessamento.eventoId(), retornoProcessamento.status());
        }
    }
}
