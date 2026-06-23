package cl.fjf.aviones.service;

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

import cl.fjf.aviones.exception.AvionEnVueloException;
import cl.fjf.aviones.exception.AvionNoEncontradoException;
import cl.fjf.aviones.exception.AvionRequiereMantenimientoException;
import cl.fjf.aviones.exception.FlotaMaximaAlcanzadaException;
import cl.fjf.aviones.exception.HorasDeVueloInvalidasException;
import cl.fjf.aviones.model.Avion;
import cl.fjf.aviones.repository.AvionRepository;

// @ExtendWith activa Mockito para esta clase sin necesidad de levantar Spring completo.
// Cada test corre en milisegundos porque no hay base de datos real ni contexto de aplicación.
@ExtendWith(MockitoExtension.class)
class AvionServiceTest {

    // @Mock crea un "doble" del repository: responde solo lo que le digamos,
    // nunca toca la base de datos real.
    @Mock
    private AvionRepository avionRepository;

    // @InjectMocks construye el AvionService real e inyecta el mock del repository adentro.
    // Así probamos la lógica del service de forma aislada.
    @InjectMocks
    private AvionService avionService;

    // ─────────────────────────────────────────────────────────
    // listAviones
    // ─────────────────────────────────────────────────────────

    @Test
    void listAviones_retornaTodasLasEntidades() {
        // GIVEN: el repository tiene dos aviones guardados
        Avion a1 = avion(1L, "Boeing 737",   0, true,  150);
        Avion a2 = avion(2L, "Airbus A320",  0, true,  180);
        when(avionRepository.findAll()).thenReturn(List.of(a1, a2));

        // WHEN: se pide la lista completa
        List<Avion> resultado = avionService.listAviones();

        // THEN: el service retorna exactamente lo que el repository devolvió
        assertEquals(2, resultado.size());
        verify(avionRepository).findAll(); // confirma que sí se consultó el repositorio
    }

    // ─────────────────────────────────────────────────────────
    // getAvionById
    // ─────────────────────────────────────────────────────────

    @Test
    void getAvionById_existeElId_retornaElAvion() {
        // GIVEN: hay un avión con ID 1 en la base de datos
        Avion avion = avion(1L, "Boeing 737", 0, true, 150);
        when(avionRepository.findById(1L)).thenReturn(Optional.of(avion));

        // WHEN: se busca ese ID
        Avion resultado = avionService.getAvionById(1L);

        // THEN: se retorna el avión correcto
        assertEquals("Boeing 737", resultado.getModeloAvion());
        assertEquals(1L, resultado.getIdAvion());
    }

    @Test
    void getAvionById_noExisteElId_lanzaAvionNoEncontradoException() {
        // GIVEN: el ID 99 no existe en ninguna parte
        when(avionRepository.findById(99L)).thenReturn(Optional.empty());

        // WHEN / THEN: el service debe lanzar la excepción de "no encontrado"
        assertThrows(AvionNoEncontradoException.class,
                () -> avionService.getAvionById(99L));
    }

    // ─────────────────────────────────────────────────────────
    // createAvion — Regla 3
    // ─────────────────────────────────────────────────────────

    @Test
    void createAvion_horasVueloEnCero_guardaYRetornaDisponible() {
        // GIVEN: se quiere registrar un avión nuevo con 0 horas (correcto)
        Avion nuevo   = avionNuevo("Airbus A380", 0,   300);
        Avion guardado = avion(1L, "Airbus A380", 0, true, 300);
        when(avionRepository.save(any(Avion.class))).thenReturn(guardado);

        // WHEN: se crea el avión
        Avion resultado = avionService.createAvion(nuevo);

        // THEN: queda disponible (true) y fue persistido
        assertTrue(resultado.isEstadoAvion());
        assertEquals(1L, resultado.getIdAvion());
        verify(avionRepository).save(nuevo);
    }

    @Test
    void createAvion_horasVueloMayorACero_lanzaHorasDeVueloInvalidasException() {
        // GIVEN: se intenta crear un avión con 500 horas ya cargadas (viola Regla 3)
        Avion avionConHoras = avionNuevo("Boeing 777", 500, 200);

        // WHEN / THEN: el service debe rechazarlo antes de llegar al repository
        assertThrows(HorasDeVueloInvalidasException.class,
                () -> avionService.createAvion(avionConHoras));

        verify(avionRepository, never()).save(any(Avion.class)); // nunca debe guardarse
    }

    // ─────────────────────────────────────────────────────────
    // deleteAvion — Regla 1
    // ─────────────────────────────────────────────────────────

    @Test
    void deleteAvion_avionDisponible_seEliminaCorrectamente() {
        // GIVEN: el avión existe y está disponible (estadoAvion = true → en tierra)
        Avion avion = avion(1L, "Boeing 737", 100, true, 150);
        when(avionRepository.findById(1L)).thenReturn(Optional.of(avion));

        // WHEN: se solicita eliminar
        avionService.deleteAvion(1L);

        // THEN: el repository recibió la orden de borrar ese ID
        verify(avionRepository).deleteById(1L);
    }

