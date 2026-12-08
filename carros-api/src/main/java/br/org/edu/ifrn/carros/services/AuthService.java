package br.org.edu.ifrn.carros.services;

import br.org.edu.ifrn.carros.dto.LoginRequest;
import br.org.edu.ifrn.carros.dto.LoginResponse;
import br.org.edu.ifrn.carros.model.Usuario;
import br.org.edu.ifrn.carros.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
public class AuthService {
    private final UsuarioRepository repositorioUsuarios;
    private final PasswordEncoder codificadorSenha;
    private final JwtEncoder codificadorJwt;
    public AuthService(UsuarioRepository repositorioUsuarios,
                       PasswordEncoder codificadorSenha,
                       JwtEncoder codificadorJwt) {
        this.repositorioUsuarios = repositorioUsuarios;
        this.codificadorSenha = codificadorSenha;
        this.codificadorJwt = codificadorJwt;
    }

    public LoginResponse login(LoginRequest dadosRequisicao) {
        if (dadosRequisicao.senha().getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72) {
            throw credenciaisInvalidas();
        }
        Usuario contaUsuario = repositorioUsuarios.findByEmailIgnoreCase(dadosRequisicao.email().trim())
                .orElseThrow(this::credenciaisInvalidas);
        if (!codificadorSenha.matches(dadosRequisicao.senha(), contaUsuario.getSenhaHash())) {
            throw credenciaisInvalidas();
        }

        Instant instanteAtual = Instant.now();

        JwtClaimsSet declaracoesToken = JwtClaimsSet.builder()
                .issuer("carros-api")
                .subject(contaUsuario.getId().toString())
                .issuedAt(instanteAtual)
                .expiresAt(instanteAtual.plus(1, ChronoUnit.HOURS))
                .claim("perfil", contaUsuario.getPerfil().name())
                .build();

        JwsHeader cabecalhoAssinatura = JwsHeader.with(MacAlgorithm.HS256).build();

        String tokenEmitido = codificadorJwt.encode(
                JwtEncoderParameters.from(cabecalhoAssinatura, declaracoesToken)
        ).getTokenValue();

        return new LoginResponse(tokenEmitido, "Bearer");
    }

    private ResponseStatusException credenciaisInvalidas() {
        return new ResponseStatusException(
                HttpStatus.UNAUTHORIZED, "E-mail ou senha inválidos.");
    }
}
