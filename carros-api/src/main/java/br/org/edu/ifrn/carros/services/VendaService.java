package br.org.edu.ifrn.carros.services;
import br.org.edu.ifrn.carros.dto.VendaRequest;
import br.org.edu.ifrn.carros.events.ModuloEvento;
import br.org.edu.ifrn.carros.model.Venda;
import br.org.edu.ifrn.carros.repository.VendaRepository;
import br.org.edu.ifrn.carros.repository.CarroRepository;
import br.org.edu.ifrn.carros.repository.UsuarioRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class VendaService {
    private final VendaRepository repositorioDados;
    private final ApplicationEventPublisher emissorEventos;
    private final CarroRepository repositorioVeiculos;
    private final UsuarioRepository repositorioUsuarios;
    public VendaService(VendaRepository repositorioDados, ApplicationEventPublisher emissorEventos, CarroRepository repositorioVeiculos, UsuarioRepository repositorioUsuarios) {
        this.repositorioDados = repositorioDados;
        this.emissorEventos = emissorEventos;

        this.repositorioVeiculos = repositorioVeiculos;
        this.repositorioUsuarios = repositorioUsuarios;

    }
    @Transactional(readOnly = true)
    public List<Venda> listar() { return repositorioDados.findAll(); }

    @Transactional(readOnly = true)
    public Venda buscar(Long identificadorRegistro) {
        return repositorioDados.findById(identificadorRegistro).orElseThrow(() ->
        new ResponseStatusException(HttpStatus.NOT_FOUND, "Venda nao encontrada."));
    }

    @Transactional
    public Venda criar(VendaRequest dadosRequisicao) {

        if (!repositorioVeiculos.existsById(dadosRequisicao.carroId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Carro nao encontrado.");
        }
        if (!repositorioUsuarios.existsById(dadosRequisicao.usuarioId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Usuario nao encontrado.");
        }

        Venda registroAtual = repositorioDados.save(new Venda(dadosRequisicao.carroId(), dadosRequisicao.usuarioId(), dadosRequisicao.valor()));
        emitir("VENDA_CRIADA", registroAtual);
        return registroAtual;
    }

    @Transactional
    public Venda atualizar(Long identificadorRegistro, VendaRequest dadosRequisicao) {

        if (!repositorioVeiculos.existsById(dadosRequisicao.carroId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Carro nao encontrado.");
        }
        if (!repositorioUsuarios.existsById(dadosRequisicao.usuarioId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Usuario nao encontrado.");
        }

        Venda registroAtual = buscar(identificadorRegistro);
        registroAtual.atualizar(dadosRequisicao.carroId(), dadosRequisicao.usuarioId(), dadosRequisicao.valor());
        emitir("VENDA_ATUALIZADA", registroAtual);
        return registroAtual;
    }

    @Transactional
    public void excluir(Long identificadorRegistro) {
        Venda registroAtual = buscar(identificadorRegistro);
        repositorioDados.delete(registroAtual);
        emitir("VENDA_EXCLUIDA", registroAtual);
    }

    private void emitir(String acao, Venda registroAtual) {
        emissorEventos.publishEvent(new ModuloEvento(
        UUID.randomUUID().toString(), "VENDAS", acao,
        registroAtual.getId(), "Venda " + registroAtual.getId(), Instant.now().toString()));
    }
}
