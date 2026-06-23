package cl.fjf.tienda.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;
// Clase de configuración para crear un Bean de WebClient.Builder, que nos permitirá hacer llamadas HTTP a otros microservicios
@Configuration
public class WebClientConfig {
    // Este método crea un Bean de WebClient.Builder, que es una fábrica para crear instancias de WebClient.
    @Bean
    // Al marcarlo con @Bean, Spring lo detectará y lo gestionará como un componente inyectable en otras partes de la aplicación (como en el TiendaService).
    public WebClient.Builder webClientBuilder() {
        return WebClient.builder();
    }
}