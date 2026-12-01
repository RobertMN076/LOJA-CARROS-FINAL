package br.org.edu.ifrn.carros.config;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;

@Configuration
public class JwtConfig {

    @Bean
    public SecretKey jwtKey(@Value("${app.jwt.secret}") String segredoJwtConfigurado) {
        byte[] chaveDecodificada;
        try {
            chaveDecodificada = Base64.getDecoder().decode(segredoJwtConfigurado);
        } catch (IllegalArgumentException erroCapturado) {
            throw new IllegalStateException("JWT_SECRET inválido.", erroCapturado);
        }
        if (chaveDecodificada.length < 32) {
            throw new IllegalStateException(
                    "JWT_SECRET deve conter pelo menos 32 bytes.");
        }
        return new SecretKeySpec(chaveDecodificada, "HmacSHA256");
    }
    @Bean
    public JwtEncoder jwtEncoder(SecretKey chaveAssinatura) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(chaveAssinatura));
    }
    @Bean
    public JwtDecoder jwtDecoder(SecretKey chaveAssinatura) {
        NimbusJwtDecoder decodificadorToken = NimbusJwtDecoder
                .withSecretKey(chaveAssinatura)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();

        decodificadorToken.setJwtValidator(
                JwtValidators.createDefaultWithIssuer("carros-api"));
        return decodificadorToken;
    }
}
