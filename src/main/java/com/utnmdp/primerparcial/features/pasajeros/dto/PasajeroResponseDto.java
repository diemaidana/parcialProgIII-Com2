package com.utnmdp.primerparcial.features.pasajeros.dto;

public record PasajeroResponseDto(
        String nombreApellido,
        Boolean esFrecuenteVip,
        Boolean activo
) {
}
