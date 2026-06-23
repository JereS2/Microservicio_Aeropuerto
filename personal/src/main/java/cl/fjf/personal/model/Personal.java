package cl.fjf.personal.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.springframework.hateoas.RepresentationModel;

@Data
@Entity
@Table(name = "personal")
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "El modelo de un Personal")
public class Personal extends RepresentationModel<Personal> {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_personal")
    @Schema(
        description = "Identificador de un personal",
        example = "1",
        requiredMode = Schema.RequiredMode.REQUIRED    
    )
    private Long idPersonal;

    @NotBlank(message = "El nombre es obligatorio")
    @Column(name = "nombre_personal", nullable = false)
    @Schema(
        description = "Descripcion del personal",
        example = "Supervisor",
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    private String nombre;

    @NotNull(message = "La edad es obligatoria")
    @Column(name = "edad_personal", nullable = false)
    @Schema(
        description = "Edad del personal",
        example = "25",
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    private Integer edad;

    @NotBlank(message = "El tipo de personal es obligatorio")
    @Column(name = "tipo_personal", nullable = false)
    @Schema(
        description = "Rol o categoría del trabajador",
        example = "Supervisor",
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    private String tipoPersonal;
}