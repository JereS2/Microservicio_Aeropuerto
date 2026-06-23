package cl.fjf.aviones.assembler;

import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import cl.fjf.aviones.model.Avion;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;
import cl.fjf.aviones.controller.AvionController;

// Convierte cada avión en una respuesta con un link "self" incluido (HATEOAS).
// Esto permite que quien consume la API sepa directamente la URL para consultar ese avión.
@Component
public class AvionClassAssembler implements RepresentationModelAssembler<Avion, EntityModel<Avion>>{

    @Override
    public EntityModel<Avion> toModel(Avion av) {
        // Agrega automáticamente el link hacia el endpoint GET /api/aviones/{id}
        return EntityModel.of(av,
            linkTo(methodOn(AvionController.class).getAvionById(av.getIdAvion())).withSelfRel()
        );
    }

}
