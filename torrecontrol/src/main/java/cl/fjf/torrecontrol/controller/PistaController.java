package cl.fjf.torrecontrol.controller;

import cl.fjf.torrecontrol.assembler.PistaClassAssembler;
import cl.fjf.torrecontrol.client.AvionClient;
import cl.fjf.torrecontrol.client.PasajeClient;
import cl.fjf.torrecontrol.dto.AvionDTO;
import cl.fjf.torrecontrol.dto.PasajeDTO;
import cl.fjf.torrecontrol.model.Pista;
import cl.fjf.torrecontrol.service.PistaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Torre de Control", description = "Gestión de pistas de aterrizaje/despegue y consulta de microservicios externos")
@RestController
@RequestMapping("api/pistas")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class PistaController {

    private final PistaService pistaService;
    private final PistaClassAssembler assembler;
    private final AvionClient avionClient;
    private final PasajeClient pasajeClient;

    // ─────────────────────────────────────────────────────────────────────────
    // GET /api/pistas/listar
    // ─────────────────────────────────────────────────────────────────────────

    @Operation(
        summary = "Listar todas las pistas",
        description = "Retorna la lista completa de pistas del aeropuerto, cada una con su link HATEOAS 'self'."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Lista retornada exitosamente",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(value = """
                    [
                      {
                        "idPista": 1,
                        "codigoPista": "09L",
                        "longitudMetros": 3800,
                        "estadoPista": true,
                        "capacidadOperaciones": 1,
                        "_links": { "self": { "href": "http://localhost:8088/api/pistas/1" } }
                      }
                    ]
                    """)))
    })
    @GetMapping("/listar")
    public ResponseEntity<List<EntityModel<Pista>>> listarPistas() {
        List<EntityModel<Pista>> pistas = pistaService.listPistas()
                .stream()
                .map(assembler::toModel)
                .toList();
        return ResponseEntity.ok(pistas);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // GET /api/pistas/{id}
    // ─────────────────────────────────────────────────────────────────────────

    @Operation(
        summary = "Obtener pista por ID",
        description = "Busca una pista específica por su identificador."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Pista encontrada",
            content = @Content(mediaType = "text/plain",
                examples = @ExampleObject(value = "Pista encontrada: 09L — 3800 m (ID 1)"))),
        @ApiResponse(responseCode = "404", description = "No existe una pista con ese ID",
            content = @Content(mediaType = "text/plain",
                examples = @ExampleObject(value = "No se encontró una pista con ID 99.")))
    })
    @GetMapping("/{id}")
    public ResponseEntity<String> getPistaById(
            @Parameter(description = "ID de la pista a buscar", required = true, example = "1")
            @NonNull @PathVariable Long id) {
        Pista pista = pistaService.getPistaById(id);
        return ResponseEntity.ok(
            "Pista encontrada: " + pista.getCodigoPista() +
            " — " + pista.getLongitudMetros() + " m (ID " + pista.getIdPista() + ")"
        );
    }

    // ─────────────────────────────────────────────────────────────────────────
    // POST /api/pistas/crearPista
    // ─────────────────────────────────────────────────────────────────────────

    @Operation(
        summary = "Registrar una nueva pista",
        description = "Da de alta una pista en el aeropuerto. " +
                      "La longitud debe ser mínimo 800 m (normativa de aviación civil — Regla 2). " +
                      "El estadoPista se asigna automáticamente como true (operativa)."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Pista registrada correctamente",
            content = @Content(mediaType = "text/plain",
                examples = @ExampleObject(value = "Pista creada con éxito. ID: 3"))),
        @ApiResponse(responseCode = "400",
            description = "Longitud inferior a 800 m o datos inválidos (Regla 2)",
            content = @Content(mediaType = "text/plain",
                examples = @ExampleObject(
                    value = "La longitud de la pista (600 m) no cumple el mínimo operacional de 800 metros exigido por la normativa de aviación civil.")))
    })
    @PostMapping("/crearPista")
    public ResponseEntity<String> createPista(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                description = "Datos de la pista. longitudMetros debe ser >= 800.",
                required = true,
                content = @Content(mediaType = "application/json",
                    examples = @ExampleObject(value = """
                        {
                          "codigoPista": "27R",
                          "longitudMetros": 3200,
                          "capacidadOperaciones": 1
                        }
                        """)))
            @Valid @RequestBody @NonNull Pista pista) {
        Pista createdPista = pistaService.createPista(pista);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body("Pista creada con éxito. ID: " + createdPista.getIdPista());
    }

    // ─────────────────────────────────────────────────────────────────────────
    // DELETE /api/pistas/{id}
    // ─────────────────────────────────────────────────────────────────────────

    @Operation(
        summary = "Eliminar una pista",
        description = "Elimina una pista del aeropuerto. " +
                      "Solo se puede eliminar si está en mantenimiento (estadoPista = false) — Regla 1."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Pista eliminada correctamente",
            content = @Content(mediaType = "text/plain",
                examples = @ExampleObject(value = "Pista con ID 1 eliminada correctamente."))),
        @ApiResponse(responseCode = "404", description = "No existe una pista con ese ID"),
        @ApiResponse(responseCode = "409",
            description = "La pista está operativa y no puede eliminarse (Regla 1)",
            content = @Content(mediaType = "text/plain",
                examples = @ExampleObject(
                    value = "La pista con ID 1 está operativa y no puede ser eliminada. Debe ponerse en mantenimiento primero.")))
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<String> eliminarPista(
            @Parameter(description = "ID de la pista a eliminar", required = true, example = "1")
            @NonNull @PathVariable Long id) {
        pistaService.deletePista(id);
        return ResponseEntity.ok("Pista con ID " + id + " eliminada correctamente.");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // POST /api/pistas/{id}/actualizarEstado
    // ─────────────────────────────────────────────────────────────────────────

    @Operation(
        summary = "Cambiar estado de la pista (operativa ↔ mantenimiento)",
        description = "Alterna el estado de la pista.\n\n" +
                      "**Enviar a mantenimiento** (operativa → mantenimiento): verifica que el aeropuerto " +
                      "no quede sin pistas operativas — debe quedar al menos una (Regla 3).\n\n" +
                      "**Volver a operativa** (mantenimiento → operativa): siempre permitido."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Estado actualizado correctamente",
            content = @Content(mediaType = "text/plain",
                examples = @ExampleObject(value = "La pista 09L (ID 1) ahora está en mantenimiento."))),
        @ApiResponse(responseCode = "404", description = "No existe una pista con ese ID"),
        @ApiResponse(responseCode = "409",
            description = "El aeropuerto quedaría sin pistas operativas (Regla 3)",
            content = @Content(mediaType = "text/plain",
                examples = @ExampleObject(
                    value = "No se puede enviar esta pista a mantenimiento: el aeropuerto quedaría sin pistas operativas.")))
    })
    @PostMapping("/{id}/actualizarEstado")
    public ResponseEntity<String> toggleEstadoPista(
            @Parameter(description = "ID de la pista cuyo estado se quiere cambiar", required = true, example = "1")
            @NonNull @PathVariable Long id) {
        Pista updatedPista = pistaService.toggleEstadoPista(id);
        String estado = updatedPista.isEstadoPista() ? "operativa" : "en mantenimiento";
        return ResponseEntity.ok(
            "La pista " + updatedPista.getCodigoPista() + " (ID " + id + ") ahora está " + estado + "."
        );
    }

    // ─────────────────────────────────────────────────────────────────────────
    // GET /api/pistas/estado
    // ─────────────────────────────────────────────────────────────────────────

    @Operation(
        summary = "Estado operacional del aeropuerto",
        description = "Retorna cuántas pistas están operativas y cuántas en mantenimiento."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Estado retornado correctamente",
            content = @Content(mediaType = "text/plain",
                examples = @ExampleObject(value = "Pistas operativas: 3 | En mantenimiento: 1")))
    })
    @GetMapping("/estado")
    public ResponseEntity<String> estadoAeropuerto() {
        long operativas = pistaService.countPistasOperativas();
        long mantenimiento = pistaService.countPistasEnMantenimiento();
        return ResponseEntity.ok(
            "Pistas operativas: " + operativas + " | En mantenimiento: " + mantenimiento
        );
    }

    // ─────────────────────────────────────────────────────────────────────────
    // GET /api/pistas/aviones — consulta el microservicio de Aviones
    // ─────────────────────────────────────────────────────────────────────────

    @Operation(
        summary = "Consultar flota de aviones (microservicio externo)",
        description = "La torre consulta al microservicio de Aviones para ver qué aeronaves están disponibles. " +
                      "Retorna 502 si el microservicio no responde."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Flota obtenida correctamente"),
        @ApiResponse(responseCode = "502",
            description = "El microservicio de Aviones no está disponible",
            content = @Content(mediaType = "text/plain",
                examples = @ExampleObject(value = "Error al consultar la flota: Connection refused")))
    })
    @GetMapping("/aviones")
    public ResponseEntity<?> consultarFlota() {
        try {
            List<AvionDTO> aviones = avionClient.getAviones();
            if (aviones == null || aviones.isEmpty()) {
                return ResponseEntity.ok("No hay aviones disponibles en la flota en este momento.");
            }
            return ResponseEntity.ok(aviones);
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                    .body("Error al consultar la flota: " + e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Ocurrió un error inesperado al consultar la flota.");
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // GET /api/pistas/pasajes — consulta el microservicio de Pasajes
    // ─────────────────────────────────────────────────────────────────────────

    @Operation(
        summary = "Consultar pasajes activos (microservicio externo)",
        description = "La torre consulta al microservicio de Pasajes para coordinar vuelos con pasajeros embarcados. " +
                      "Retorna 502 si el microservicio no responde."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Pasajes obtenidos correctamente"),
        @ApiResponse(responseCode = "502",
            description = "El microservicio de Pasajes no está disponible",
            content = @Content(mediaType = "text/plain",
                examples = @ExampleObject(value = "Error al consultar pasajes: Connection refused")))
    })
    @GetMapping("/pasajes")
    public ResponseEntity<?> consultarPasajes() {
        try {
            List<PasajeDTO> pasajes = pasajeClient.getPasajes();
            if (pasajes == null || pasajes.isEmpty()) {
                return ResponseEntity.ok("No hay pasajes registrados en este momento.");
            }
            return ResponseEntity.ok(pasajes);
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                    .body("Error al consultar pasajes: " + e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Ocurrió un error inesperado al consultar pasajes.");
        }
    }
}
