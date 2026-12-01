package br.org.edu.ifrn.carros.services;
import br.org.edu.ifrn.carros.dto.LoginRequest;
import br.org.edu.ifrn.carros.model.Usuario;
import br.org.edu.ifrn.carros.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
class AuthServiceTest {
    @Mock UsuarioRepository repo; @Mock PasswordEncoder senhas; @Mock JwtEncoder jwt;
    @InjectMocks AuthService service;
    @Test void senhaInvalidaNaoEmiteToken(){var u=new Usuario("Cliente","cliente@test.local","hash");when(repo.findByEmailIgnoreCase("cliente@test.local")).thenReturn(Optional.of(u));when(senhas.matches("errada", "hash")).thenReturn(false);assertEquals(401,assertThrows(ResponseStatusException.class,()->service.login(new LoginRequest("cliente@test.local","errada"))).getStatusCode().value());verifyNoInteractions(jwt);}
}
