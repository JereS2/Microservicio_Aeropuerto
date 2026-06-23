package cl.fjf.torrecontrol.client;

import cl.fjf.torrecontrol.dto.PasajeDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;

// Se comunica con el microservicio de Pasajes para obtener los pasajes registrados.
// La URL del microservicio se configura en application.properties (pasaje.service.url).
@Component
@RequiredArgsConstructor
public class PasajeClient {

    private final WebClient.Builder webClientBuilder;

    @Value("${pasaje.service.url}")
    private String pasajeServiceUrl;

    // Llama al endpoint /allpasajes del microservicio de Pasajes y retorna los datos
    public List<PasajeDTO> getPasajes() {
        return webClientBuilder.build()
                .get()
                .uri(pasajeServiceUrl + "/allpasajes")
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<List<PasajeDTO>>() {})
                .block();
    }
}
