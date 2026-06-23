package cl.fjf.envio.controller;

import java.util.List;
import java.util.stream.Collectors;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import cl.fjf.envio.assembler.EnvioClassAssembler;
import cl.fjf.envio.model.Envio;
import cl.fjf.envio.service.EnvioService;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@RestController
@RequestMapping("/api/v0/envios")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class EnvioController {

    private final EnvioService service;
    private final EnvioClassAssembler assembler;

    @Operation(summary = "Listar todos los envíos", description = "Retorna todos los envíos envueltos en HATEOAS usando el Assembler")
    @GetMapping
    public ResponseEntity<CollectionModel<EntityModel<Envio>>> getAllEnvios() {
        List<Envio> envios = service.findAll();
        List<EntityModel<Envio>> models = envios.stream().map(assembler::toModel).collect(Collectors.toList());
        CollectionModel<EntityModel<Envio>> collection = CollectionModel.of(models,
                linkTo(methodOn(EnvioController.class).getAllEnvios()).withSelfRel());
        return ResponseEntity.ok(collection);
    }

    @Operation(summary = "Buscar Envío por ID", description = "Retorna un único envío con su enlace relacional")
    @GetMapping("/{id}")
    public ResponseEntity<?> getEnvioById(@PathVariable Integer id) {
        Envio e = service.findById(id);
        if (e != null) return ResponseEntity.ok(assembler.toModel(e));
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Error: No existe el envío con ID: " + id);
    }

    @Operation(summary = "Crear nuevo envío", description = "Crea el registro y le añade los links hipermedia")
    @PostMapping
    public ResponseEntity<?> createEnvio(@Valid @RequestBody Envio envio) {
        try {
            Envio saved = service.save(envio);
            return ResponseEntity.status(HttpStatus.CREATED).body(assembler.toModel(saved));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @Operation(summary = "Actualizar Envío", description = "Modifica los datos de un envío y responde con HATEOAS")
    @PutMapping("/{id}")
    public ResponseEntity<?> updateEnvio(@PathVariable Integer id, @Valid @RequestBody Envio envio) {
        try {
            Envio updated = service.update(id, envio);
            if (updated != null) return ResponseEntity.ok(assembler.toModel(updated));
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Error: No se encontró el envío.");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @Operation(summary = "Eliminar Envío", description = "Remueve permanentemente un envío de la base de datos")
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteEnvio(@PathVariable Integer id) {
        try {
            service.deleteById(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
}