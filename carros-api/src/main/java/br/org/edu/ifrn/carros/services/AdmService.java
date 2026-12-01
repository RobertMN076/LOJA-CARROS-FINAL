package br.org.edu.ifrn.carros.services;
import br.org.edu.ifrn.carros.dto.AdmRequest;
import br.org.edu.ifrn.carros.events.ModuloEvento;
import br.org.edu.ifrn.carros.model.OperacaoAdm;
import br.org.edu.ifrn.carros.repository.OperacaoAdmRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class AdmService {
    private final OperacaoAdmRepository repositorioDados;
    private final ApplicationEventPublisher emissorEventos;
    public AdmService(OperacaoAdmRepository repositorioDados, ApplicationEventPublisher emissorEventos) {
        this.repositorioDados = repositorioDados;
        this.emissorEventos = emissorEventos;
    }
    @Transactional
    public OperacaoAdm criar(AdmRequest dadosRequisicao) {
        OperacaoAdm registroAdministrativo = repositorioDados.save(new OperacaoAdm(
        UUID.randomUUID().toString(), dadosRequisicao.descricao()));
        emissorEventos.publishEvent(new ModuloEvento(registroAdministrativo.getEventoId(), "ADM",
        "ADM_OPERACAO_REGISTRADA", registroAdministrativo.getId(), registroAdministrativo.getDescricao(),
        Instant.now().toString()));
        return registroAdministrativo;
    }
    @Transactional(readOnly = true)
    public List<OperacaoAdm> listar() { return repositorioDados.findAll(); }
    @Transactional(readOnly = true)
    public OperacaoAdm buscar(Long identificadorRegistro) {
        return repositorioDados.findById(identificadorRegistro).orElseThrow(() ->
        new ResponseStatusException(HttpStatus.NOT_FOUND, "Operacao nao encontrada."));
    }
    @Transactional
    public void confirmar(String identificadorEvento) {
        repositorioDados.findByEventoId(identificadorEvento).ifPresent(OperacaoAdm::confirmar);
    }
}
