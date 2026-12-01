package br.org.edu.ifrn.carros.repository;

import br.org.edu.ifrn.carros.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByEmailIgnoreCase(String emailNormalizado);
    boolean existsByEmailIgnoreCase(String emailNormalizado);
    boolean existsByEmailIgnoreCaseAndIdNot(String emailNormalizado, Long identificadorRegistro);
}
