package com.utnmdp.primerparcial.features.vuelos;

import jakarta.validation.constraints.NotNull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface VueloRepository extends JpaRepository<Vuelo, Long> {
    Optional<Vuelo> findByCodigo(UUID uuid);

    List<Vuelo> findByOrigenAndDestinoAndFechaAfterOrderByFechaAsc(String origen, String destino, LocalDateTime fecha);
}
