package cl.fjf.torrecontrol.assembler;

import cl.fjf.torrecontrol.controller.PistaController;
import cl.fjf.torrecontrol.model.Pista;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

// Convierte cada pista en una respuesta con un link "self" incluido (HATEOAS).
// Esto permite que quien consume la API sepa directamente la URL para consultar esa pista.
@Component
public class PistaClassAssembler implements RepresentationModelAssembler<Pista, EntityModel<Pista>> {

    @Override
    public EntityModel<Pista> toModel(Pista pista) {
        // Agrega automáticamente el link hacia el endpoint GET /api/pistas/{id}
        return EntityModel.of(pista,
            linkTo(methodOn(PistaController.class).getPistaById(pista.getIdPista())).withSelfRel()
        );
    }
}