    @Test
    void deleteAvion_avionEnVuelo_lanzaAvionEnVueloException() {
        // GIVEN: el avión existe pero está en vuelo (estadoAvion = false → viola Regla 1)
        Avion avion = avion(1L, "Boeing 737", 100, false, 150);
        when(avionRepository.findById(1L)).thenReturn(Optional.of(avion));

        // WHEN / THEN: no se puede eliminar un avión mientras vuela
        assertThrows(AvionEnVueloException.class,
                () -> avionService.deleteAvion(1L));

        verify(avionRepository, never()).deleteById(any()); // nunca debe borrarse
    }

    @Test
    void deleteAvion_avionNoExiste_lanzaAvionNoEncontradoException() {
        // GIVEN: el ID simplemente no existe
        when(avionRepository.findById(99L)).thenReturn(Optional.empty());

        // WHEN / THEN
        assertThrows(AvionNoEncontradoException.class,
                () -> avionService.deleteAvion(99L));
    }

    // ─────────────────────────────────────────────────────────
    // toggleEstadoAvion — Reglas 2 y 4
    // ─────────────────────────────────────────────────────────

    @Test
    void toggleEstadoAvion_disponibleYHayEspacioEnFlota_pasaAEnVuelo() {
        // GIVEN: avión disponible + solo 2 aviones en vuelo (límite es 5 → hay espacio, Regla 4 ok)
        Avion avion = avion(1L, "Boeing 737", 200, true, 150);
        when(avionRepository.findById(1L)).thenReturn(Optional.of(avion));
        when(avionRepository.countByEstadoAvionFalse()).thenReturn(2L);
        when(avionRepository.save(any(Avion.class))).thenReturn(avion);

        // WHEN: se despacha el avión
        Avion resultado = avionService.toggleEstadoAvion(1L);

        // THEN: el estado cambia a "en vuelo" (false)
        assertFalse(resultado.isEstadoAvion());
    }

    @Test
    void toggleEstadoAvion_disponiblePeroFlotaLlena_lanzaFlotaMaximaAlcanzadaException() {
        // GIVEN: avión disponible + ya hay 5 aviones en vuelo (límite exacto → viola Regla 4)
        Avion avion = avion(1L, "Boeing 737", 200, true, 150);
        when(avionRepository.findById(1L)).thenReturn(Optional.of(avion));
        when(avionRepository.countByEstadoAvionFalse()).thenReturn(5L);

        // WHEN / THEN: no puede despegar porque la flota está al máximo
        assertThrows(FlotaMaximaAlcanzadaException.class,
                () -> avionService.toggleEstadoAvion(1L));

        verify(avionRepository, never()).save(any(Avion.class));
    }

    @Test
    void toggleEstadoAvion_enVueloYHorasDentroDelLimite_pasaADisponible() {
        // GIVEN: avión en vuelo con 999 horas (< 1000 → Regla 2 ok, puede aterrizar)
        Avion avion = avion(1L, "Airbus A320", 999, false, 180);
        when(avionRepository.findById(1L)).thenReturn(Optional.of(avion));
        when(avionRepository.save(any(Avion.class))).thenReturn(avion);

        // WHEN: el avión aterriza
        Avion resultado = avionService.toggleEstadoAvion(1L);

        // THEN: queda disponible (true)
        assertTrue(resultado.isEstadoAvion());
    }

    @Test
    void toggleEstadoAvion_enVueloYHorasExcedidas_lanzaAvionRequiereMantenimientoException() {
        // GIVEN: avión en vuelo con exactamente 1000 horas (= límite → viola Regla 2)
        Avion avion = avion(1L, "Airbus A320", 1000, false, 180);
        when(avionRepository.findById(1L)).thenReturn(Optional.of(avion));

        // WHEN / THEN: no puede aterrizar como "disponible", necesita mantenimiento
        assertThrows(AvionRequiereMantenimientoException.class,
                () -> avionService.toggleEstadoAvion(1L));

        verify(avionRepository, never()).save(any(Avion.class));
    }

    @Test
    void toggleEstadoAvion_avionNoExiste_lanzaAvionNoEncontradoException() {
        // GIVEN: el ID no existe
        when(avionRepository.findById(99L)).thenReturn(Optional.empty());

        // WHEN / THEN
        assertThrows(AvionNoEncontradoException.class,
                () -> avionService.toggleEstadoAvion(99L));
    }

    // ─────────────────────────────────────────────────────────
    // countAvionesDisponibles
    // ─────────────────────────────────────────────────────────

    @Test
    void countAvionesDisponibles_retornaElConteoDelRepository() {
        // GIVEN: hay 3 aviones disponibles según el repository
        when(avionRepository.countByEstadoAvionTrue()).thenReturn(3L);

        // WHEN
        long resultado = avionService.countAvionesDisponibles();

        // THEN: el service retorna exactamente ese número
        assertEquals(3L, resultado);
    }

    // ─────────────────────────────────────────────────────────
    // Helpers: construyen objetos Avion para los tests
    // ─────────────────────────────────────────────────────────

    private Avion avion(Long id, String modelo, double horas, boolean estado, int capacidad) {
        return Avion.builder()
                .idAvion(id)
                .modeloAvion(modelo)
                .horasVuelo(horas)
                .estadoAvion(estado)
                .capacidadPasajeros(capacidad)
                .build();
    }

    private Avion avionNuevo(String modelo, double horas, int capacidad) {
        return Avion.builder()
                .modeloAvion(modelo)
                .horasVuelo(horas)
                .capacidadPasajeros(capacidad)
                .build();
    }
}
