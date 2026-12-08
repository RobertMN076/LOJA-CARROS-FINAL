package br.org.edu.ifrn.logs;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import javax.crypto.SecretKey;
import java.time.Instant;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@org.springframework.test.context.TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:loja_logs_test;MODE=MySQL;DB_CLOSE_DELAY=-1;DATABASE_TO_LOWER=TRUE",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.sql.init.mode=never",
    "spring.rabbitmq.dynamic=false",
    "spring.rabbitmq.listener.simple.auto-startup=false",
    "spring.rabbitmq.listener.direct.auto-startup=false",
    "app.jwt.secret=dGVzdGUtc2VtYW5hLTMtY2hhdmUtZGVtby1zZW1wcmUtbG9uZ2E=",
    "spring.rabbitmq.host=localhost",
    "spring.rabbitmq.username=guest",
    "spring.rabbitmq.password=guest"
})
class LogSecurityIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired SecretKey chave;

    private String token(String perfil, String issuer, Instant exp) {
        JwtEncoder encoder = new NimbusJwtEncoder(new ImmutableSecret<>(chave));
        var claims = JwtClaimsSet.builder().issuer(issuer).subject("1")
                .issuedAt(exp.minusSeconds(3600)).expiresAt(exp).claim("perfil", perfil).build();
        return "Bearer " + encoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();
    }

    @Test void exigeTokenValido() throws Exception {
        mvc.perform(get("/logs")).andExpect(status().isUnauthorized());
        mvc.perform(get("/logs").header("Authorization", "Bearer invalido")).andExpect(status().isUnauthorized());
        mvc.perform(get("/logs").header("Authorization", token("ADMIN", "outro-emissor", Instant.now().plusSeconds(300))))
                .andExpect(status().isUnauthorized());
        mvc.perform(get("/logs").header("Authorization", token("ADMIN", "carros-api", Instant.now().minusSeconds(300))))
                .andExpect(status().isUnauthorized());
    }

    @Test void clienteBloqueadoEAdminAutorizado() throws Exception {
        mvc.perform(get("/logs").header("Authorization", token("CLIENTE", "carros-api", Instant.now().plusSeconds(300))))
                .andExpect(status().isForbidden());
        mvc.perform(get("/logs").header("Authorization", token("ADMIN", "carros-api", Instant.now().plusSeconds(300))))
                .andExpect(status().isOk()).andExpect(jsonPath("$.content").isArray());
    }
}
