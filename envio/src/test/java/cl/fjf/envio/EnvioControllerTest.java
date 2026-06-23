package cl.fjf.envio;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.hateoas.EntityModel;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cl.fjf.envio.controller.EnvioController;
import cl.fjf.envio.model.Envio;
import cl.fjf.envio.service.EnvioService;
import cl.fjf.envio.assembler.EnvioClassAssembler;

@WebMvcTest(EnvioController.class)
public class EnvioControllerTest {

    @MockBean
    private EnvioService service;

    @MockBean
    private EnvioClassAssembler assembler;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void listarEnvios_deberiaRetornar200() throws Exception {
        Envio e = new Envio(1, "Internacional", "FedEx", 25500.0);

        when(service.findAll()).thenReturn(List.of(e));
        when(assembler.toModel(any(Envio.class))).thenReturn(EntityModel.of(e));

        mockMvc.perform(get("/api/v0/envios"))
                .andExpect(status().isOk());
    }
}