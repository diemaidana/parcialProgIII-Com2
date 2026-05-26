package com.utnmdp.primerparcial.features.reservas.dto;

import com.utnmdp.primerparcial.features.reservas.EstadoReserva;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record ReservaResponseDto(
        UUID codigoReserva,
        LocalDateTime fechaReserva,
        BigDecimal montoAbonado,
        EstadoReserva estado,
        Long idPasajero,
        Long idVuelo
) {
}
