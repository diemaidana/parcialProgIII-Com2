package com.utnmdp.primerparcial.features.pasajeros.dto;

import jakarta.validation.constraints.NotBlank;

public record PasajeroRequestDto(
        @NotBlank(message = "El nombre y apellido son obligatorios")
        String nombreApellido,

        @NotBlank(message = "El pasaporte es obligatorio")
        String pasaporte
) {
}
