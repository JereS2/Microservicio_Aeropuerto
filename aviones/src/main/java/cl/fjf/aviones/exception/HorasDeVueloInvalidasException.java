package cl.fjf.aviones.exception;

// Regla 3: un avión recién registrado debe ingresar al sistema con exactamente 0 horas de vuelo.
// El sistema es la fuente de verdad del historial de horas; no se aceptan horas predefinidas.
public class HorasDeVueloInvalidasException extends RuntimeException {

    public HorasDeVueloInvalidasException(double horas) {
        super("Un avión nuevo debe registrarse con 0 horas de vuelo. Se recibió: " + horas + ".");
    }
}
