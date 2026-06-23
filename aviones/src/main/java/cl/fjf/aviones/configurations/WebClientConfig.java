package cl.fjf.aviones.configurations;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

// Esta clase configura la herramienta que usamos para comunicarnos con otros microservicios.
@Configuration
public class WebClientConfig {

    // Crea y pone a disposición la herramienta para hacer peticiones HTTP a otros microservicios
    @Bean
    public WebClient.Builder webClientBuilder() {
        return WebClient.builder();
    }

}
