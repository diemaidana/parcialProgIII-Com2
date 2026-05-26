package com.utnmdp.primerparcial.exceptions;

import com.utnmdp.primerparcial.features.pasajeros.dto.ReembolsoDto;
import com.utnmdp.primerparcial.features.reservas.Reserva;
import lombok.Getter;
import org.springframework.cglib.core.Local;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
public class ReembolsarReservaException extends RuntimeException {
    private UUID codigoReserva;
    private LocalDateTime fechaReembolso;
    private BigDecimal montoReembolsado;

    public ReembolsarReservaException(
            UUID codigoReserva,
            LocalDateTime fechaReembolso,
            BigDecimal montoReembolsado,
            String message
    ) {
        super(message);
        this.codigoReserva = codigoReserva;
        this.fechaReembolso = fechaReembolso;
        this.montoReembolsado = montoReembolsado;
    }



}
