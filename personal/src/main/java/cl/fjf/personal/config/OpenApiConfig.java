package cl.fjf.personal.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI apiInfo() {
        // Apuntamos directo al puerto del microservicio para saltarnos el bloqueo del Gateway
        Server localServer = new Server();
        localServer.setUrl("http://localhost:8082");
        localServer.setDescription("Servicio Local Personal");

        return new OpenAPI()
                .info(new Info()
                        .title("Microservicio Personal")
                        .version("0.0.3")
                        .description("Microservicio enfocado en mantener el personal del sistema"))
                .servers(List.of(localServer));
    }
}