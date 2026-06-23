package cl.fjf.tienda.config;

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
        localServer.setUrl("http://localhost:8081");
        localServer.setDescription("Servicio Local Tienda");

        return new OpenAPI()
                .info(new Info()
                        .title("Microservicio Tienda")
                        .version("0.0.3")
                        .description("Microservicio enfocado en mantener las tiendas del sistema"))
                .servers(List.of(localServer));
    }
}