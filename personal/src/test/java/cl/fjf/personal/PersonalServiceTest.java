package cl.fjf.personal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import cl.fjf.personal.model.Personal;
import cl.fjf.personal.repository.PersonalRepository;
import cl.fjf.personal.service.PersonalService;

@ExtendWith(MockitoExtension.class)
public class PersonalServiceTest {

    @Mock
    private PersonalRepository repositorio;

    @InjectMocks
    private PersonalService servicio;

    // PRUEBA 1: El ejemplo del profesor (Listar)
    @Test
    void listarPersonales_deberiaRetornarListaPersonales(){
        Personal p = new Personal();
        p.setTipoPersonal("Bebida de 3 litros");
        p.setIdPersonal(1L);
        p.setNombre("bebida");
        p.setEdad(1000);

        when(repositorio.findAll()).thenReturn(List.of(p));

        List<Personal> lista = servicio.findAll();

        assertEquals(1, lista.size());
        assertEquals("bebida", lista.get(0).getNombre());
        verify(repositorio, times(1)).findAll();
    }

    // PRUEBA 2: Guardar un Personal Válido
    @Test
    void guardarPersonal_deberiaRetornarPersonalGuardado() {
        Personal pInput = Personal.builder()
                .nombre("Javier Alejandro")
                .edad(30)
                .tipoPersonal("Supervisor")
                .build();

        Personal pGuardado = Personal.builder()
                .idPersonal(1L)
                .nombre("Javier Alejandro")
                .edad(30)
                .tipoPersonal("Supervisor")
                .build();

        when(repositorio.save(any(Personal.class))).thenReturn(pGuardado);

        Personal resultado = servicio.save(pInput);

        assertNotNull(resultado);
        assertEquals(1L, resultado.getIdPersonal());
        verify(repositorio, times(1)).save(pInput);
    }

    // PRUEBA 3: Validar Regla de Negocio (Menor de Edad)
    @Test
    void guardarPersonalMenorDeEdad_deberiaLanzarException() {
        Personal pInvalido = Personal.builder()
                .nombre("Claudio")
                .edad(17) // Inválido según tu Service
                .tipoPersonal("Operador")
                .build();

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            servicio.save(pInvalido);
        });

        assertEquals("El personal debe ser mayor o igual a 18 años.", exception.getMessage());
        verify(repositorio, never()).save(any(Personal.class));
    }
}