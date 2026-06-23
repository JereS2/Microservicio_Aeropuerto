package cl.fjf.torrecontrol.configurations;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

// Configura la herramienta que usamos para comunicarnos con otros microservicios via HTTP.
@Configuration
public class WebClientConfig {

    // Pone a disposición de toda la aplicación un cliente HTTP reutilizable
    @Bean
    public WebClient.Builder webClientBuilder() {
        return WebClient.builder();
    }
}
