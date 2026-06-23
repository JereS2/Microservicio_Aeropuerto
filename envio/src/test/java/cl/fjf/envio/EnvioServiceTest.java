package cl.fjf.envio;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import cl.fjf.envio.model.Envio;
import cl.fjf.envio.repository.EnvioRepository;
import cl.fjf.envio.service.EnvioService;

@ExtendWith(MockitoExtension.class)
public class EnvioServiceTest {

    @Mock
    private EnvioRepository repository;

    @InjectMocks
    private EnvioService service;

    @Test
    void obtenerTodosLosEnvios_deberiaRetornarLista() {
        Envio envio = new Envio(1, "Internacional", "FedEx", 25500.0);
        when(repository.findAll()).thenReturn(List.of(envio));

        List<Envio> resultado = service.findAll();

        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertEquals("FedEx", resultado.get(0).getEmpresaEnvio());
        verify(repository, times(1)).findAll();
    }

    @Test
    void buscarPorId_cuandoExiste_deberiaRetornarEnvio() {
        Envio envio = new Envio(1, "Internacional", "FedEx", 25500.0);
        when(repository.findById(1)).thenReturn(Optional.of(envio));

        Envio resultado = service.findById(1);

        assertNotNull(resultado);
        assertEquals(1, resultado.getIdEnvio());
        verify(repository, times(1)).findById(1);
    }

    @Test
    void guardarEnvio_cuandoEsValido_deberiaGuardarExitosamente() {
        Envio envioEntrada = Envio.builder().tipoEnvio("Nacional").empresaEnvio("Starken").costoEnvio(5000.0).build();
        Envio envioGuardado = new Envio(1, "Nacional", "Starken", 5000.0);
        
        when(repository.save(any(Envio.class))).thenReturn(envioGuardado);

        Envio resultado = service.save(envioEntrada);

        assertNotNull(resultado);
        assertEquals(1, resultado.getIdEnvio());
        verify(repository, times(1)).save(envioEntrada);
    }
}