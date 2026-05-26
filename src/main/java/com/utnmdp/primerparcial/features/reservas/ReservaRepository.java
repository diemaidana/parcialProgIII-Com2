package com.utnmdp.primerparcial.features.reservas;

import com.utnmdp.primerparcial.features.pasajeros.dto.PasajeroResponseDto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {
    List<Reserva> findByVueloId(Long idVuelo);

    double countByVueloId(Long id);

    Integer countByVueloIdAndEstado(Long id, EstadoReserva estadoReserva);

    List<Reserva> findByPasajeroIdAndEstado(Long pasajeroId, EstadoReserva estadoReserva);
}
