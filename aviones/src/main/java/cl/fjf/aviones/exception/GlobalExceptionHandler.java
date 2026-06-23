package cl.fjf.aviones.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

// Intercepta excepciones lanzadas desde cualquier controller y las convierte en respuestas HTTP.
// Así el controller solo escribe el "camino feliz" y las reglas de negocio quedan en el service.
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(AvionNoEncontradoException.class)
    public ResponseEntity<String> handleNotFound(AvionNoEncontradoException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
    }

    // Regla 1
    @ExceptionHandler(AvionEnVueloException.class)
    public ResponseEntity<String> handleEnVuelo(AvionEnVueloException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
    }

    // Regla 2
    @ExceptionHandler(AvionRequiereMantenimientoException.class)
    public ResponseEntity<String> handleMantenimiento(AvionRequiereMantenimientoException e) {
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(e.getMessage());
    }

    // Regla 3
    @ExceptionHandler(HorasDeVueloInvalidasException.class)
    public ResponseEntity<String> handleHorasInvalidas(HorasDeVueloInvalidasException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
    }

    // Regla 4
    @ExceptionHandler(FlotaMaximaAlcanzadaException.class)
    public ResponseEntity<String> handleFlotaLlena(FlotaMaximaAlcanzadaException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
    }
}
