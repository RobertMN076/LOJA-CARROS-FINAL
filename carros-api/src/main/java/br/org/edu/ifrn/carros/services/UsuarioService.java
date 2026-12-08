
package br.org.edu.ifrn.carros.services;

import br.org.edu.ifrn.carros.dto.CadastroUsuarioRequest;
import br.org.edu.ifrn.carros.dto.UsuarioRequest;
import br.org.edu.ifrn.carros.events.ModuloEvento;
import br.org.edu.ifrn.carros.model.Usuario;
import br.org.edu.ifrn.carros.repository.UsuarioRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class UsuarioService {

    private final UsuarioRepository repositorioDados;
    private final ApplicationEventPublisher emissorEventos;
    private final PasswordEncoder codificadorSenha;

    public UsuarioService(
            UsuarioRepository repositorioDados,
            ApplicationEventPublisher emissorEventos,
            PasswordEncoder codificadorSenha
    ) {
        this.repositorioDados = repositorioDados;
        this.emissorEventos = emissorEventos;
        this.codificadorSenha = codificadorSenha;
    }

    @Transactional(readOnly = true)
    public List<Usuario> listar() {
        return repositorioDados.findAll();
    }

    @Transactional(readOnly = true)
    public Usuario buscar(Long identificadorRegistro) {
        return repositorioDados.findById(identificadorRegistro)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Usuário não encontrado."));
    }

    @Transactional
    public Usuario criar(CadastroUsuarioRequest dadosRequisicao) {
        if (dadosRequisicao.senha().getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Senha deve ter no máximo 72 bytes em UTF-8.");
        }
        String emailNormalizado = dadosRequisicao.email().trim();

        if (repositorioDados.existsByEmailIgnoreCase(emailNormalizado)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "E-mail já cadastrado.");
        }

        Usuario contaUsuario = new Usuario(
                dadosRequisicao.nome(),
                emailNormalizado,
                codificadorSenha.encode(dadosRequisicao.senha())
        );

        Usuario registroPersistido = repositorioDados.save(contaUsuario);
        emitir("USUARIO_CRIADO", registroPersistido);

        return registroPersistido;
    }

    @Transactional
    public Usuario atualizar(Long identificadorRegistro, UsuarioRequest dadosRequisicao) {
        Usuario contaUsuario = buscar(identificadorRegistro);
        String emailNormalizado = dadosRequisicao.email().trim();

        if (repositorioDados.existsByEmailIgnoreCaseAndIdNot(emailNormalizado, identificadorRegistro)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "E-mail já cadastrado.");
        }

        contaUsuario.atualizar(dadosRequisicao.nome(), emailNormalizado);
        emitir("USUARIO_ATUALIZADO", contaUsuario);

        return contaUsuario;
    }

    @Transactional
    public void excluir(Long identificadorRegistro) {
        Usuario contaUsuario = buscar(identificadorRegistro);
        repositorioDados.delete(contaUsuario);
        emitir("USUARIO_EXCLUIDO", contaUsuario);
    }

    private void emitir(String acao, Usuario contaUsuario) {
        emissorEventos.publishEvent(new ModuloEvento(
                UUID.randomUUID().toString(),
                "USUARIOS",
                acao,
                contaUsuario.getId(),
                contaUsuario.getNome(),
                Instant.now().toString()
        ));
    }
}
