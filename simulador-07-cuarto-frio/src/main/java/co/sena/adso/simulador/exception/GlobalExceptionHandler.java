package co.sena.adso.simulador.exception;

import co.sena.adso.simulador.dto.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(SimuladorException.class)
    public ResponseEntity<ErrorResponse> manejarSimuladorException(SimuladorException ex) {
        ErrorResponse error = new ErrorResponse(ex.getCodigo(), ex.getMessage());
        return ResponseEntity.status(ex.getStatus()).body(error);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> manejarJsonInvalido(HttpMessageNotReadableException ex) {
        ErrorResponse error = new ErrorResponse(
                "SOLICITUD_INVALIDA",
                "Falta un campo obligatorio o algún campo tiene un tipo incorrecto."
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }
}
