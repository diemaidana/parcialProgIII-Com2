package com.utnmdp.primerparcial.features.pasajeros;

import com.utnmdp.primerparcial.exceptions.RecursoExistenteException;
import com.utnmdp.primerparcial.exceptions.RecursoNoEncontradoException;
import com.utnmdp.primerparcial.exceptions.ReglaNegocioException;
import com.utnmdp.primerparcial.features.pasajeros.dto.PasajeroRequestDto;
import com.utnmdp.primerparcial.features.pasajeros.dto.PasajeroResponseDto;
import com.utnmdp.primerparcial.features.reservas.EstadoReserva;
import com.utnmdp.primerparcial.features.reservas.ReservaRepository;
import com.utnmdp.primerparcial.features.vuelos.VueloRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PasajeroService {
    private final PasajeroRepository pasajeroRepository;
    private final PasajeroMapper pasajeroMapper;

    private final VueloRepository vueloRepository;
    private final ReservaRepository reservaRepository;

    @Transactional
    public PasajeroResponseDto create(PasajeroRequestDto pasajeroRequestDto) {
        if(pasajeroRepository.existsByPasaporte(pasajeroRequestDto.pasaporte())){
            throw new RecursoExistenteException("El pasajero con pasaporte " + pasajeroRequestDto.pasaporte() + " ya existe.");
        }

        Pasajero pasajero = pasajeroMapper.toEntity(pasajeroRequestDto);

        pasajero.setActivo(true);
        pasajero.setEsFrecuenteVip(false);

        return pasajeroMapper.toDto(pasajeroRepository.save(pasajero));
    }

    public List<PasajeroResponseDto> getPasajeros(String nombreApellido, String pasaporte) {
        if(nombreApellido != null && pasaporte != null) {
            return pasajeroRepository.findByNombreApellidoContainingAndPasaporte(nombreApellido, pasaporte)
                    .stream()
                    .map(pasajeroMapper::toDto)
                    .toList();
        }

        if(nombreApellido != null) {
            return pasajeroRepository.findByNombreApellidoContaining(nombreApellido)
                    .stream()
                    .map(pasajeroMapper::toDto)
                    .toList();
        }

        if(pasaporte != null) {
            return pasajeroRepository.findByPasaporte(pasaporte)
                    .stream()
                    .map(pasajeroMapper::toDto)
                    .toList();
        }

        return pasajeroRepository.findAll()
                .stream()
                .map(pasajeroMapper::toDto)
                .toList();
    }

    public List<PasajeroResponseDto> getPasajerosByVuelo(Long idVuelo) {
        if(!vueloRepository.existsById(idVuelo)) {
            throw new RecursoNoEncontradoException("El vuelo con id: " + idVuelo + " no existe.");
        }

        return reservaRepository.findByVueloId(idVuelo)
                .stream()
                .map(reserva -> pasajeroMapper.toDto(reserva.getPasajero()))
                .toList();
    }

    @Transactional
    public void bajaPasajero(Long id) {
        Pasajero pasajero = pasajeroRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("El pasajero con id: " + id + " no existe."));

        if(!reservaRepository.findByPasajeroIdAndEstado(pasajero.getId(), EstadoReserva.PENDIENTE).isEmpty()) {
            throw new ReglaNegocioException("El pasajero tiene reservas pendientes.");
        }
        pasajero.setActivo(false);

        pasajeroRepository.save(pasajero);
    }
}
