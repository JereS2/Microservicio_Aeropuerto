package cl.fjf.torrecontrol.dto;

import lombok.Data;

// Representa la información de un avión recibida desde el microservicio de Aviones.
// No se guarda en la base de datos de torrecontrol, solo se usa para mostrar los datos.
@Data
public class AvionDTO {

    private Long idAvion;
    private String modeloAvion;
    private double horasVuelo;
    // true = disponible (en tierra), false = en vuelo
    private boolean estadoAvion;
    private int capacidadPasajeros;
}
