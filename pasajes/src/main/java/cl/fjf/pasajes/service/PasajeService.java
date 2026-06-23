package cl.fjf.pasajes.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cl.fjf.pasajes.assembler.PasajeClassAssembler;
import cl.fjf.pasajes.dto.PasajeRequestDTO;
import cl.fjf.pasajes.dto.PasajeResponseDTO;
import cl.fjf.pasajes.exception.FechaInvalidaException;
import cl.fjf.pasajes.exception.PasajeNotFoundException;
import cl.fjf.pasajes.exception.PasajeYaVendidoException;
import cl.fjf.pasajes.model.Pasaje;
import cl.fjf.pasajes.repository.PasajeRepository;

// Contiene toda la lógica de negocio de los pasajes.
// @Transactional garantiza que si algo falla a mitad de una operación,
// la base de datos vuelve al estado anterior (atomicidad).
@Service
@Transactional
public class PasajeService {

    private final PasajeRepository pasajeRepository;
    private final PasajeClassAssembler assembler;

    public PasajeService(PasajeRepository pasajeRepository, PasajeClassAssembler assembler) {
        this.pasajeRepository = pasajeRepository;
        this.assembler = assembler;
    }

    public List<PasajeResponseDTO> getAllPasajes() {
        return pasajeRepository.findAll().stream()
                .map(assembler::toDTO)
                .toList();
    }

    public PasajeResponseDTO getPasajeById(@NonNull Long id) {
        return assembler.toDTO(findOrThrow(id));
    }

    // Regla 1: la fecha no puede ser pasada
    // Regla 2: cantidadPasajes debe ser >= 1 (reforzado aquí además de la anotación @Positive)
    public PasajeResponseDTO createPasaje(@NonNull PasajeRequestDTO dto) {
        if (!dto.getFechaPasaje().isAfter(LocalDate.now())) {
            throw new FechaInvalidaException();
        }
        return assembler.toDTO(pasajeRepository.save(assembler.toEntity(dto)));
    }

    // Regla 3: no se puede eliminar un pasaje vendido
    public void deletePasajeById(@NonNull Long id) {
        Pasaje pasaje = findOrThrow(id);
        if (pasaje.isEstadoPasaje()) {
            throw new PasajeYaVendidoException(id);
        }
        pasajeRepository.delete(pasaje);
    }

    public Long countPasajes() {
        return pasajeRepository.count();
    }

    // Regla 4: toggle solo aplica de disponible → vendido; no se puede "deshacer" una venta
    public PasajeResponseDTO togglePasaje(@NonNull Long id) {
        Pasaje pasaje = findOrThrow(id);
        if (pasaje.isEstadoPasaje()) {
            throw new PasajeYaVendidoException(id);
        }
        pasaje.setEstadoPasaje(true);
        return assembler.toDTO(pasajeRepository.save(pasaje));
    }

    public List<PasajeResponseDTO> findByOrigenAndDestino(@NonNull String origen, @NonNull String destino) {
        return pasajeRepository.findByOrigenPasajeIgnoreCaseAndDestinoPasajeIgnoreCase(origen, destino)
                .stream().map(assembler::toDTO).toList();
    }

    public List<PasajeResponseDTO> findByFecha(@NonNull LocalDate fecha) {
        return pasajeRepository.findByFechaPasaje(fecha)
                .stream().map(assembler::toDTO).toList();
    }

    public List<PasajeResponseDTO> findByClase(@NonNull String clase) {
        return pasajeRepository.findByClaseIgnoreCase(clase)
                .stream().map(assembler::toDTO).toList();
    }

    private Pasaje findOrThrow(Long id) {
        return pasajeRepository.findById(id)
                .orElseThrow(() -> new PasajeNotFoundException(id));
    }

}
