package cl.fjf.pasajes.exception;

import java.time.LocalDateTime;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

// Intercepta las excepciones del dominio y las convierte en respuestas HTTP claras con formato JSON.
// Así el controller solo escribe el "camino feliz" y las reglas de negocio quedan en el service.
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(PasajeNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleNotFound(PasajeNotFoundException ex) {
        return buildResponse(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    // Regla 3 y 4: no se puede modificar ni eliminar un pasaje ya vendido
    @ExceptionHandler(PasajeYaVendidoException.class)
    public ResponseEntity<Map<String, Object>> handleYaVendido(PasajeYaVendidoException ex) {
        return buildResponse(HttpStatus.CONFLICT, ex.getMessage());
    }

    // Regla 1: la fecha del pasaje no puede ser anterior a hoy
    @ExceptionHandler(FechaInvalidaException.class)
    public ResponseEntity<Map<String, Object>> handleFechaInvalida(FechaInvalidaException ex) {
        return buildResponse(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    // Arma la respuesta de error con timestamp, código HTTP y mensaje descriptivo
    private ResponseEntity<Map<String, Object>> buildResponse(HttpStatus status, String mensaje) {
        return ResponseEntity.status(status).body(Map.of(
                "timestamp", LocalDateTime.now().toString(),
                "status", status.value(),
                "error", status.getReasonPhrase(),
                "mensaje", mensaje
        ));
    }

}
