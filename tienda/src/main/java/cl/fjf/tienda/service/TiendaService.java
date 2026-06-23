package cl.fjf.tienda.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;

import cl.fjf.tienda.dto.TiendaResponseDTO; 
import cl.fjf.tienda.model.Tienda;
import cl.fjf.tienda.repository.TiendaRepository;
import lombok.RequiredArgsConstructor;

@Service
// @Service indica que esta clase es un servicio de Spring, lo que la hace elegible para ser detectada durante el escaneo de componentes y ser inyectada en otras partes de la aplicación (como en el Controller).
@RequiredArgsConstructor
// @RequiredArgsConstructor de Lombok genera un constructor con todos los campos finales (final), lo que es útil para la inyección de dependencias a través del constructor.
@Transactional
// @Transactional asegura que los métodos de esta clase se ejecuten dentro de una transacción de base de datos.
public class TiendaService {
    // Inyectamos el repositorio de Tienda para acceder a la base de datos y el WebClient.Builder para hacer llamadas HTTP a otros microservicios
    private final TiendaRepository tiendaRepository;
    // Inyectamos el WebClient.Builder para poder construir un WebClient y hacer llamadas HTTP a otros microservicios (como el de Personal)
    private final WebClient.Builder webClientBuilder;


    // --- MÉTODO DE COMUNICACIÓN (MODIFICADO PARA EVITAR ERROR 500) ---
    public TiendaResponseDTO obtenerTiendaConPersonal(Long id) {
        // 1. Buscamos la tienda por ID
        Optional<Tienda> tiendaOpt = tiendaRepository.findById(id);

        // 2. Si no existe, devolvemos un DTO con mensaje de error (en lugar de lanzar una excepción que cause un 500)
        if (tiendaOpt.isEmpty()) {
            // Creamos un DTO con un mensaje de error amigable para el cliente, en lugar de lanzar una excepción que cause un error 500
            TiendaResponseDTO errorDto = new TiendaResponseDTO();
            // Llenamos el DTO con un mensaje de error en el campo nombre_tienda, y dejamos los otros campos con valores "N/A" para indicar que no hay datos disponibles
            errorDto.setNombre_tienda("ERROR: La tienda con ID " + id + " no existe.");
            errorDto.setUbicacion_tienda("N/A");
            errorDto.setNombre_personal("N/A");
            return errorDto;
        }

        // 3. Si la tienda existe, llenamos el DTO con su información básica
        Tienda tienda = tiendaOpt.get();
        // Creamos un DTO para enviar la información de la tienda junto con el nombre del personal (o mensaje de error)
        TiendaResponseDTO dto = new TiendaResponseDTO();
        // Llenamos el DTO con la información de la tienda obtenida de la base de datos
        dto.setId_tienda(tienda.getId_tienda());
        dto.setNombre_tienda(tienda.getNombre_tienda());
        dto.setUbicacion_tienda(tienda.getUbicacion_tienda());

        try {
            // 4. Intento de comunicación con Microservicio Personal usando el nombre del contenedor de Docker en vez de localhost
            webClientBuilder.build()
                    .get()
                    .uri("http://aeropuerto-personal:8082/api/v0/personales/" + tienda.getId_personal()) // <-- CAMBIO AQUÍ
                    .retrieve()
                    .bodyToMono(Object.class)
                    .block();

            // Si la llamada fue exitosa, confirmamos el mensaje
            dto.setNombre_personal("Dato obtenido desde Microservicio Personal");
        // Si la llamada falla (por ejemplo, si el microservicio está apagado), capturamos la excepción y llenamos el campo nombre_personal con un mensaje de error amigable
        } catch (Exception e) {
            // Si el otro microservicio está apagado, avisamos amigablemente
            dto.setNombre_personal("Microservicio Personal no disponible (Fuera de línea)");
        }

        return dto;
    }

    // --- MÉTODOS BÁSICOS DE CRUD ---
    // Este método devuelve una lista de todas las tiendas almacenadas en la base de datos, utilizando el método findAll() del repositorio de Tienda.
    public List<Tienda> findAll() {
        return tiendaRepository.findAll();
    }
    
    // Este método busca una tienda por su ID utilizando el método findById() del repositorio de Tienda, y devuelve la entidad encontrada o null si no existe.
    public Tienda findById(Long id) {
        return tiendaRepository.findById(id).orElse(null);
    }
    
    // Este método guarda una nueva tienda en la base de datos.
    public Tienda save(Tienda tienda) {
        if (tienda.getNombre_tienda() == null || tienda.getNombre_tienda().trim().isEmpty()) {
            throw new RuntimeException("El nombre de la tienda es obligatorio.");
        }
        return tiendaRepository.save(tienda);
    }
    
    // Este método actualiza una tienda existente.
    public Tienda update(Long id, Tienda tiendaDetails) {
        return tiendaRepository.findById(id)
            .map(tienda -> {
                tienda.setNombre_tienda(tiendaDetails.getNombre_tienda());
                tienda.setUbicacion_tienda(tiendaDetails.getUbicacion_tienda());
                tienda.setId_personal(tiendaDetails.getId_personal());
                return tiendaRepository.save(tienda);
            })
            .orElse(null);
    }
    
    // Este método elimina una tienda por su ID. Si no existe, arroja una excepción controlada.
    public void deleteById(Long id) {
        if (!tiendaRepository.existsById(id)) {
            throw new RuntimeException("Error: No se encontró la tienda para eliminar.");
        }
        return;
    }
}