package com.utnmdp.primerparcial.features.pasajeros.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record ReembolsoDto(
        String message,
        UUID codigoReserva,
        LocalDateTime fechaReembolso,
        BigDecimal montoAbonado
) {
}
