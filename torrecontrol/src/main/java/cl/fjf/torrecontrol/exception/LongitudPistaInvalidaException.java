package cl.fjf.torrecontrol.exception;

// Regla 2: se lanza cuando se intenta crear una pista con menos de 800 metros.
// Las aeronaves comerciales requieren ese mínimo para operar con seguridad.
public class LongitudPistaInvalidaException extends RuntimeException {

    public LongitudPistaInvalidaException(int longitud) {
        super("La longitud de la pista (" + longitud + " m) no cumple el mínimo operacional de 800 metros " +
              "exigido por la normativa de aviación civil.");
    }
}
