package cl.fjf.aviones.client;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import cl.fjf.aviones.model.Avion;
import lombok.RequiredArgsConstructor;

// Está en el paquete "client" porque solo hace llamadas HTTP a otro microservicio,
// no tiene lógica de negocio propia (eso va en "service").
@Component
@RequiredArgsConstructor
public class AvionMicroserviceClient {

    private final WebClient.Builder webClientBuilder;

    @Value("${avion.service.url}") // la URL viene de application.properties
    private String avionServiceUrl;

    public List<Avion> getAvionesDesdeMicroservicio() {
        return webClientBuilder.build()
                .get()
                .uri(avionServiceUrl + "/listar")
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<List<Avion>>() {})
                .block(); // bloquea el hilo hasta recibir la respuesta (llamada síncrona)
    }
}
