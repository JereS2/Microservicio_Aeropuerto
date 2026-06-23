package cl.fjf.torrecontrol.configurations;

import java.util.List;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// Configura la documentación Swagger del microservicio.
// Al levantar la app, la documentación queda disponible en /swagger-ui.html
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI torrecontrolOpenAPI() {
        return new OpenAPI()
                .servers(List.of(new Server().url("http://localhost:8090/api/v0/torrecontrol")))
                .info(new Info()
                        .title("Microservicio de Torre de Control")
                        .description(
                            "API REST para gestión de pistas de aterrizaje y despegue del aeropuerto. " +
                            "Incluye reglas de negocio: longitud mínima reglamentaria (800 m), " +
                            "restricción de eliminación de pistas operativas y garantía de al menos " +
                            "una pista operativa en todo momento."
                        )
                        .version("1.0.0"));
    }
}
