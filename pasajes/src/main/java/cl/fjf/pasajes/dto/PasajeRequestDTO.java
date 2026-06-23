package cl.fjf.pasajes.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

// Datos que debe enviar el usuario para crear un pasaje.
// No incluye idPasaje ni estadoPasaje: esos los asigna el sistema automáticamente.
@Data
public class PasajeRequestDTO {

    @NotBlank
    private String origenPasaje;

    @NotBlank
    private String destinoPasaje;

    // Debe ser mayor a cero
    @NotNull
    @Positive
    private BigDecimal precioPasaje;

    // Valores válidos: Económica, Ejecutiva, Primera Clase
    @NotBlank
    private String clase;

    // Regla 1: debe ser una fecha posterior a hoy
    @NotNull
    private LocalDate fechaPasaje;

    // Cantidad de asientos a reservar; debe ser al menos 1
    @Positive
    private int cantidadPasajes;

}
