package br.org.edu.ifrn.carros.config;
import java.time.Clock;
import java.time.ZoneId;
import org.springframework.context.annotation.*;
@Configuration
public class HorarioConfig {
    @Bean public Clock relogioLoja() { return Clock.system(ZoneId.of("America/Fortaleza")); }
}
