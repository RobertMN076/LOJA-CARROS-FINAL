package br.org.edu.ifrn.carros.config;

import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

import java.util.List;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity segurancaHttp)
            throws Exception {

        JwtAuthenticationConverter conversorAcessos = new JwtAuthenticationConverter();

        conversorAcessos.setJwtGrantedAuthoritiesConverter(jwtAnalisado -> {
            String perfilAcesso = jwtAnalisado.getClaimAsString("perfil");

            if (!"ADMIN".equals(perfilAcesso) && !"CLIENTE".equals(perfilAcesso)) {
                return List.of();
            }

            return List.of(new SimpleGrantedAuthority("ROLE_" + perfilAcesso));
        });

        return segurancaHttp
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(politicaSessao ->
                        politicaSessao.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(politicaAutorizacao -> politicaAutorizacao
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers("/error").permitAll()

                        .requestMatchers(HttpMethod.POST,
                                "/auth/login", "/usuarios").permitAll()

                        .requestMatchers(HttpMethod.GET,
                                "/carros", "/carros/*", "/carros/*/foto").permitAll()

                        .requestMatchers(HttpMethod.GET, "/test-drives/disponibilidade", "/test-drives/meus").hasRole("CLIENTE")
                        .requestMatchers(HttpMethod.POST, "/test-drives").hasRole("CLIENTE")
                        .requestMatchers(HttpMethod.GET, "/test-drives").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/test-drives/*").hasAnyRole("ADMIN", "CLIENTE")
                        .requestMatchers(HttpMethod.PATCH, "/test-drives/*/cancelar").hasAnyRole("ADMIN", "CLIENTE")
                        .requestMatchers(HttpMethod.PATCH, "/test-drives/*/realizar").hasRole("ADMIN")
                        .requestMatchers("/test-drives/**").denyAll()

                        .requestMatchers(
                                "/carros/**",
                                "/usuarios/**",
                                "/vendas/**",
                                "/contabilidade/**",
                                "/adm/**"
                        ).hasRole("ADMIN")

                        .anyRequest().denyAll()
                )
                .oauth2ResourceServer(configuracaoOauth ->
                        configuracaoOauth.jwt(jwtAnalisado ->
                                jwtAnalisado.jwtAuthenticationConverter(conversorAcessos)))
                .build();
    }
}
