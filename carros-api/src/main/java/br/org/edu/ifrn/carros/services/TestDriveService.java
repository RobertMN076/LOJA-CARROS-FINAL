package br.org.edu.ifrn.carros.services;
import br.org.edu.ifrn.carros.dto.TestDriveRequest;
import br.org.edu.ifrn.carros.events.ModuloEvento;
import br.org.edu.ifrn.carros.model.TestDrive;
import br.org.edu.ifrn.carros.repository.TestDriveRepository;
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
public class TestDriveService {
    private final TestDriveRepository repositorioDados;
    private final ApplicationEventPublisher emissorEventos;
    private final CarroRepository repositorioVeiculos;
    private final UsuarioRepository repositorioUsuarios;
    public TestDriveService(TestDriveRepository repositorioDados, ApplicationEventPublisher emissorEventos, CarroRepository repositorioVeiculos, UsuarioRepository repositorioUsuarios) {
        this.repositorioDados = repositorioDados;
        this.emissorEventos = emissorEventos;

        this.repositorioVeiculos = repositorioVeiculos;
        this.repositorioUsuarios = repositorioUsuarios;

    }
    @Transactional(readOnly = true)
    public List<TestDrive> listar() { return repositorioDados.findAll(); }

    @Transactional(readOnly = true)
    public TestDrive buscar(Long identificadorRegistro) {
        return repositorioDados.findById(identificadorRegistro).orElseThrow(() ->
        new ResponseStatusException(HttpStatus.NOT_FOUND, "TestDrive nao encontrado."));
    }

    @Transactional
    public TestDrive criar(TestDriveRequest dadosRequisicao) {

        if (!repositorioVeiculos.existsById(dadosRequisicao.carroId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Carro nao encontrado.");
        }
        if (!repositorioUsuarios.existsById(dadosRequisicao.usuarioId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Usuario nao encontrado.");
        }

        TestDrive registroAtual = repositorioDados.save(new TestDrive(dadosRequisicao.carroId(), dadosRequisicao.usuarioId(), dadosRequisicao.dataHora()));
        emitir("TEST_DRIVE_AGENDADO", registroAtual);
        return registroAtual;
    }

    @Transactional
    public TestDrive atualizar(Long identificadorRegistro, TestDriveRequest dadosRequisicao) {

        if (!repositorioVeiculos.existsById(dadosRequisicao.carroId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Carro nao encontrado.");
        }
        if (!repositorioUsuarios.existsById(dadosRequisicao.usuarioId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Usuario nao encontrado.");
        }

        TestDrive registroAtual = buscar(identificadorRegistro);
        registroAtual.atualizar(dadosRequisicao.carroId(), dadosRequisicao.usuarioId(), dadosRequisicao.dataHora());
        emitir("TEST_DRIVE_ATUALIZADO", registroAtual);
        return registroAtual;
    }

    @Transactional
    public void excluir(Long identificadorRegistro) {
        TestDrive registroAtual = buscar(identificadorRegistro);
        repositorioDados.delete(registroAtual);
        emitir("TEST_DRIVE_CANCELADO", registroAtual);
    }

    private void emitir(String acao, TestDrive registroAtual) {
        emissorEventos.publishEvent(new ModuloEvento(
        UUID.randomUUID().toString(), "TEST_DRIVE", acao,
        registroAtual.getId(), "TestDrive " + registroAtual.getId(), Instant.now().toString()));
    }
}
