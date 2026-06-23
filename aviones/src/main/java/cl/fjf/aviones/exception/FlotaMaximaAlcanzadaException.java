package cl.fjf.aviones.exception;

// Regla 4: el aeropuerto tiene un cupo máximo de aviones operando simultáneamente.
// Si ese cupo está lleno, ningún otro avión puede despegar hasta que uno aterrice.
public class FlotaMaximaAlcanzadaException extends RuntimeException {

    public FlotaMaximaAlcanzadaException(long enVuelo, long maximo) {
        super("La flota ya tiene " + enVuelo + " aviones en vuelo (máximo permitido: " + maximo + "). "
                + "Debe aterrizar un avión antes de despachar otro.");
    }
}
