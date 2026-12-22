package br.ufpi.ufpi_connect_backend.config;

import java.time.Clock;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Fonte única do instante "agora" do backend. Os testes substituem este relógio
 * para verificar os limites de vigência com um instante controlado.
 */
@Configuration
public class RelogioConfig {

    @Bean
    public Clock relogio() {
        return Clock.systemUTC();
    }
}
