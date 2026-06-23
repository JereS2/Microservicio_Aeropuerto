package cl.fjf.torrecontrol.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import cl.fjf.torrecontrol.exception.AeropuertoSinPistasOperativasException;
import cl.fjf.torrecontrol.exception.LongitudPistaInvalidaException;
import cl.fjf.torrecontrol.exception.PistaNoEncontradaException;
import cl.fjf.torrecontrol.exception.PistaOperativaException;
import cl.fjf.torrecontrol.model.Pista;
import cl.fjf.torrecontrol.repository.PistaRepository;

// @ExtendWith activa Mockito sin levantar Spring — los tests corren en milisegundos.
@ExtendWith(MockitoExtension.class)
class PistaServiceTest {

    @Mock
    private PistaRepository pistaRepository;

    @InjectMocks
    private PistaService pistaService;

    // ─────────────────────────────────────────────────────────
    // listPistas
    // ─────────────────────────────────────────────────────────

    @Test
    void listPistas_retornaTodasLasPistas() {
        Pista p1 = pista(1L, "09L", 3800, true,  1);
        Pista p2 = pista(2L, "27R", 3200, true,  1);
        when(pistaRepository.findAll()).thenReturn(List.of(p1, p2));

        List<Pista> resultado = pistaService.listPistas();

        assertEquals(2, resultado.size());
        verify(pistaRepository).findAll();
    }

    // ─────────────────────────────────────────────────────────
    // getPistaById
    // ─────────────────────────────────────────────────────────

    @Test
    void getPistaById_existeElId_retornaLaPista() {
        Pista p = pista(1L, "09L", 3800, true, 1);
        when(pistaRepository.findById(1L)).thenReturn(Optional.of(p));

        Pista resultado = pistaService.getPistaById(1L);

        assertEquals("09L", resultado.getCodigoPista());
    }

