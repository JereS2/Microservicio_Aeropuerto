package cl.fjf.aviones.controller;

import java.util.List;

import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import cl.fjf.aviones.assembler.AvionClassAssembler;
import cl.fjf.aviones.client.AvionMicroserviceClient;
import cl.fjf.aviones.client.PasajeClient;
import cl.fjf.aviones.dto.PasajeDTO;
import cl.fjf.aviones.model.Avion;
import cl.fjf.aviones.service.AvionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

// Puerta de entrada del microservicio: recibe las solicitudes HTTP y devuelve las respuestas.
// Todas las rutas comienzan con /api/aviones
@Tag(name = "Aviones", description = "Gestión del ciclo de vida de aviones y consulta de microservicios externos")
@RestController
@RequestMapping("api/aviones")
@RequiredArgsConstructor // Lombok genera el constructor e inyecta los campos final automáticamente
@CrossOrigin(origins = "*")
public class AvionController {

    // Campos final: Spring los inyecta por constructor (más seguro que @Autowired en el campo)
    private final AvionService avionService;
    private final AvionClassAssembler assembler;
    private final PasajeClient pasajeClient;
    private final AvionMicroserviceClient avionMicroserviceClient;

    // ─────────────────────────────────────────────────────────────────────────
    // GET /api/aviones/listar
    // ─────────────────────────────────────────────────────────────────────────

