package cl.fjf.pasajes.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import cl.fjf.pasajes.dto.AvionDTO;
import cl.fjf.pasajes.dto.PasajeRequestDTO;
import cl.fjf.pasajes.dto.PasajeResponseDTO;
import cl.fjf.pasajes.service.AvionService;
import cl.fjf.pasajes.service.PasajeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

// Puerta de entrada del microservicio: recibe las solicitudes HTTP y devuelve las respuestas.
// Todas las rutas comienzan con /api/pasajes
@RestController
@RequestMapping("/api/pasajes")
@Tag(name = "Pasajes", description = "Gestión de pasajes aéreos: CRUD, filtros y cambio de estado de venta")
public class PasajeController {

    private final PasajeService pasajeService;
    private final AvionService avionService;

    public PasajeController(PasajeService pasajeService, AvionService avionService) {
        this.pasajeService = pasajeService;
        this.avionService = avionService;
    }

    @Operation(summary = "Listar todos los pasajes",
               description = "Retorna la lista completa de pasajes registrados, tanto disponibles como vendidos.")
    @ApiResponse(responseCode = "200", description = "Lista obtenida correctamente (puede estar vacía)")
    @GetMapping("/allpasajes")
    public List<PasajeResponseDTO> getAllPasajes() {
        return pasajeService.getAllPasajes();
    }

