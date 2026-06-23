package cl.fjf.envio.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Data
@Entity
@Table(name = "envio")
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Modelo que representa un Envío en el sistema del Aeropuerto")
public class Envio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "IdEnvio")
    @Schema(description = "Identificador único del envío", example = "1")
    private Integer idEnvio;

    @NotBlank(message = "El tipo de envío es obligatorio")
    @Column(name = "TipoEnvio", nullable = false, length = 100)
    @Schema(description = "Tipo de envío", example = "Internacional")
    private String tipoEnvio;

    @NotBlank(message = "La empresa de envío es obligatoria")
    @Column(name = "EmpresaEnvio", nullable = false, length = 100)
    @Schema(description = "Empresa encargada del transporte", example = "FedEx")
    private String empresaEnvio;

    @NotNull(message = "El costo de envío no puede ser nulo")
    @Column(name = "CostoEnvio", nullable = false)
    @Schema(description = "Costo monetario del envío", example = "25500")
    private Double costoEnvio;
}