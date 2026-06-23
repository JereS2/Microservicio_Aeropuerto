package cl.fjf.pasajes.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.server.ResponseStatusException;

import cl.fjf.pasajes.dto.AvionDTO;

// Cliente HTTP que se comunica con el microservicio de aviones (puerto 8090)
@Service
public class AvionService {

    private final WebClient webClient;

    // La URL base se lee desde application.properties (avion.service.url)
    public AvionService(@Value("${avion.service.url}") String baseUrl) {
        this.webClient = WebClient.builder().baseUrl(baseUrl).build();
    }

    // Llama a GET /api/aviones/listar y retorna la lista de aviones
    public List<AvionDTO> getAviones() {
        try {
            return webClient.get()
                    .uri("/listar")
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<List<AvionDTO>>() {})
                    .block();
        } catch (WebClientResponseException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                    "Error al obtener aviones: " + ex.getStatusCode());
        } catch (RuntimeException ex) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "No se pudo conectar con el microservicio de aviones en 8090");
        }
    }

    // Llama a GET /api/aviones/{id} y retorna la información del avión
    public String getAvionById(Long id) {
        try {
            return webClient.get()
                    .uri("/" + id)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();
        } catch (WebClientResponseException.NotFound ex) {
            return "No se encontró un avión con ID " + id;
        } catch (WebClientResponseException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                    "Error al obtener avión: " + ex.getStatusCode());
        } catch (RuntimeException ex) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "No se pudo conectar con el microservicio de aviones en 8090");
        }
    }

}
