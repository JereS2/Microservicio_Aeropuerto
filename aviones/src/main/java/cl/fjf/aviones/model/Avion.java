package cl.fjf.aviones.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

// Esta clase representa un Avión en la base de datos.
// Cada vez que guardamos o leemos un avión, usamos esta estructura.
@Schema(description = "Entidad que representa un avión dentro del sistema")
@Entity
@Table(name = "avion")
@Data               // Genera automáticamente los métodos para leer y escribir cada campo (getters y setters)
@NoArgsConstructor  // Permite crear un avión vacío sin datos
@AllArgsConstructor // Permite crear un avión con todos los datos de una vez
@Builder            // Permite construir un avión paso a paso de forma cómoda
public class Avion {

    // Número de identificación único que la base de datos genera sola
    // READ_ONLY: Swagger no lo muestra en el formulario de creación porque lo genera el sistema
    @Schema(description = "ID autogenerado por la base de datos", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idAvion;

    // Nombre o modelo del avión (ej: "Boeing 737"). No puede estar vacío.
    @Schema(description = "Nombre o modelo del avión", example = "Boeing 737")
    @NotBlank(message = "El modelo del avión no puede estar vacío")
    private String modeloAvion;

    // Cuántas horas ha volado el avión. No puede ser un número negativo.
    // Regla 3: debe ser 0 al momento de crear el avión.
    @Schema(description = "Horas de vuelo acumuladas. Debe ser 0 al registrar un avión nuevo.", example = "0")
    @PositiveOrZero(message = "Las horas de vuelo no pueden ser negativas")
    private double horasVuelo;

    // Si el avión está disponible (true) o en vuelo (false)
    // READ_ONLY: el sistema controla este campo, no el usuario — se asigna automáticamente al crear
    @Schema(description = "true = disponible (en tierra), false = en vuelo", example = "true", accessMode = Schema.AccessMode.READ_ONLY)
    private boolean estadoAvion;

    // Cuántos pasajeros puede llevar el avión. Debe ser un número mayor a cero.
    @Schema(description = "Capacidad máxima de pasajeros", example = "150")
    @Positive(message = "La capacidad de pasajeros no puede ser negativa")
    private int capacidadPasajeros;

    // Este campo NO se guarda en la base de datos.
    // Se usa solo para relacionar el avión con sus pasajes cuando sea necesario.
    // hidden = true: lo oculta en Swagger porque es un campo interno, no parte del contrato de la API
    @Schema(hidden = true)
    @Transient
    private Long idPasaje;

}
