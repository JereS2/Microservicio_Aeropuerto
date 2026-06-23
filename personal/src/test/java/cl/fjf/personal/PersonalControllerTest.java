package cl.fjf.personal;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import cl.fjf.personal.controller.PersonalController;
import cl.fjf.personal.model.Personal;
import cl.fjf.personal.service.PersonalService;

@WebMvcTest(PersonalController.class)
public class PersonalControllerTest {

    @MockitoBean
    private PersonalService servicio;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objMapper;

    // PRUEBA 1: El ejemplo del profesor (GET Listar)
    @Test
    void listarPersonales_deberiaRetornar200() throws Exception{
        Personal p = new Personal();
        p.setTipoPersonal("Bebida de 3 litros");
        p.setIdPersonal(1L);
        p.setNombre("bebida");
        p.setEdad(1000);

        when(servicio.findAll()).thenReturn(List.of(p));

        mockMvc.perform(get("/api/v0/personales"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idPersonal").value(1))
                .andExpect(jsonPath("$[0].nombre").value("bebida"));
    }

    // PRUEBA 2: Buscar por ID que NO existe (Debería dar 404)
    @Test
    void buscarPersonalInexistente_deberiaRetornar404() throws Exception {
        when(servicio.findById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/v0/personales/99"))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Error: No existe el personal con ID: 99"));
    }
}