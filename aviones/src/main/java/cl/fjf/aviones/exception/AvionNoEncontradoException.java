package cl.fjf.aviones.exception;

// Se lanza cuando se busca un avión por ID y no existe en la base de datos.
public class AvionNoEncontradoException extends RuntimeException {

    public AvionNoEncontradoException(Long id) {
        super("No se encontró un avión con ID " + id + ".");
    }
}
