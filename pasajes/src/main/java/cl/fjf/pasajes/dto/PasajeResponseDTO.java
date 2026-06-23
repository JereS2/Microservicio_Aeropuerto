package cl.fjf.pasajes.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import lombok.Builder;
import lombok.Data;

// Datos que retorna la API al consultar o crear un pasaje.
// Incluye el ID asignado y el estado de venta, a diferencia del request.
@Data
@Builder
public class PasajeResponseDTO {

    private Long idPasaje;
    private String origenPasaje;
    private String destinoPasaje;
    private BigDecimal precioPasaje;
    private String clase;
    private LocalDate fechaPasaje;
    private int cantidadPasajes;
    // false = disponible, true = vendido
    private boolean estadoPasaje;

}
