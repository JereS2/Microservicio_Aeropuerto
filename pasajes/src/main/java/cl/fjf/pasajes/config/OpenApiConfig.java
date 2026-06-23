package cl.fjf.pasajes.config;

import java.util.List;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// Configura la documentación Swagger del microservicio.
// Al levantar la app, la documentación queda disponible en /swagger-ui.html
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI pasajesOpenAPI() {
        return new OpenAPI()
                .servers(List.of(new Server().url("http://localhost:8090/api/v0/pasajes")))
                .info(new Info()
                        .title("Microservicio de Pasajes")
                        .description("API REST para gestión de pasajes aéreos. Permite crear, consultar, " +
                                "filtrar y administrar el estado de venta de pasajes. " +
                                "Se integra con el microservicio de Aviones (puerto 8084).")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("FJF Pasajes")
                                .email("maximilian.jere707@gmail.com")));
    }

}