    @Operation(
        summary = "Listar todos los aviones",
        description = "Retorna la lista completa de aviones registrados en el sistema, " +
                      "cada uno envuelto con su link HATEOAS 'self'."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Lista retornada exitosamente",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(value = """
                    [
                      {
                        "idAvion": 1,
                        "modeloAvion": "Boeing 737",
                        "horasVuelo": 320.0,
                        "estadoAvion": true,
                        "capacidadPasajeros": 150,
                        "_links": { "self": { "href": "http://localhost:8090/api/aviones/1" } }
                      }
                    ]
                    """)))
    })
    @GetMapping("/listar")
    public ResponseEntity<List<EntityModel<Avion>>> listarAviones() {
        List<EntityModel<Avion>> aviones = avionService.listAviones()
                .stream()
                .map(assembler::toModel) // envuelve cada avión con su link "self" (HATEOAS)
                .toList();
        return ResponseEntity.ok(aviones);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // GET /api/aviones/{id}
    // Si no existe, el service lanza AvionNoEncontradoException → GlobalExceptionHandler responde 404
    // ─────────────────────────────────────────────────────────────────────────

    @Operation(
        summary = "Obtener avión por ID",
        description = "Busca un avión específico por su identificador. " +
                      "Retorna un mensaje de texto con el modelo y el ID."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Avión encontrado",
            content = @Content(mediaType = "text/plain",
                examples = @ExampleObject(value = "Avión encontrado: Boeing 737 (ID 1)"))),
        @ApiResponse(responseCode = "404", description = "No existe un avión con ese ID",
            content = @Content(mediaType = "text/plain",
                examples = @ExampleObject(value = "No se encontró un avión con ID 99.")))
    })
    @GetMapping("/{id}")
    public ResponseEntity<String> getAvionById(
            @Parameter(description = "ID del avión a buscar", required = true, example = "1")
            @NonNull @PathVariable Long id) {
        Avion avion = avionService.getAvionById(id);
        return ResponseEntity.ok("Avión encontrado: " + avion.getModeloAvion() + " (ID " + avion.getIdAvion() + ")");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // POST /api/aviones/crearAvion
    // ─────────────────────────────────────────────────────────────────────────

    @Operation(
        summary = "Registrar un nuevo avión",
        description = "Crea un avión en el sistema. " +
                      "Las horasVuelo deben ser exactamente 0 (Regla 3: el historial lo controla el sistema). " +
                      "El estadoAvion se asigna automáticamente como true (disponible)."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Avión registrado correctamente",
            content = @Content(mediaType = "text/plain",
                examples = @ExampleObject(value = "Avión creado con éxito. ID: 3"))),
        @ApiResponse(responseCode = "400",
            description = "Datos inválidos: horasVuelo distintas de 0, modelo vacío o capacidad no positiva",
            content = @Content(mediaType = "text/plain",
                examples = @ExampleObject(
                    value = "Un avión nuevo debe registrarse con 0 horas de vuelo. Se recibió: 500.0.")))
    })
    @PostMapping("/crearAvion")
    public ResponseEntity<String> createAvion(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                description = "Datos del avión a registrar. horasVuelo debe ser exactamente 0.",
                required = true,
                content = @Content(mediaType = "application/json",
                    examples = @ExampleObject(value = """
                        {
                          "modeloAvion": "Airbus A320",
                          "horasVuelo": 0,
                          "capacidadPasajeros": 180
                        }
                        """)))
            @Valid @RequestBody @NonNull Avion avion) {
        Avion createdAvion = avionService.createAvion(avion);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body("Avión creado con éxito. ID: " + createdAvion.getIdAvion());
    }

    // ─────────────────────────────────────────────────────────────────────────
    // DELETE /api/aviones/{id}
    // Si está en vuelo o no existe, el service lanza excepción → GlobalExceptionHandler responde
    // ─────────────────────────────────────────────────────────────────────────

    @Operation(
        summary = "Eliminar un avión",
        description = "Elimina un avión del sistema. " +
                      "No se puede eliminar si está en vuelo (estadoAvion = false) — Regla 1."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Avión eliminado correctamente",
            content = @Content(mediaType = "text/plain",
                examples = @ExampleObject(value = "Avión con ID 1 eliminado correctamente."))),
        @ApiResponse(responseCode = "404", description = "No existe un avión con ese ID",
            content = @Content(mediaType = "text/plain",
                examples = @ExampleObject(value = "No se encontró un avión con ID 1."))),
        @ApiResponse(responseCode = "409",
            description = "El avión está en vuelo y no puede eliminarse (Regla 1)",
            content = @Content(mediaType = "text/plain",
                examples = @ExampleObject(
                    value = "El avión con ID 1 está en vuelo y no puede ser eliminado.")))
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<String> eliminarAvion(
            @Parameter(description = "ID del avión a eliminar", required = true, example = "1")
            @NonNull @PathVariable Long id) {
        avionService.deleteAvion(id);
        return ResponseEntity.ok("Avión con ID " + id + " eliminado correctamente.");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // POST /api/aviones/{id}/actualizarEstado
    // Si viola una regla de negocio, el service lanza excepción → GlobalExceptionHandler responde
    // ─────────────────────────────────────────────────────────────────────────

    @Operation(
        summary = "Cambiar estado del avión (despachar / aterrizar)",
        description = "Alterna el estado del avión entre disponible y en vuelo.\n\n" +
                      "**Despachar** (disponible → en vuelo): verifica que la flota no haya alcanzado " +
                      "el máximo de aviones simultáneos (Regla 4).\n\n" +
                      "**Aterrizar** (en vuelo → disponible): verifica que las horas acumuladas " +
                      "no superen el límite de mantenimiento (Regla 2)."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Estado actualizado correctamente",
            content = @Content(mediaType = "text/plain",
                examples = @ExampleObject(value = "El avión con ID 1 ahora está en vuelo."))),
        @ApiResponse(responseCode = "404", description = "No existe un avión con ese ID",
            content = @Content(mediaType = "text/plain",
                examples = @ExampleObject(value = "No se encontró un avión con ID 1."))),
        @ApiResponse(responseCode = "409",
            description = "La flota ya alcanzó el máximo de aviones en vuelo (Regla 4)",
            content = @Content(mediaType = "text/plain",
                examples = @ExampleObject(
                    value = "La flota ya tiene 5 aviones en vuelo (máximo permitido: 5). " +
                            "Debe aterrizar un avión antes de despachar otro."))),
        @ApiResponse(responseCode = "422",
            description = "El avión superó el límite de horas y requiere mantenimiento (Regla 2)",
            content = @Content(mediaType = "text/plain",
                examples = @ExampleObject(
                    value = "El avión con ID 1 acumuló 1000.0 horas de vuelo (límite: 1000.0). " +
                            "Debe pasar por mantenimiento antes de ser activado.")))
    })
    @PostMapping("/{id}/actualizarEstado")
    public ResponseEntity<String> toggleEstadoAvion(
            @Parameter(description = "ID del avión cuyo estado se quiere cambiar", required = true, example = "1")
            @NonNull @PathVariable Long id) {
        Avion updatedAvion = avionService.toggleEstadoAvion(id);
        String estado = updatedAvion.isEstadoAvion() ? "disponible" : "en vuelo";
        return ResponseEntity.ok("El avión con ID " + id + " ahora está " + estado + ".");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // GET /api/aviones/contarDisponibles
    // ─────────────────────────────────────────────────────────────────────────

    @Operation(
        summary = "Contar aviones disponibles",
        description = "Retorna la cantidad de aviones con estadoAvion = true (en tierra, listos para operar)."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Conteo retornado correctamente",
            content = @Content(mediaType = "text/plain",
                examples = @ExampleObject(value = "Hay 3 aviones disponibles.")))
    })
    @GetMapping("/contarDisponibles")
    public ResponseEntity<String> contarAvionesDisponibles() {
        long disponibles = avionService.countAvionesDisponibles();
        return ResponseEntity.ok("Hay " + disponibles + " aviones disponibles.");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // GET /api/aviones/pasajes — consulta el microservicio de Pasajes
    // ─────────────────────────────────────────────────────────────────────────

    @Operation(
        summary = "Listar pasajes del microservicio externo",
        description = "Se conecta al microservicio de Pasajes y retorna todos los pasajes disponibles. " +
                      "Si el microservicio no responde, retorna 502."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Pasajes obtenidos correctamente",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(value = """
                    [
                      {
                        "idPasaje": 1,
                        "origenPasaje": "Santiago",
                        "destinoPasaje": "Lima",
                        "precioPasaje": 150000,
                        "clase": "Económica",
                        "fechaPasaje": "2026-07-15",
                        "cantidadPasajes": 2,
                        "estadoPasaje": true
                      }
                    ]
                    """))),
        @ApiResponse(responseCode = "502",
            description = "El microservicio de Pasajes no está disponible",
            content = @Content(mediaType = "text/plain",
                examples = @ExampleObject(value = "Error al obtener pasajes: Connection refused"))),
        @ApiResponse(responseCode = "500", description = "Error interno inesperado",
            content = @Content(mediaType = "text/plain",
                examples = @ExampleObject(value = "Ocurrió un error inesperado al consultar pasajes.")))
    })
    @GetMapping("/pasajes")
    public ResponseEntity<?> listarPasajes() {
        try {
            List<PasajeDTO> pasajes = pasajeClient.listPasajes();
            if (pasajes == null || pasajes.isEmpty()) {
                return ResponseEntity.ok("No hay pasajes disponibles en este momento.");
            }
            return ResponseEntity.ok(pasajes);
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                    .body("Error al obtener pasajes: " + e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Ocurrió un error inesperado al consultar pasajes.");
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // GET /api/aviones/remoto/listar — consulta el microservicio externo de Aviones
    // ─────────────────────────────────────────────────────────────────────────

    @Operation(
        summary = "Listar aviones del microservicio externo",
        description = "Se conecta al microservicio externo de Aviones y retorna su lista. " +
                      "Si el microservicio no responde, retorna 502."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Lista de aviones remotos obtenida correctamente",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(value = """
                    [
                      {
                        "idAvion": 10,
                        "modeloAvion": "Boeing 777",
                        "horasVuelo": 450.0,
                        "estadoAvion": true,
                        "capacidadPasajeros": 300
                      }
                    ]
                    """))),
        @ApiResponse(responseCode = "502",
            description = "El microservicio externo de Aviones no está disponible",
            content = @Content(mediaType = "text/plain",
                examples = @ExampleObject(
                    value = "Error al conectar con el microservicio de avión: Connection refused"))),
        @ApiResponse(responseCode = "500", description = "Error interno inesperado",
            content = @Content(mediaType = "text/plain",
                examples = @ExampleObject(
                    value = "Ocurrió un error inesperado al consultar el microservicio de avión.")))
    })
    @GetMapping("/remoto/listar")
    public ResponseEntity<?> listarAvionesRemotos() {
        try {
            List<Avion> aviones = avionMicroserviceClient.getAvionesDesdeMicroservicio();
            if (aviones == null || aviones.isEmpty()) {
                return ResponseEntity.ok("No hay aviones remotos disponibles.");
            }
            return ResponseEntity.ok(aviones);
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                    .body("Error al conectar con el microservicio de avión: " + e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Ocurrió un error inesperado al consultar el microservicio de avión.");
        }
    }
}
