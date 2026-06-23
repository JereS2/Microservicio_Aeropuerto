package cl.fjf.personal.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.hateoas.server.mvc.WebMvcLinkBuilder;

import cl.fjf.personal.model.Personal;
import cl.fjf.personal.service.PersonalService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/v0/personales")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class PersonalController {

    private final PersonalService personalService;

    @Operation(summary = "Listar todo el Personal", description = "Obtiene la lista completa de trabajadores con enlaces de navegación HATEOAS")
    @GetMapping
    public ResponseEntity<List<Personal>> getAllPersonales() {
        List<Personal> lista = personalService.findAll();
        for (Personal p : lista) {
            if (!p.hasLinks()) {
                p.add(linkTo(methodOn(PersonalController.class).getPersonalById(p.getIdPersonal())).withSelfRel());
            }
        }
        return ResponseEntity.ok(lista);
    }

    @Operation(summary = "Buscar Personal", description = "Obtiene un personal en base a una id otorgada con soporte hipermedia HATEOAS")
    @GetMapping("/{id}")
    public ResponseEntity<?> getPersonalById(@PathVariable Long id) {
        Optional<Personal> personalOpcional = personalService.findById(id);
        if (personalOpcional.isPresent()) {
            Personal personal = personalOpcional.get();
            if (!personal.hasLinks()) {
                personal.add(linkTo(methodOn(PersonalController.class).getPersonalById(id)).withSelfRel());
                personal.add(linkTo(methodOn(PersonalController.class).getAllPersonales()).withRel("lista-personales"));
            }
            return ResponseEntity.ok(personal);
        } else {
            return ResponseEntity.status(404).body("Error: No existe el personal con ID: " + id);
        }
    }

    @Operation(summary = "Crear nuevo Personal", description = "Registra un personal en la base de datos controlando las reglas de negocio")
    @PostMapping
    public ResponseEntity<?> createPersonal(@RequestBody Personal personal) {
        try {
            Personal savedPersonal = personalService.save(personal);
            savedPersonal.add(linkTo(methodOn(PersonalController.class).getPersonalById(savedPersonal.getIdPersonal())).withSelfRel());
            return ResponseEntity.ok(savedPersonal);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @Operation(summary = "Actualizar Personal", description = "Modifica un personal existente por su ID validando campos mínimos")
    @PutMapping("/{id}")
    public ResponseEntity<?> updatePersonal(@PathVariable Long id, @RequestBody Personal personal) {
        try {
            Personal updatedPersonal = personalService.update(id, personal);
            updatedPersonal.add(linkTo(methodOn(PersonalController.class).getPersonalById(id)).withSelfRel());
            return ResponseEntity.ok(updatedPersonal);
        } catch (RuntimeException e) {
            return ResponseEntity.status(400).body(e.getMessage());
        }
    }

    @Operation(summary = "Eliminar Personal", description = "Borra físicamente un trabajador del sistema según su identificador")
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deletePersonal(@PathVariable Long id) {
        try {
            personalService.deleteById(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.status(404).body(e.getMessage());
        }
    }
}