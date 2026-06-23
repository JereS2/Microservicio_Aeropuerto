package cl.fjf.torrecontrol.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

// Intercepta las excepciones del dominio y las convierte en respuestas HTTP claras.
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(PistaNoEncontradaException.class)
    public ResponseEntity<String> handleNotFound(PistaNoEncontradaException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
    }

    // Regla 1: no eliminar pista operativa
    @ExceptionHandler(PistaOperativaException.class)
    public ResponseEntity<String> handlePistaOperativa(PistaOperativaException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
    }

    // Regla 2: longitud mínima no cumplida
    @ExceptionHandler(LongitudPistaInvalidaException.class)
    public ResponseEntity<String> handleLongitudInvalida(LongitudPistaInvalidaException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
    }

    // Regla 3: aeropuerto no puede quedar sin pistas operativas
    @ExceptionHandler(AeropuertoSinPistasOperativasException.class)
    public ResponseEntity<String> handleSinPistas(AeropuertoSinPistasOperativasException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
    }
}
