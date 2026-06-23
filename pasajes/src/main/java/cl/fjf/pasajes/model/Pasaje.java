package cl.fjf.pasajes.model;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

// Representa la tabla "pasajes" en la base de datos
@Entity
@Table(name = "pasajes")
@Data               // Genera getters, setters, toString
@NoArgsConstructor  // Constructor vacío requerido por JPA
@AllArgsConstructor // Constructor con todos los campos
@Builder            // Permite crear objetos con el patrón builder
public class Pasaje {

    // ID único generado automáticamente por la base de datos
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idPasaje;

    // Ciudad o aeropuerto de salida. No puede estar vacío.
    @NotBlank
    private String origenPasaje;

    // Ciudad o aeropuerto de llegada. No puede estar vacío.
    @NotBlank
    private String destinoPasaje;

    // Precio del pasaje. Debe ser mayor a cero.
    @NotNull
    @Positive
    private BigDecimal precioPasaje;

    // Clase del asiento: Económica, Ejecutiva o Primera Clase. No puede estar vacío.
    @NotBlank
    private String clase;

    // Fecha del vuelo. Regla 1: debe ser posterior a hoy.
    @NotNull
    private LocalDate fechaPasaje;

    // Cuántos pasajes se compran en esta operación. Debe ser al menos 1.
    @Positive
    private int cantidadPasajes;

    // false = disponible para venta, true = ya vendido.
    // Todo pasaje nuevo empieza como disponible (false).
    @Builder.Default
    private boolean estadoPasaje = false;

}
