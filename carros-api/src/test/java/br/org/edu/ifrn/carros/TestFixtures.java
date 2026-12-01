package br.org.edu.ifrn.carros;
import br.org.edu.ifrn.carros.model.*;
import br.org.edu.ifrn.carros.repository.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.math.BigDecimal;
public final class TestFixtures {
    private TestFixtures() {}
    public static final String SENHA="Demo12345!";
    public static Usuario usuario(UsuarioRepository repo, PasswordEncoder encoder, String nome, String email) {
        return repo.save(new Usuario(nome,email,encoder.encode(SENHA)));
    }
    public static Usuario admin(UsuarioRepository repo,PasswordEncoder encoder,JdbcTemplate jdbc,String email) {
        Usuario u=usuario(repo,encoder,"Admin demonstração",email);
        jdbc.update("update usuario set perfil = 'ADMIN' where id = ?",u.getId());return u;
    }
    public static Carro carro(CarroRepository repo,String modelo) {
        var c=new Carro("Toyota",modelo,2024,2025,"Prata",1000,"Flex","Automático",new BigDecimal("89900.00"),"Veículo de teste",SituacaoCarro.DISPONIVEL);
        return repo.save(c);
    }
}
