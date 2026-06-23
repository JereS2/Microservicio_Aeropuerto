package cl.fjf.pasajes.dto;

import lombok.Data;

// Representa la información de un avión recibida desde el microservicio de Aviones.
// No se guarda en la base de datos de pasajes, solo se usa para mostrar los datos.
@Data
public class AvionDTO {

    private Long idAvion;
    private String modeloAvion;
    private double horasVuelo;
    // true = disponible (en tierra), false = en vuelo
    private boolean estadoAvion;
    private int capacidadPasajeros;

}
