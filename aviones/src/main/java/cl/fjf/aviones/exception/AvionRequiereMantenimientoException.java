package cl.fjf.aviones.exception;

// Regla 2: un avión que superó el límite de horas de vuelo no puede volver a estar disponible
// hasta que pase por mantenimiento (acción externa al sistema).
public class AvionRequiereMantenimientoException extends RuntimeException {

    public AvionRequiereMantenimientoException(Long id, double horas, double limite) {
        super("El avión con ID " + id + " acumuló " + horas + " horas de vuelo "
                + "(límite: " + limite + "). Debe pasar por mantenimiento antes de ser activado.");
    }
}
