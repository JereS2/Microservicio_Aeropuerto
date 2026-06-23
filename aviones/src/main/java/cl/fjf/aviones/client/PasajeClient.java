package cl.fjf.aviones.client;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import cl.fjf.aviones.dto.PasajeDTO;
import lombok.RequiredArgsConstructor;

// Está en el paquete "client" porque solo hace llamadas HTTP a otro microservicio,
// no tiene lógica de negocio propia (eso va en "service").
@Component
@RequiredArgsConstructor
public class PasajeClient {

    private final WebClient.Builder webClientBuilder;

    @Value("${pasaje.service.url}") // la URL viene de application.properties
    private String pasajeServiceUrl;

    public List<PasajeDTO> listPasajes() {
        return webClientBuilder.build()
                .get()
                .uri(pasajeServiceUrl + "/allpasajes")
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<List<PasajeDTO>>() {})
                .block(); // bloquea el hilo hasta recibir la respuesta (llamada síncrona)
    }
}
