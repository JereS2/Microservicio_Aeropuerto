package cl.fjf.tienda.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.CollectionModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import cl.fjf.tienda.assembler.TiendaClassAssembler;
import cl.fjf.tienda.dto.TiendaResponseDTO;
import cl.fjf.tienda.model.Tienda;
import cl.fjf.tienda.service.TiendaService;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/v0/tiendas")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class TiendaController {

    private final TiendaService tiendaService;
    
    @Autowired
    private TiendaClassAssembler assembler;

    @Operation(summary = "Listar todas las tiendas", description = "Retorna todas las tiendas envueltas en HATEOAS usando el Assembler oficial del profesor")
    @GetMapping
    public ResponseEntity<CollectionModel<EntityModel<Tienda>>> getAllTiendas() {
        List<Tienda> tiendas = tiendaService.findAll();
        
        // Mapeamos de forma limpia cada objeto de la lista usando tu Assembler
        List<EntityModel<Tienda>> tiendasModel = tiendas.stream()
                .map(assembler::toModel)
                .collect(Collectors.toList());
                
        CollectionModel<EntityModel<Tienda>> collectionModel = CollectionModel.of(tiendasModel,
                linkTo(methodOn(TiendaController.class).getAllTiendas()).withSelfRel());
                
        return ResponseEntity.ok(collectionModel);
    }

    @Operation(summary = "Buscar por ID con detalle del personal", description = "Obtiene los datos integrados usando WebClient hacia el microservicio de Personal con enlaces HATEOAS")
    @GetMapping("/{id}/detalle")
    public ResponseEntity<EntityModel<TiendaResponseDTO>> getTiendaDetalle(@PathVariable Long id) {
        TiendaResponseDTO dto = tiendaService.obtenerTiendaConPersonal(id);
        
        // Si el DTO arroja un error interno simulado
        if (dto.getNombre_tienda() != null && dto.getNombre_tienda().contains("ERROR")) {
            EntityModel<TiendaResponseDTO> errorModel = EntityModel.of(dto,
                linkTo(methodOn(TiendaController.class).getTiendaDetalle(id)).withSelfRel());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorModel);
        }
        
        // Envolvemos el DTO en el EntityModel y le agregamos los links para la rúbrica
        EntityModel<TiendaResponseDTO> tiendaDetalleModel = EntityModel.of(dto,
            linkTo(methodOn(TiendaController.class).getTiendaDetalle(id)).withSelfRel(),
            linkTo(methodOn(TiendaController.class).getAllTiendas()).withRel("tiendas-lista-general")
        );
        
        return ResponseEntity.ok(tiendaDetalleModel);
    }

    @Operation(summary = "Buscar Tienda por ID", description = "Retorna una única tienda con su enlace relacional generado por el Assembler")
    @GetMapping("/{id}")
    public ResponseEntity<?> getTiendaById(@PathVariable Long id) {
        Tienda tiendaOpcional = tiendaService.findById(id);
        if (tiendaOpcional != null) {
            return new ResponseEntity<>(assembler.toModel(tiendaOpcional), HttpStatus.OK);
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Error: No existe la tienda con ID: " + id);
        }
    }

    @Operation(summary = "Crear nueva tienda", description = "Crea el registro de la tienda y le añade los links hipermedia del Assembler")
    @PostMapping
    public ResponseEntity<?> createTienda(@Valid @RequestBody Tienda tienda) {
        try {
            Tienda saved = tiendaService.save(tienda);
            return ResponseEntity.status(HttpStatus.CREATED).body(assembler.toModel(saved));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @Operation(summary = "Actualizar Tienda", description = "Modifica los datos de una tienda y responde con la estructura oficial HATEOAS")
    @PutMapping("/{id}")
    public ResponseEntity<?> updateTienda(@PathVariable Long id, @Valid @RequestBody Tienda tienda) {
        try {
            Tienda updated = tiendaService.update(id, tienda);
            if (updated != null) {
                return ResponseEntity.ok(assembler.toModel(updated));
            }
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Error: No se encontró la tienda para actualizar.");
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @Operation(summary = "Eliminar Tienda", description = "Remueve permanentemente una tienda de la base de datos por su ID")
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteTienda(@PathVariable Long id) {
        try {
            tiendaService.deleteById(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
}