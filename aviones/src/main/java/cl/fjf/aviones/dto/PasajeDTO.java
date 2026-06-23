package cl.fjf.aviones.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import lombok.Data;

// Esta clase representa la información de un Pasaje que viene desde el otro microservicio.
// No se guarda en la base de datos de aviones, solo se usa para recibir y mostrar los datos.
@Data // Genera automáticamente los métodos para leer y escribir cada campo
public class PasajeDTO {

    // Número de identificación del pasaje
    private Long idPasaje;

    // Ciudad o lugar desde donde sale el vuelo
    private String origenPasaje;

    // Ciudad o lugar a donde llega el vuelo
    private String destinoPasaje;

    // Precio del pasaje
    private BigDecimal precioPasaje;

    // Tipo de clase del asiento (ej: económica, ejecutiva, primera clase)
    private String clase;

    // Fecha en la que se realiza el vuelo
    private LocalDate fechaPasaje;

    // Cuántos pasajes se compraron
    private int cantidadPasajes;

    // Si el pasaje está activo (true) o fue cancelado (false)
    private boolean estadoPasaje;

}
