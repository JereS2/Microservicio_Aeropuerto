package cl.fjf.torrecontrol.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

// Representa una pista de aterrizaje/despegue gestionada por la torre de control.
// Cada pista tiene un código OACI, longitud operacional y estado actual.
@Schema(description = "Pista de aterrizaje y despegue del aeropuerto")
@Entity
@Table(name = "pista")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Pista {

    @Schema(description = "ID autogenerado por la base de datos", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idPista;

    // Código OACI de la pista (ej: "09L", "27R", "18C")
    @Schema(description = "Código OACI de la pista (orientación + sufijo)", example = "09L")
    @NotBlank(message = "El código de la pista no puede estar vacío")
    private String codigoPista;

    // Longitud en metros — mínimo civil reglamentario: 800 m (Regla 2)
    @Schema(description = "Longitud operacional de la pista en metros. Mínimo reglamentario: 800 m.", example = "3000")
    @Min(value = 800, message = "La longitud mínima de una pista es de 800 metros (normativa civil)")
    private int longitudMetros;

    // true = operativa (disponible para despegues y aterrizajes), false = en mantenimiento
    @Schema(description = "true = operativa, false = en mantenimiento", example = "true", accessMode = Schema.AccessMode.READ_ONLY)
    private boolean estadoPista;

    // Cuántas operaciones (despegues o aterrizajes) puede gestionar simultáneamente
    @Schema(description = "Número de operaciones simultáneas que soporta la pista", example = "1")
    @Positive(message = "La capacidad de operaciones simultáneas debe ser al menos 1")
    private int capacidadOperaciones;
}
