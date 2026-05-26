package com.utnmdp.primerparcial.features.reservas.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.util.UUID;

public record ReservaRequestDto(
        @NotNull(message = "El codigo del vuelo es obligatorio.")
        UUID codigoVuelo,

        @NotNull(message = "El id del pasajero es obligatorio.")
        Long pasajeroId,

        @NotNull(message = "El monto es obligatorio")
        @DecimalMin(value = "0.0")
        BigDecimal montoAbonado
) {
}
