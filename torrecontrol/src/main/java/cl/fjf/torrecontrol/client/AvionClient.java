package cl.fjf.torrecontrol.client;

import cl.fjf.torrecontrol.dto.AvionDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;

// Se comunica con el microservicio de Aviones para obtener la lista de aeronaves.
// La URL del microservicio se configura en application.properties (avion.service.url).
@Component
@RequiredArgsConstructor
public class AvionClient {

    private final WebClient.Builder webClientBuilder;

    @Value("${avion.service.url}")
    private String avionServiceUrl;

    // Llama al endpoint /listar del microservicio de Aviones y retorna los datos
    public List<AvionDTO> getAviones() {
        return webClientBuilder.build()
                .get()
                .uri(avionServiceUrl + "/listar")
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<List<AvionDTO>>() {})
                .block();
    }
}
