package cl.fjf.torrecontrol.exception;

// Regla 1: se lanza cuando se intenta eliminar una pista que está operativa.
// Una pista activa puede estar siendo usada; debe pasar a mantenimiento primero.
public class PistaOperativaException extends RuntimeException {

    public PistaOperativaException(Long id) {
        super("La pista con ID " + id + " está operativa y no puede ser eliminada. " +
              "Debe ponerse en mantenimiento primero.");
    }
}
