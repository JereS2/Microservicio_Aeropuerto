package cl.fjf.tienda.assembler;

import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import cl.fjf.tienda.controller.TiendaController;
import cl.fjf.tienda.model.Tienda;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;
@Component
public class TiendaClassAssembler implements RepresentationModelAssembler<Tienda , EntityModel<Tienda>> {

    @Override
    public EntityModel<Tienda> toModel(Tienda tienda){

        return EntityModel.of(tienda,
            linkTo(methodOn(TiendaController.class).getTiendaById(tienda.getId_tienda())).withRel("Obtener la tienda")
            
        );
    }

}
