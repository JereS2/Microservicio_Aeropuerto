package cl.fjf.aviones.configurations;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;

// Configura la documentación Swagger del microservicio.
// Al levantar la app, la documentación queda disponible en /swagger-ui.html
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI avionesOpenAPI() {
        return new OpenAPI()
                .servers(List.of(new Server().url("http://localhost:8090/api/v0/aviones")))
                .info(new Info()
                        .title("Microservicio de Aviones")
                        .description(
                            "API REST para gestión del ciclo de vida de aviones. " +
                            "Incluye reglas de negocio: límite de horas de vuelo, " +
                            "cupo máximo de flota activa y restricciones de eliminación."
                        )
                        .version("1.0.0"));
    }
}
