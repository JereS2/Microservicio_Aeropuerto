package cl.fjf.torrecontrol.exception;

// Regla 3: el aeropuerto siempre debe tener al menos una pista operativa.
// Se lanza cuando se intenta enviar a mantenimiento la última pista disponible.
public class AeropuertoSinPistasOperativasException extends RuntimeException {

    public AeropuertoSinPistasOperativasException() {
        super("No se puede enviar esta pista a mantenimiento: el aeropuerto quedaría sin pistas operativas. " +
              "Debe haber al menos una pista operativa en todo momento.");
    }
}
