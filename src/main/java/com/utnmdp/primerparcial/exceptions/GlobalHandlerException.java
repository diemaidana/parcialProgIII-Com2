package com.utnmdp.primerparcial.exceptions;

import com.utnmdp.primerparcial.features.pasajeros.dto.ReembolsoDto;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class GlobalHandlerException {
    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ResponseEntity<String> handleRecursoNoEncontrado(RecursoNoEncontradoException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
    }

    @ExceptionHandler(RecursoExistenteException.class)
    public ResponseEntity<String> handleRecursoExistente(RecursoExistenteException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(ex.getMessage());
    }

    @ExceptionHandler(ReglaNegocioException.class)
    public ResponseEntity<String> handleReglaNegocio(ReglaNegocioException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(ex.getMessage());
    }

    @ExceptionHandler(ReembolsarReservaException.class)
    public ResponseEntity<ReembolsoDto> handleReembolso(ReembolsarReservaException ex) {
        ReembolsoDto reembolsoDto = new ReembolsoDto(
                ex.getMessage(),
                ex.getCodigoReserva(),
                ex.getFechaReembolso(),
                ex.getMontoReembolsado());

        return ResponseEntity.status(HttpStatus.CONFLICT).body(reembolsoDto);
    }
}