    @Operation(summary = "Obtener pasaje por ID",
               description = "Busca un pasaje específico por su identificador único.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Pasaje encontrado",
            content = @Content(schema = @Schema(implementation = PasajeResponseDTO.class),
                examples = @ExampleObject(value = """
                    {
                      "idPasaje": 1,
                      "origenPasaje": "Santiago",
                      "destinoPasaje": "Lima",
                      "precioPasaje": 150000,
                      "clase": "Economica",
                      "fechaPasaje": "2025-09-15",
                      "cantidadPasajes": 1,
                      "estadoPasaje": false
                    }"""))),
        @ApiResponse(responseCode = "404", description = "No existe un pasaje con ese ID",
            content = @Content(examples = @ExampleObject(value = """
                    {
                      "timestamp": "2025-06-22T10:00:00",
                      "status": 404,
                      "error": "Not Found",
                      "mensaje": "Pasaje no encontrado con id: 99"
                    }""")))
    })
    @GetMapping("/{id}")
    public PasajeResponseDTO getPasajeById(
            @Parameter(description = "ID del pasaje", example = "1", required = true)
            @PathVariable Long id) {
        return pasajeService.getPasajeById(id);
    }

    @Operation(summary = "Crear un nuevo pasaje",
               description = "Registra un pasaje aéreo. La fecha debe ser posterior a hoy. El estado inicial siempre es 'disponible' (false).")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Pasaje creado exitosamente",
            content = @Content(schema = @Schema(implementation = PasajeResponseDTO.class),
                examples = @ExampleObject(value = """
                    {
                      "idPasaje": 5,
                      "origenPasaje": "Santiago",
                      "destinoPasaje": "Buenos Aires",
                      "precioPasaje": 80000,
                      "clase": "Ejecutiva",
                      "fechaPasaje": "2025-10-01",
                      "cantidadPasajes": 2,
                      "estadoPasaje": false
                    }"""))),
        @ApiResponse(responseCode = "400", description = "Datos inválidos: campo vacío, precio negativo o fecha pasada/hoy",
            content = @Content(examples = @ExampleObject(value = """
                    {
                      "timestamp": "2025-06-22T10:00:00",
                      "status": 400,
                      "error": "Bad Request",
                      "mensaje": "La fecha del pasaje no puede ser anterior a hoy"
                    }""")))
    })
    @PostMapping("/createpasaje")
    public ResponseEntity<PasajeResponseDTO> createPasaje(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                description = "Datos del pasaje a crear. No incluir idPasaje ni estadoPasaje.",
                required = true,
                content = @Content(examples = @ExampleObject(value = """
                    {
                      "origenPasaje": "Santiago",
                      "destinoPasaje": "Buenos Aires",
                      "precioPasaje": 80000,
                      "clase": "Ejecutiva",
                      "fechaPasaje": "2025-10-01",
                      "cantidadPasajes": 2
                    }""")))
            @Validated @RequestBody PasajeRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(pasajeService.createPasaje(dto));
    }

    @Operation(summary = "Eliminar pasaje por ID",
               description = "Elimina un pasaje solo si está en estado disponible (no vendido). Un pasaje ya vendido no puede eliminarse.")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Pasaje eliminado correctamente"),
        @ApiResponse(responseCode = "404", description = "No existe un pasaje con ese ID",
            content = @Content(examples = @ExampleObject(value = """
                    {
                      "timestamp": "2025-06-22T10:00:00",
                      "status": 404,
                      "error": "Not Found",
                      "mensaje": "Pasaje no encontrado con id: 99"
                    }"""))),
        @ApiResponse(responseCode = "409", description = "El pasaje ya fue vendido y no puede eliminarse",
            content = @Content(examples = @ExampleObject(value = """
                    {
                      "timestamp": "2025-06-22T10:00:00",
                      "status": 409,
                      "error": "Conflict",
                      "mensaje": "El pasaje con id 3 ya fue vendido y no puede modificarse"
                    }""")))
    })
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePasajeById(
            @Parameter(description = "ID del pasaje a eliminar", example = "1", required = true)
            @PathVariable Long id) {
        pasajeService.deletePasajeById(id);
    }

    @Operation(summary = "Contar total de pasajes",
               description = "Retorna el número total de pasajes registrados en la base de datos.")
    @ApiResponse(responseCode = "200", description = "Total de pasajes",
        content = @Content(examples = @ExampleObject(value = "12")))
    @GetMapping("/countpasajes")
    public Long countPasajes() {
        return pasajeService.countPasajes();
    }

    @Operation(summary = "Marcar pasaje como vendido",
               description = "Cambia el estado del pasaje de disponible (false) a vendido (true). Esta operación es irreversible.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Estado actualizado a vendido",
            content = @Content(schema = @Schema(implementation = PasajeResponseDTO.class),
                examples = @ExampleObject(value = """
                    {
                      "idPasaje": 1,
                      "origenPasaje": "Santiago",
                      "destinoPasaje": "Lima",
                      "precioPasaje": 150000,
                      "clase": "Economica",
                      "fechaPasaje": "2025-09-15",
                      "cantidadPasajes": 1,
                      "estadoPasaje": true
                    }"""))),
        @ApiResponse(responseCode = "404", description = "No existe un pasaje con ese ID",
            content = @Content(examples = @ExampleObject(value = """
                    {
                      "timestamp": "2025-06-22T10:00:00",
                      "status": 404,
                      "error": "Not Found",
                      "mensaje": "Pasaje no encontrado con id: 99"
                    }"""))),
        @ApiResponse(responseCode = "409", description = "El pasaje ya fue vendido previamente",
            content = @Content(examples = @ExampleObject(value = """
                    {
                      "timestamp": "2025-06-22T10:00:00",
                      "status": 409,
                      "error": "Conflict",
                      "mensaje": "El pasaje con id 1 ya fue vendido y no puede modificarse"
                    }""")))
    })
    @PatchMapping("/{id}/toggle")
    public PasajeResponseDTO togglePasaje(
            @Parameter(description = "ID del pasaje a marcar como vendido", example = "1", required = true)
            @PathVariable Long id) {
        return pasajeService.togglePasaje(id);
    }

    @Operation(summary = "Buscar pasajes por origen y destino",
               description = "Filtra pasajes por ciudad de origen y destino. La búsqueda no distingue mayúsculas de minúsculas.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Lista de pasajes que coinciden (puede estar vacía)")
    })
    @GetMapping("/buscar")
    public List<PasajeResponseDTO> findByOrigenAndDestino(
            @Parameter(description = "Ciudad de origen", example = "Santiago", required = true)
            @RequestParam String origen,
            @Parameter(description = "Ciudad de destino", example = "Lima", required = true)
            @RequestParam String destino) {
        return pasajeService.findByOrigenAndDestino(origen, destino);
    }

    @Operation(summary = "Buscar pasajes por fecha",
               description = "Retorna todos los pasajes programados para una fecha específica.")
    @ApiResponse(responseCode = "200", description = "Lista de pasajes en esa fecha (puede estar vacía)")
    @GetMapping("/fecha")
    public List<PasajeResponseDTO> findByFecha(
            @Parameter(description = "Fecha de viaje en formato ISO (yyyy-MM-dd)", example = "2025-09-15", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        return pasajeService.findByFecha(fecha);
    }

    @Operation(summary = "Buscar pasajes por clase",
               description = "Filtra pasajes por clase de vuelo. Valores válidos: Economica, Ejecutiva, Primera Clase.")
    @ApiResponse(responseCode = "200", description = "Lista de pasajes de esa clase (puede estar vacía)")
    @GetMapping("/clase/{clase}")
    public List<PasajeResponseDTO> findByClase(
            @Parameter(description = "Clase del pasaje", example = "Economica",
                       schema = @Schema(allowableValues = {"Economica", "Ejecutiva", "Primera Clase"}))
            @PathVariable String clase) {
        return pasajeService.findByClase(clase);
    }

    @Operation(summary = "Listar aviones disponibles",
               description = "Consulta la lista de aviones al microservicio de Aviones (puerto 8090).")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Lista de aviones obtenida correctamente"),
        @ApiResponse(responseCode = "502", description = "Error de comunicación con el microservicio de aviones"),
        @ApiResponse(responseCode = "503", description = "Microservicio de aviones no disponible")
    })
    @GetMapping("/aviones")
    public List<AvionDTO> getAviones() {
        return avionService.getAviones();
    }

    @Operation(summary = "Obtener avión por ID",
               description = "Consulta un avión específico al microservicio de Aviones (puerto 8090).")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Datos del avión en formato texto"),
        @ApiResponse(responseCode = "404", description = "No existe un avión con ese ID en el microservicio de aviones"),
        @ApiResponse(responseCode = "502", description = "Error de comunicación con el microservicio de aviones")
    })
    @GetMapping("/aviones/{id}")
    public String getAvionById(
            @Parameter(description = "ID del avión en el microservicio de aviones", example = "1", required = true)
            @PathVariable Long id) {
        return avionService.getAvionById(id);
    }

}
