package cl.fjf.pasajes.assembler;

import org.springframework.stereotype.Component;

import cl.fjf.pasajes.dto.PasajeRequestDTO;
import cl.fjf.pasajes.dto.PasajeResponseDTO;
import cl.fjf.pasajes.model.Pasaje;

// Convierte entre los distintos formatos de pasaje que usa la aplicación:
// - PasajeRequestDTO: lo que llega desde el usuario al crear un pasaje
// - Pasaje: la entidad que se guarda en la base de datos
// - PasajeResponseDTO: lo que se devuelve al usuario como respuesta
@Component
public class PasajeClassAssembler {

    // Convierte los datos del request en una entidad lista para guardar en la base de datos
    public Pasaje toEntity(PasajeRequestDTO dto) {
        return Pasaje.builder()
                .origenPasaje(dto.getOrigenPasaje())
                .destinoPasaje(dto.getDestinoPasaje())
                .precioPasaje(dto.getPrecioPasaje())
                .clase(dto.getClase())
                .fechaPasaje(dto.getFechaPasaje())
                .cantidadPasajes(dto.getCantidadPasajes())
                .build();
    }

    // Convierte la entidad de la base de datos en la respuesta que verá el usuario
    public PasajeResponseDTO toDTO(Pasaje pasaje) {
        return PasajeResponseDTO.builder()
                .idPasaje(pasaje.getIdPasaje())
                .origenPasaje(pasaje.getOrigenPasaje())
                .destinoPasaje(pasaje.getDestinoPasaje())
                .precioPasaje(pasaje.getPrecioPasaje())
                .clase(pasaje.getClase())
                .fechaPasaje(pasaje.getFechaPasaje())
                .cantidadPasajes(pasaje.getCantidadPasajes())
                .estadoPasaje(pasaje.isEstadoPasaje())
                .build();
    }

}
