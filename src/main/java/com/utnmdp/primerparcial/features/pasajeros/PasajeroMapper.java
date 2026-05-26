package com.utnmdp.primerparcial.features.pasajeros;

import com.utnmdp.primerparcial.features.pasajeros.dto.PasajeroRequestDto;
import com.utnmdp.primerparcial.features.pasajeros.dto.PasajeroResponseDto;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface PasajeroMapper {
    Pasajero toEntity(PasajeroRequestDto pasajeroRequestDto);

    PasajeroResponseDto toDto(Pasajero pasajero);
}
