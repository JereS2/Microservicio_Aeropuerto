package cl.fjf.torrecontrol.exception;

// Se lanza cuando se busca una pista por ID y no existe en la base de datos.
public class PistaNoEncontradaException extends RuntimeException {

    public PistaNoEncontradaException(Long id) {
        super("No se encontró una pista con ID " + id + ".");
    }
}
