package com.utnmdp.primerparcial.features.reservas;

import com.utnmdp.primerparcial.features.reservas.dto.ReservaRequestDto;
import com.utnmdp.primerparcial.features.reservas.dto.ReservaResponseDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ReservaMapper {
    Reserva toEntity(ReservaRequestDto reservaRequestDto);

    @Mapping(target = "idPasajero", source = "pasajero.id")
    @Mapping(target = "idVuelo", source = "vuelo.id")
    ReservaResponseDto toDto(Reserva reserva);
}
