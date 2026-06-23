package cl.fjf.tienda;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.hateoas.EntityModel;

import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import cl.fjf.tienda.controller.TiendaController;
import cl.fjf.tienda.model.Tienda;
import cl.fjf.tienda.service.TiendaService;
import cl.fjf.tienda.assembler.TiendaClassAssembler;

@WebMvcTest(TiendaController.class)
public class TiendaControllerTest {

    @MockitoBean
    private TiendaService servicio;

    @MockitoBean
    private TiendaClassAssembler assembler;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void listarTiendas_deberiaRetornar200() throws Exception {
        Tienda t = new Tienda();
        t.setId_tienda(1L);
        t.setNombre_tienda("bebida");
        t.setUbicacion_tienda("Santiago");
        t.setId_personal(2L);

        when(servicio.findAll()).thenReturn(List.of(t));
        when(assembler.toModel(any(Tienda.class))).thenReturn(EntityModel.of(t));

        mockMvc.perform(get("/api/v0/tiendas"))
                .andExpect(status().isOk());
    } 
}