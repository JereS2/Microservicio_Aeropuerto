package cl.fjf.tienda.dto;

import lombok.Data;

@Data
// DTO para enviar la información de la tienda junto con el nombre del personal (o mensaje de error)
public class TiendaResponseDTO { 
    private Long id_tienda;
    private String nombre_tienda;
    private String ubicacion_tienda;
    private String nombre_personal; 
}