    @Test
    void getPistaById_noExiste_lanzaPistaNoEncontradaException() {
        when(pistaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(PistaNoEncontradaException.class,
                () -> pistaService.getPistaById(99L));
    }

    // ─────────────────────────────────────────────────────────
    // createPista — Regla 2
    // ─────────────────────────────────────────────────────────

    @Test
    void createPista_longitudValida_guardaYRetornaOperativa() {
        // GIVEN: pista nueva con 1200 m (cumple mínimo de 800 m)
        Pista nueva    = pistaNueva("18C", 1200, 1);
        Pista guardada = pista(1L, "18C", 1200, true, 1);
        when(pistaRepository.save(any(Pista.class))).thenReturn(guardada);

        Pista resultado = pistaService.createPista(nueva);

        assertTrue(resultado.isEstadoPista()); // arranca operativa
        verify(pistaRepository).save(nueva);
    }

    @Test
    void createPista_longitudBajaMinimoReglamentario_lanzaLongitudPistaInvalidaException() {
        // GIVEN: pista de 600 m — viola Regla 2 (mínimo 800 m)
        Pista cortita = pistaNueva("36L", 600, 1);

        assertThrows(LongitudPistaInvalidaException.class,
                () -> pistaService.createPista(cortita));

        verify(pistaRepository, never()).save(any());
    }

    // ─────────────────────────────────────────────────────────
    // deletePista — Regla 1
    // ─────────────────────────────────────────────────────────

    @Test
    void deletePista_pistaEnMantenimiento_seEliminaCorrectamente() {
        // GIVEN: pista en mantenimiento (estadoPista = false) → se puede eliminar
        Pista p = pista(1L, "36C", 2500, false, 1);
        when(pistaRepository.findById(1L)).thenReturn(Optional.of(p));

        pistaService.deletePista(1L);

        verify(pistaRepository).deleteById(1L);
    }

    @Test
    void deletePista_pistaOperativa_lanzaPistaOperativaException() {
        // GIVEN: pista operativa (estadoPista = true) → viola Regla 1
        Pista p = pista(1L, "09L", 3800, true, 1);
        when(pistaRepository.findById(1L)).thenReturn(Optional.of(p));

        assertThrows(PistaOperativaException.class,
                () -> pistaService.deletePista(1L));

        verify(pistaRepository, never()).deleteById(any());
    }

    @Test
    void deletePista_noExiste_lanzaPistaNoEncontradaException() {
        when(pistaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(PistaNoEncontradaException.class,
                () -> pistaService.deletePista(99L));
    }

    // ─────────────────────────────────────────────────────────
    // toggleEstadoPista — Regla 3
    // ─────────────────────────────────────────────────────────

    @Test
    void toggleEstadoPista_operativaConOtraDisponible_pasaAMantenimiento() {
        // GIVEN: hay 2 pistas operativas → puede pasar a mantenimiento (Regla 3 OK)
        Pista p = pista(1L, "09L", 3800, true, 1);
        when(pistaRepository.findById(1L)).thenReturn(Optional.of(p));
        when(pistaRepository.countByEstadoPistaTrue()).thenReturn(2L);
        when(pistaRepository.save(any(Pista.class))).thenReturn(p);

        Pista resultado = pistaService.toggleEstadoPista(1L);

        assertFalse(resultado.isEstadoPista());
    }

    @Test
    void toggleEstadoPista_ultimaPistaOperativa_lanzaAeropuertoSinPistasOperativasException() {
        // GIVEN: solo queda 1 pista operativa → no puede ir a mantenimiento (Regla 3 viola)
        Pista p = pista(1L, "09L", 3800, true, 1);
        when(pistaRepository.findById(1L)).thenReturn(Optional.of(p));
        when(pistaRepository.countByEstadoPistaTrue()).thenReturn(1L);

        assertThrows(AeropuertoSinPistasOperativasException.class,
                () -> pistaService.toggleEstadoPista(1L));

        verify(pistaRepository, never()).save(any());
    }

    @Test
    void toggleEstadoPista_enMantenimientoVuelveAOperativa_siemprePermitido() {
        // GIVEN: pista en mantenimiento → puede volver a operativa sin restricciones
        Pista p = pista(1L, "36C", 2500, false, 1);
        when(pistaRepository.findById(1L)).thenReturn(Optional.of(p));
        when(pistaRepository.save(any(Pista.class))).thenReturn(p);

        Pista resultado = pistaService.toggleEstadoPista(1L);

        assertTrue(resultado.isEstadoPista());
    }

    @Test
    void toggleEstadoPista_noExiste_lanzaPistaNoEncontradaException() {
        when(pistaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(PistaNoEncontradaException.class,
                () -> pistaService.toggleEstadoPista(99L));
    }

    // ─────────────────────────────────────────────────────────
    // countPistasOperativas / countPistasEnMantenimiento
    // ─────────────────────────────────────────────────────────

    @Test
    void countPistasOperativas_retornaElConteoDelRepository() {
        when(pistaRepository.countByEstadoPistaTrue()).thenReturn(3L);

        assertEquals(3L, pistaService.countPistasOperativas());
    }

    @Test
    void countPistasEnMantenimiento_retornaElConteoDelRepository() {
        when(pistaRepository.countByEstadoPistaFalse()).thenReturn(1L);

        assertEquals(1L, pistaService.countPistasEnMantenimiento());
    }

    // ─────────────────────────────────────────────────────────
    // Helpers
    // ─────────────────────────────────────────────────────────

    private Pista pista(Long id, String codigo, int longitud, boolean estado, int capacidad) {
        return Pista.builder()
                .idPista(id)
                .codigoPista(codigo)
                .longitudMetros(longitud)
                .estadoPista(estado)
                .capacidadOperaciones(capacidad)
                .build();
    }

    private Pista pistaNueva(String codigo, int longitud, int capacidad) {
        return Pista.builder()
                .codigoPista(codigo)
                .longitudMetros(longitud)
                .capacidadOperaciones(capacidad)
                .build();
    }
}
