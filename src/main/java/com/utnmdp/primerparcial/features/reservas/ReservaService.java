package com.utnmdp.primerparcial.features.reservas;

import com.utnmdp.primerparcial.exceptions.RecursoNoEncontradoException;
import com.utnmdp.primerparcial.exceptions.ReembolsarReservaException;
import com.utnmdp.primerparcial.exceptions.ReglaNegocioException;
import com.utnmdp.primerparcial.features.pasajeros.Pasajero;
import com.utnmdp.primerparcial.features.pasajeros.PasajeroRepository;
import com.utnmdp.primerparcial.features.pasajeros.dto.ReembolsoDto;
import com.utnmdp.primerparcial.features.reservas.dto.ReservaRequestDto;
import com.utnmdp.primerparcial.features.reservas.dto.ReservaResponseDto;
import com.utnmdp.primerparcial.features.vuelos.Vuelo;
import com.utnmdp.primerparcial.features.vuelos.VueloRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReservaService {
    private final ReservaRepository reservaRepository;
    private final ReservaMapper reservaMapper;

    private final VueloRepository vueloRepository;
    private final PasajeroRepository pasajeroRepository;

    @Transactional
    public ReservaResponseDto create(ReservaRequestDto request) {
        Pasajero pasajero = pasajeroRepository.findById(request.pasajeroId())
                .orElseThrow(() -> new RecursoNoEncontradoException("El pasajero con id " + request.pasajeroId() + " no existe."));

        if(!pasajero.getActivo()) {
            throw new ReglaNegocioException("El pasajero con id: " + request.pasajeroId() + " no se encuentra activo");
        }

        Vuelo vuelo = findVuelo(request.codigoVuelo());

        if(vuelo.getFecha().isBefore(LocalDateTime.now())) {
            throw new ReglaNegocioException("El vuelo tiene fecha pasada.");
        }

        if(isOverbooked(vuelo)){
            throw new ReglaNegocioException("El vuelo sobrepasa la tasa de reservas disponibles.");
        }

        Reserva reserva = reservaMapper.toEntity(request);

        reserva.setFechaReserva(LocalDateTime.now());
        reserva.setEstado(EstadoReserva.PENDIENTE);
        reserva.setVuelo(vuelo);
        reserva.setPasajero(pasajero);
        reserva.setCodigoReserva(UUID.randomUUID());

        return reservaMapper.toDto(reservaRepository.save(reserva));

    }

    @Transactional
    public ReembolsoDto cancelar(Long id) {
        Reserva reserva = findReserva(id);

        BigDecimal montoADevolver = calcularMontoADevolver(reserva);
        reserva.setEstado(EstadoReserva.REEMBOLASADA);
        reservaRepository.save(reserva);
        return new ReembolsoDto(
                "La reserva fue reembolsada",
                reserva.getCodigoReserva(),
                LocalDateTime.now(),
                montoADevolver
        );
    }

    @Transactional
    public ReservaResponseDto confirmarReserva(Long id) {
        Reserva reserva = findReserva(id);

        Vuelo vuelo = reserva.getVuelo();
        if(reservaRepository.countByVueloIdAndEstado(reserva.getVuelo().getId(), EstadoReserva.CONFIRMADA) >= vuelo.getCapacidad()) {
            return reasignarReserva(reserva, vuelo);
        }

        reserva.setEstado(EstadoReserva.CONFIRMADA);

        return reservaMapper.toDto(reservaRepository.save(reserva));
    }

    @Transactional
    private ReservaResponseDto reasignarReserva(Reserva reserva, Vuelo vueloOriginal) {
        Optional<Vuelo> vueloNuevo = vueloRepository.findByOrigenAndDestinoAndFechaAfterOrderByFechaAsc(
                        vueloOriginal.getOrigen(),
                        vueloOriginal.getDestino(),
                        vueloOriginal.getFecha())
                .stream()
                .filter(vuelo -> !isOverbooked(vuelo))
                .findFirst();

        if(vueloNuevo.isEmpty()) {
            reserva.setEstado(EstadoReserva.REEMBOLASADA);
            reservaRepository.save(reserva);

            throw new ReembolsarReservaException(
                    reserva.getCodigoReserva(),
                    LocalDateTime.now(),
                    reserva.getMontoAbonado(),
                    "La reserva fue reembolsada"
            );
        }

        reserva.setEstado(EstadoReserva.REASIGNADA);
        reserva.setVuelo(vueloNuevo.get());
        return reservaMapper.toDto(reservaRepository.save(reserva));
    }

    private Vuelo findVuelo(UUID idVuelo) {
        return vueloRepository.findByCodigo(idVuelo)
                .orElseThrow(() -> new RecursoNoEncontradoException("El vuelo con codigo " + idVuelo + " no existe."));
    }

    private Reserva findReserva(Long id) {
        return reservaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("La reserva con id: " + id + " no existe."));
    }

    private BigDecimal calcularMontoADevolver(Reserva reserva) {
        if(reserva.getVuelo().getFecha().isBefore(LocalDateTime.now().plusHours(48))) {
            return reserva.getMontoAbonado().multiply(BigDecimal.valueOf(0.50));
        }

        if(reserva.getPasajero().getEsFrecuenteVip()){
            return reserva.getMontoAbonado();
        }

        return reserva.getMontoAbonado().multiply(BigDecimal.valueOf(0.70));
    }

    private boolean isOverbooked(Vuelo vuelo) {
        return reservaRepository.countByVueloId(vuelo.getId()) >= (vuelo.getCapacidad() * 1.2);
    }
}
