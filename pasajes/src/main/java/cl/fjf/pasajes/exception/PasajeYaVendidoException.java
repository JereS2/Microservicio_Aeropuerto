package cl.fjf.pasajes.exception;

// Regla 3 y 4: se lanza cuando se intenta eliminar o vender un pasaje que ya fue vendido.
// La venta de un pasaje es una operación irreversible.
public class PasajeYaVendidoException extends RuntimeException {
    public PasajeYaVendidoException(Long id) {
        super("El pasaje con id " + id + " ya fue vendido y no puede modificarse");
    }
}
