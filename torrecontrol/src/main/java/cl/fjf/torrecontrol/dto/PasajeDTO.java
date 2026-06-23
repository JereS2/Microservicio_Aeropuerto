package cl.fjf.torrecontrol.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

// Representa la información de un pasaje recibida desde el microservicio de Pasajes.
// No se guarda en la base de datos de torrecontrol, solo se usa para mostrar los datos.
@Data
public class PasajeDTO {

    private Long idPasaje;
    private String origenPasaje;
    private String destinoPasaje;
    private BigDecimal precioPasaje;
    // Clase del asiento: Económica, Ejecutiva o Primera Clase
    private String clase;
    private LocalDate fechaPasaje;
    private int cantidadPasajes;
    // false = disponible, true = vendido
    private boolean estadoPasaje;
}
