package cl.fjf.tienda.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.NotBlank;

@Data
// @Data de Lombok genera automáticamente getters, setters, toString, equals y hashCode
@Entity
// @Entity indica que esta clase es una entidad JPA que se mapeará a una tabla en la base de datos
@Table(name = "tienda")
// @Table especifica el nombre de la tabla en la base de datos a la que se mapeará esta entidad
@NoArgsConstructor
// @NoArgsConstructor de Lombok genera un constructor sin argumentos, necesario para JPA
@AllArgsConstructor
// @AllArgsConstructor de Lombok genera un constructor con todos los argumentos, útil para pruebas y creación rápida de objetos
@Builder
// @Builder de Lombok permite usar el patrón de diseño Builder para crear objetos de esta clase de manera más legible y flexible
@Schema(description = "Modelo que representa a una Tienda en el sistema")
public class Tienda {
    
    @Id
    // @Id indica que este campo es la clave primaria de la entidad
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Identificador único de la tienda (Autoincrementable)", example = "1")
    private Long id_tienda;
    // @GeneratedValue con strategy = GenerationType.IDENTITY indica que el valor de esta clave primaria se generará automáticamente por la base de datos (auto-incremental)
    
    @NotBlank(message = "El nombre de la tienda es obligatorio")
    // @NotBlank de Bean Validation asegura que el campo no esté vacío ni solo con espacios en blanco, y proporciona un mensaje de error personalizado si la validación falla
    @Column(name = "nombre_tienda", nullable = false, length = 100)
    // @Column especifica el nombre de la columna en la base de datos, que no puede ser nula y tiene una longitud máxima de 100 caracteres
    @Schema(description = "Nombre comercial o descripción de la tienda", example = "Mini Market Central")
    private String nombre_tienda;

    @NotBlank(message = "La ubicación de la tienda es obligatoria")
    // @NotBlank asegura que la ubicación no esté vacía ni solo con espacios en blanco, con un mensaje de error personalizado
    @Column(name = "ubicacion_tienda", nullable = false, length = 255)
    // @Column especifica el nombre de la columna en la base de datos, que no puede ser nula y tiene una longitud máxima de 255 caracteres
    @Schema(description = "Dirección o ubicación física de la tienda", example = "Santiago Centro 1234")
    private String ubicacion_tienda;

    @Column(name = "id_personal", nullable = false)
    // @Column especifica el nombre de la columna en la base de datos, que no puede ser nula
    @Schema(description = "ID del personal a cargo (Relación HTTP con Microservicio Personal)", example = "2")
    private Long id_personal;
      
}