package cl.fjf.pasajes.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import cl.fjf.pasajes.assembler.PasajeClassAssembler;
import cl.fjf.pasajes.dto.PasajeRequestDTO;
import cl.fjf.pasajes.dto.PasajeResponseDTO;
import cl.fjf.pasajes.exception.FechaInvalidaException;
import cl.fjf.pasajes.exception.PasajeNotFoundException;
import cl.fjf.pasajes.exception.PasajeYaVendidoException;
import cl.fjf.pasajes.model.Pasaje;
import cl.fjf.pasajes.repository.PasajeRepository;

@ExtendWith(MockitoExtension.class)
class PasajeServiceTest {

    @Mock
    private PasajeRepository pasajeRepository;

    @Mock
    private PasajeClassAssembler assembler;

    @InjectMocks
    private PasajeService pasajeService;

    private Pasaje pasajeDisponible;
    private Pasaje pasajeVendido;
    private PasajeResponseDTO responseDTO;
    private PasajeRequestDTO requestDTO;

    @BeforeEach
    void setUp() {
        pasajeDisponible = Pasaje.builder()
                .idPasaje(1L)
                .origenPasaje("Santiago")
                .destinoPasaje("Lima")
                .precioPasaje(new BigDecimal("150000"))
                .clase("Economica")
                .fechaPasaje(LocalDate.now().plusDays(10))
                .cantidadPasajes(1)
                .estadoPasaje(false)
                .build();

        pasajeVendido = Pasaje.builder()
                .idPasaje(2L)
                .origenPasaje("Santiago")
                .destinoPasaje("Buenos Aires")
                .precioPasaje(new BigDecimal("80000"))
                .clase("Ejecutiva")
                .fechaPasaje(LocalDate.now().plusDays(5))
                .cantidadPasajes(1)
                .estadoPasaje(true)
                .build();

        responseDTO = PasajeResponseDTO.builder()
                .idPasaje(1L)
                .origenPasaje("Santiago")
                .destinoPasaje("Lima")
                .precioPasaje(new BigDecimal("150000"))
                .clase("Economica")
                .fechaPasaje(LocalDate.now().plusDays(10))
                .cantidadPasajes(1)
                .estadoPasaje(false)
                .build();

        requestDTO = new PasajeRequestDTO();
        requestDTO.setOrigenPasaje("Santiago");
        requestDTO.setDestinoPasaje("Lima");
        requestDTO.setPrecioPasaje(new BigDecimal("150000"));
        requestDTO.setClase("Economica");
        requestDTO.setFechaPasaje(LocalDate.now().plusDays(10));
        requestDTO.setCantidadPasajes(1);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // getAllPasajes
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("getAllPasajes: retorna lista de DTOs cuando hay pasajes")
    void getAllPasajes_retornaListaDTOs() {
        // GIVEN: el repositorio tiene un pasaje registrado
        when(pasajeRepository.findAll()).thenReturn(List.of(pasajeDisponible));
        when(assembler.toDTO(pasajeDisponible)).thenReturn(responseDTO);

        // WHEN: se solicitan todos los pasajes
        List<PasajeResponseDTO> resultado = pasajeService.getAllPasajes();

        // THEN: la lista no está vacía y contiene el DTO correcto
        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).getOrigenPasaje()).isEqualTo("Santiago");
    }

    @Test
    @DisplayName("getAllPasajes: retorna lista vacía cuando no hay pasajes")
    void getAllPasajes_retornaListaVacia() {
        // GIVEN: el repositorio está vacío
        when(pasajeRepository.findAll()).thenReturn(List.of());

        // WHEN
        List<PasajeResponseDTO> resultado = pasajeService.getAllPasajes();

        // THEN
        assertThat(resultado).isEmpty();
    }

    // ─────────────────────────────────────────────────────────────────────────
    // getPasajeById
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("getPasajeById: retorna DTO cuando el ID existe")
    void getPasajeById_existente_retornaDTO() {
        // GIVEN: el repositorio encuentra el pasaje con id=1
        when(pasajeRepository.findById(1L)).thenReturn(Optional.of(pasajeDisponible));
        when(assembler.toDTO(pasajeDisponible)).thenReturn(responseDTO);

        // WHEN
        PasajeResponseDTO resultado = pasajeService.getPasajeById(1L);

        // THEN
        assertThat(resultado.getIdPasaje()).isEqualTo(1L);
        assertThat(resultado.getDestinoPasaje()).isEqualTo("Lima");
    }

    @Test
    @DisplayName("getPasajeById: lanza PasajeNotFoundException cuando el ID no existe")
    void getPasajeById_noExistente_lanzaExcepcion() {
        // GIVEN: no existe ningún pasaje con id=99
        when(pasajeRepository.findById(99L)).thenReturn(Optional.empty());

        // WHEN / THEN: debe lanzar la excepción personalizada con el mensaje correcto
        assertThatThrownBy(() -> pasajeService.getPasajeById(99L))
                .isInstanceOf(PasajeNotFoundException.class)
                .hasMessageContaining("99");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // createPasaje
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("createPasaje: guarda y retorna DTO cuando la fecha es futura")
    void createPasaje_fechaFutura_guardaYRetorna() {
        // GIVEN: el DTO tiene fecha futura (válida)
        when(assembler.toEntity(requestDTO)).thenReturn(pasajeDisponible);
        when(pasajeRepository.save(pasajeDisponible)).thenReturn(pasajeDisponible);
        when(assembler.toDTO(pasajeDisponible)).thenReturn(responseDTO);

        // WHEN
        PasajeResponseDTO resultado = pasajeService.createPasaje(requestDTO);

        // THEN: el repositorio fue llamado una vez con la entidad correcta
        assertThat(resultado.getOrigenPasaje()).isEqualTo("Santiago");
        verify(pasajeRepository).save(pasajeDisponible);
    }

    @Test
    @DisplayName("createPasaje: lanza FechaInvalidaException cuando la fecha es pasada")
    void createPasaje_fechaPasada_lanzaExcepcion() {
        // GIVEN: el DTO tiene fecha de ayer (inválida)
        requestDTO.setFechaPasaje(LocalDate.now().minusDays(1));

        // WHEN / THEN: no debe llegar nunca al repositorio
        assertThatThrownBy(() -> pasajeService.createPasaje(requestDTO))
                .isInstanceOf(FechaInvalidaException.class)
                .hasMessageContaining("anterior a hoy");

        verify(pasajeRepository, never()).save(any());
    }

    @Test
    @DisplayName("createPasaje: lanza FechaInvalidaException cuando la fecha es hoy")
    void createPasaje_fechaHoy_lanzaExcepcion() {
        // GIVEN: la fecha es exactamente hoy (también inválida — el viaje requiere al menos un día)
        requestDTO.setFechaPasaje(LocalDate.now());

        // WHEN / THEN
        assertThatThrownBy(() -> pasajeService.createPasaje(requestDTO))
                .isInstanceOf(FechaInvalidaException.class);

        verify(pasajeRepository, never()).save(any());
    }

    // ─────────────────────────────────────────────────────────────────────────
    // deletePasajeById
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("deletePasajeById: elimina cuando el pasaje está disponible")
    void deletePasajeById_disponible_elimina() {
        // GIVEN: existe un pasaje disponible (no vendido)
        when(pasajeRepository.findById(1L)).thenReturn(Optional.of(pasajeDisponible));

        // WHEN
        pasajeService.deletePasajeById(1L);

        // THEN: el repositorio eliminó la entidad
        verify(pasajeRepository).delete(pasajeDisponible);
    }

    @Test
    @DisplayName("deletePasajeById: lanza PasajeYaVendidoException cuando el pasaje está vendido")
    void deletePasajeById_vendido_lanzaExcepcion() {
        // GIVEN: el pasaje ya fue vendido (estadoPasaje = true)
        when(pasajeRepository.findById(2L)).thenReturn(Optional.of(pasajeVendido));

        // WHEN / THEN: no debe eliminarse un pasaje que ya generó una venta
        assertThatThrownBy(() -> pasajeService.deletePasajeById(2L))
                .isInstanceOf(PasajeYaVendidoException.class)
                .hasMessageContaining("ya fue vendido");

        verify(pasajeRepository, never()).delete(any());
    }

    @Test
    @DisplayName("deletePasajeById: lanza PasajeNotFoundException cuando el ID no existe")
    void deletePasajeById_noExistente_lanzaExcepcion() {
        // GIVEN
        when(pasajeRepository.findById(99L)).thenReturn(Optional.empty());

        // WHEN / THEN
        assertThatThrownBy(() -> pasajeService.deletePasajeById(99L))
                .isInstanceOf(PasajeNotFoundException.class);

        verify(pasajeRepository, never()).delete(any());
    }

    // ─────────────────────────────────────────────────────────────────────────
    // togglePasaje
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("togglePasaje: cambia estado a vendido cuando el pasaje está disponible")
    void togglePasaje_disponible_marcaComoVendido() {
        // GIVEN: pasaje disponible (estadoPasaje = false)
        when(pasajeRepository.findById(1L)).thenReturn(Optional.of(pasajeDisponible));
        when(pasajeRepository.save(pasajeDisponible)).thenReturn(pasajeDisponible);
        when(assembler.toDTO(pasajeDisponible)).thenReturn(responseDTO);

        // WHEN
        pasajeService.togglePasaje(1L);

        // THEN: el pasaje fue guardado con estadoPasaje = true
        assertThat(pasajeDisponible.isEstadoPasaje()).isTrue();
        verify(pasajeRepository).save(pasajeDisponible);
    }

    @Test
    @DisplayName("togglePasaje: lanza PasajeYaVendidoException cuando ya está vendido")
    void togglePasaje_yaVendido_lanzaExcepcion() {
        // GIVEN: el pasaje ya tiene estadoPasaje = true
        when(pasajeRepository.findById(2L)).thenReturn(Optional.of(pasajeVendido));

        // WHEN / THEN: una venta no se puede revertir
        assertThatThrownBy(() -> pasajeService.togglePasaje(2L))
                .isInstanceOf(PasajeYaVendidoException.class)
                .hasMessageContaining("2");

        verify(pasajeRepository, never()).save(any());
    }

    @Test
    @DisplayName("togglePasaje: lanza PasajeNotFoundException cuando el ID no existe")
    void togglePasaje_noExistente_lanzaExcepcion() {
        // GIVEN
        when(pasajeRepository.findById(99L)).thenReturn(Optional.empty());

        // WHEN / THEN
        assertThatThrownBy(() -> pasajeService.togglePasaje(99L))
                .isInstanceOf(PasajeNotFoundException.class);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // countPasajes
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("countPasajes: retorna el total del repositorio")
    void countPasajes_retornaTotalCorrecto() {
        // GIVEN
        when(pasajeRepository.count()).thenReturn(5L);

        // WHEN
        Long total = pasajeService.countPasajes();

        // THEN
        assertThat(total).isEqualTo(5L);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // findByOrigenAndDestino
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("findByOrigenAndDestino: retorna pasajes que coinciden con origen y destino")
    void findByOrigenAndDestino_retornaCoincidencias() {
        // GIVEN
        when(pasajeRepository.findByOrigenPasajeIgnoreCaseAndDestinoPasajeIgnoreCase("Santiago", "Lima"))
                .thenReturn(List.of(pasajeDisponible));
        when(assembler.toDTO(pasajeDisponible)).thenReturn(responseDTO);

        // WHEN
        List<PasajeResponseDTO> resultado = pasajeService.findByOrigenAndDestino("Santiago", "Lima");

        // THEN
        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).getOrigenPasaje()).isEqualTo("Santiago");
        assertThat(resultado.get(0).getDestinoPasaje()).isEqualTo("Lima");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // findByFecha
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("findByFecha: retorna pasajes de la fecha indicada")
    void findByFecha_retornaPasajesDeFecha() {
        // GIVEN
        LocalDate fecha = LocalDate.now().plusDays(10);
        when(pasajeRepository.findByFechaPasaje(fecha)).thenReturn(List.of(pasajeDisponible));
        when(assembler.toDTO(pasajeDisponible)).thenReturn(responseDTO);

        // WHEN
        List<PasajeResponseDTO> resultado = pasajeService.findByFecha(fecha);

        // THEN
        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).getFechaPasaje()).isEqualTo(fecha);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // findByClase
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("findByClase: retorna pasajes de la clase indicada")
    void findByClase_retornaPasajesDeLaClase() {
        // GIVEN
        when(pasajeRepository.findByClaseIgnoreCase("Economica")).thenReturn(List.of(pasajeDisponible));
        when(assembler.toDTO(pasajeDisponible)).thenReturn(responseDTO);

        // WHEN
        List<PasajeResponseDTO> resultado = pasajeService.findByClase("Economica");

        // THEN
        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).getClase()).isEqualTo("Economica");
    }

}
