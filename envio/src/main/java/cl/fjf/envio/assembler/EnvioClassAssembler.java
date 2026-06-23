package cl.fjf.envio.assembler;

import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;
import cl.fjf.envio.controller.EnvioController;
import cl.fjf.envio.model.Envio;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@Component
public class EnvioClassAssembler implements RepresentationModelAssembler<Envio, EntityModel<Envio>> {

    @Override
    public EntityModel<Envio> toModel(Envio envio) {
        return EntityModel.of(envio,
                linkTo(methodOn(EnvioController.class).getEnvioById(envio.getIdEnvio())).withSelfRel(),
                linkTo(methodOn(EnvioController.class).getAllEnvios()).withRel("envios")); // ← Cambiado a "envios" sin espacios
    }
}