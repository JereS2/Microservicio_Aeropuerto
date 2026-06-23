package cl.fjf.aviones.exception;

// Regla 1: un avión en vuelo no puede ser eliminado del sistema.
// estadoAvion = false significa que el avión está operando actualmente.
public class AvionEnVueloException extends RuntimeException {

    public AvionEnVueloException(Long id) {
        super("El avión con ID " + id + " está en vuelo y no puede ser eliminado.");
    }
}
