package cl.fjf.pasajes.exception;

// Se lanza cuando se busca un pasaje por ID y no existe en la base de datos.
public class PasajeNotFoundException extends RuntimeException {
    public PasajeNotFoundException(Long id) {
        super("Pasaje no encontrado con id: " + id);
    }
}
