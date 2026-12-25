package ar.edu.uade.municipio.config;

import java.time.Clock;
import java.time.ZoneId;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RelojConfig {

    /** Las fechas que ve la app son las del municipio, no las del servidor. */
    @Bean
    Clock reloj() {
        return Clock.system(ZoneId.of("Europe/Madrid"));
    }
}
