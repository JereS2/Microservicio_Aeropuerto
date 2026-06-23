package cl.fjf.pasajes.exception;

// Regla 1: se lanza cuando se intenta crear un pasaje con una fecha pasada o igual a hoy.
// Un pasaje debe ser para un vuelo futuro.
public class FechaInvalidaException extends RuntimeException {
    public FechaInvalidaException() {
        super("La fecha del pasaje no puede ser anterior a hoy");
    }
}
