package br.org.edu.ifrn.logs.messaging;

import br.org.edu.ifrn.logs.events.CarroEvento;
import br.org.edu.ifrn.logs.events.ModuloEvento;
import br.org.edu.ifrn.logs.model.LogOperacao;
import br.org.edu.ifrn.logs.repository.LogOperacaoRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class LogConsumerTest {
    @Mock LogOperacaoRepository repo;
    @Mock RabbitTemplate rabbit;
    final ObjectMapper json = new ObjectMapper();
    final String id = UUID.randomUUID().toString();
    final String fila = "giulio-adm-resposta";
    LogConsumer consumer;

    @BeforeEach void preparar() { consumer = new LogConsumer(json, repo, rabbit, fila); }

    private Message mensagem(Object evento, String replyTo) throws Exception {
        var props = new MessageProperties();
        if (replyTo != null) props.setReplyTo(replyTo);
        return new Message(json.writeValueAsBytes(evento), props);
    }

    private ModuloEvento adm() {
        return new ModuloEvento(id, "ADM", "ADM_OPERACAO_REGISTRADA", 1L, "Operação", "2026-11-20T15:00:00Z");
    }

    @Test void registraEventoCarroEConverteHorario() throws Exception {
        consumer.receber(mensagem(new CarroEvento(id, "CARRO_CRIADO", 2L, "Civic", 2025, BigDecimal.TEN, "2026-11-20T15:00:00Z"), null));
        var captor = ArgumentCaptor.forClass(LogOperacao.class);
        verify(repo).saveAndFlush(captor.capture());
        assertEquals("CARROS", captor.getValue().getModulo());
        assertEquals(2L, captor.getValue().getEntidadeId());
        assertEquals(LocalDateTime.of(2026, 11, 20, 12, 0), captor.getValue().getOcorridoEm());
        verifyNoInteractions(rabbit);
    }

    @Test void salvaAntesDeConfirmarAdm() throws Exception {
        consumer.receber(mensagem(adm(), fila));
        var ordem = inOrder(repo, rabbit);
        ordem.verify(repo).existsById(id);
        ordem.verify(repo).saveAndFlush(any(LogOperacao.class));
        ordem.verify(rabbit).convertAndSend(eq(""), eq(fila), anyString());
    }

    @Test void duplicataNaoCriaOutroLogMasConfirmaAdm() throws Exception {
        when(repo.existsById(id)).thenReturn(true);
        consumer.receber(mensagem(adm(), fila));
        verify(repo, never()).saveAndFlush(any());
        verify(rabbit).convertAndSend(eq(""), eq(fila), anyString());
    }

    @Test void naoConfirmaDestinoArbitrario() throws Exception {
        consumer.receber(mensagem(adm(), "outra-fila"));
        verify(repo).saveAndFlush(any());
        verifyNoInteractions(rabbit);
    }

    @Test void rejeitaMensagemSemIdentificador() throws Exception {
        assertThrows(IllegalArgumentException.class, () -> consumer.receber(mensagem(
                new ModuloEvento(null, "ADM", "ACAO", 1L, "Teste", "2026-11-20T15:00:00Z"), fila)));
        verifyNoInteractions(repo, rabbit);
    }

    @Test void falhaNoBancoNaoEnviaConfirmacao() throws Exception {
        when(repo.saveAndFlush(any())).thenThrow(new IllegalStateException("Banco indisponível"));
        assertThrows(IllegalStateException.class, () -> consumer.receber(mensagem(adm(), fila)));
        verifyNoInteractions(rabbit);
    }
}
