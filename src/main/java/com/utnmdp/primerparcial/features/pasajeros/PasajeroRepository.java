package com.utnmdp.primerparcial.features.pasajeros;

import com.utnmdp.primerparcial.features.pasajeros.dto.PasajeroResponseDto;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PasajeroRepository extends JpaRepository<Pasajero, Long> {
    boolean existsByPasaporte(String pasaporte);

    List<Pasajero> findByNombreApellidoContainingAndPasaporte(String nombreApellido, String pasaporte);

    List<Pasajero> findByNombreApellidoContaining(String nombreApellido);

    List<Pasajero> findByPasaporte(String pasaporte);
}
