package br.org.edu.ifrn.carros;
import br.org.edu.ifrn.carros.model.Carro;
import br.org.edu.ifrn.carros.repository.*;
import br.org.edu.ifrn.carros.services.FotoService;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.core.env.Environment;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.io.InputStream;
public class E2eApplication {
    public static void main(String[] args) {
        SpringApplication.from(CarrosApplication::main).with(DadosE2e.class).run(
                "--spring.profiles.active=e2e",
                "--server.address=127.0.0.1",
                "--server.port=18080",
                "--spring.datasource.url=jdbc:h2:mem:loja_e2e;MODE=MySQL;DB_CLOSE_DELAY=-1;DATABASE_TO_LOWER=TRUE",
                "--spring.datasource.driver-class-name=org.h2.Driver",
                "--spring.datasource.username=sa",
                "--spring.datasource.password=",
                "--spring.jpa.hibernate.ddl-auto=create-drop",
                "--spring.rabbitmq.dynamic=false",
                "--spring.rabbitmq.listener.simple.auto-startup=false",
                "--spring.rabbitmq.listener.direct.auto-startup=false",
                "--app.audit.enabled=false",
                "--app.jwt.secret=dGVzdGUtc2VtYW5hLTMtY2hhdmUtZGVtby1zZW1wcmUtbG9uZ2E=",
                "--app.imagens.diretorio=target/e2e-images",
                "--spring.rabbitmq.host=localhost",
                "--spring.rabbitmq.username=guest",
                "--spring.rabbitmq.password=guest"
        );
    }
    @TestConfiguration(proxyBeanMethods=false)
    static class DadosE2e {
        @Bean ApplicationRunner fixtures(UsuarioRepository usuarios, CarroRepository carros, PasswordEncoder encoder, JdbcTemplate jdbc, FotoService fotos, Environment env) {
            return args->{
                if(!env.getProperty("spring.datasource.url","").startsWith("jdbc:h2:mem:loja_e2e"))throw new IllegalStateException("E2E exige banco H2 de teste.");
                TestFixtures.admin(usuarios,encoder,jdbc,"admin@e2e.local");
                Carro c=TestFixtures.carro(carros,"Corolla E2E");
                try(InputStream imagem=E2eApplication.class.getResourceAsStream("/e2e-car.jpg")){
                    if(imagem==null)throw new IllegalStateException("Foto de demonstração ausente");
                    c.definirFoto(fotos.salvar(new MockMultipartFile("foto","carro.jpg","image/jpeg",imagem)));carros.save(c);
                }
            };
        }
    }
}
