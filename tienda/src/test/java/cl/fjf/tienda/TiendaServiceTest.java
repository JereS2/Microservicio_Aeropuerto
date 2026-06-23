package cl.fjf.tienda;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import cl.fjf.tienda.model.Tienda;
import cl.fjf.tienda.repository.TiendaRepository;
import cl.fjf.tienda.service.TiendaService;

@ExtendWith(MockitoExtension.class)
public class TiendaServiceTest {

    @Mock
    private TiendaRepository repositorio;

    @InjectMocks
    private TiendaService servicio;

    @Test
    void listarTiendas_deberiaRetornarListaTiendas() {
        Tienda t = new Tienda();
        t.setId_tienda(1L);
        t.setNombre_tienda("bebida");
        t.setUbicacion_tienda("Santiago");
        t.setId_personal(2L);

        when(repositorio.findAll()).thenReturn(List.of(t));

        List<Tienda> lista = servicio.findAll();

        assertEquals(1, lista.size());
        assertEquals("bebida", lista.get(0).getNombre_tienda());
        verify(repositorio, times(1)).findAll();
    }
}