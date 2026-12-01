package br.org.edu.ifrn.carros.services;
import br.org.edu.ifrn.carros.dto.MovimentacaoRequest;
import br.org.edu.ifrn.carros.events.ModuloEvento;
import br.org.edu.ifrn.carros.model.Movimentacao;
import br.org.edu.ifrn.carros.repository.MovimentacaoRepository;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class MovimentacaoService {
    private final MovimentacaoRepository repositorioDados;
    private final ApplicationEventPublisher emissorEventos;

    public MovimentacaoService(MovimentacaoRepository repositorioDados, ApplicationEventPublisher emissorEventos) {
        this.repositorioDados = repositorioDados;
        this.emissorEventos = emissorEventos;

    }
    @Transactional(readOnly = true)
    public List<Movimentacao> listar() { return repositorioDados.findAll(); }

    @Transactional(readOnly = true)
    public Movimentacao buscar(Long identificadorRegistro) {
        return repositorioDados.findById(identificadorRegistro).orElseThrow(() ->
        new ResponseStatusException(HttpStatus.NOT_FOUND, "Movimentacao nao encontrada."));
    }

    @Transactional
    public Movimentacao criar(MovimentacaoRequest dadosRequisicao) {

        Movimentacao registroAtual = repositorioDados.save(new Movimentacao(dadosRequisicao.tipo(), dadosRequisicao.descricao(), dadosRequisicao.valor()));
        emitir("MOVIMENTACAO_CRIADA", registroAtual);
        return registroAtual;
    }

    @Transactional
    public Movimentacao atualizar(Long identificadorRegistro, MovimentacaoRequest dadosRequisicao) {

        Movimentacao registroAtual = buscar(identificadorRegistro);
        registroAtual.atualizar(dadosRequisicao.tipo(), dadosRequisicao.descricao(), dadosRequisicao.valor());
        emitir("MOVIMENTACAO_ATUALIZADA", registroAtual);
        return registroAtual;
    }

    @Transactional
    public void excluir(Long identificadorRegistro) {
        Movimentacao registroAtual = buscar(identificadorRegistro);
        repositorioDados.delete(registroAtual);
        emitir("MOVIMENTACAO_EXCLUIDA", registroAtual);
    }

    private void emitir(String acao, Movimentacao registroAtual) {
        emissorEventos.publishEvent(new ModuloEvento(
        UUID.randomUUID().toString(), "CONTABILIDADE", acao,
        registroAtual.getId(), registroAtual.getDescricao(), Instant.now().toString()));
    }
}
