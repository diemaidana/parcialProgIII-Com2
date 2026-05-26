package com.utnmdp.primerparcial.features.vuelos;

import com.utnmdp.primerparcial.features.reservas.Reserva;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "vuelos")
@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Vuelo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true,nullable = false, updatable = false, name = "codigo_vuelo")
    private UUID codigo;

    @Column(nullable = false)
    private String origen;
    @Column(nullable = false)
    private String destino;

    @Column(nullable = false)
    private LocalDateTime fecha;

    @Column(nullable = false,
            name = "capacidad_max",
            columnDefinition = "integer check (capacidad_max >= 0)")
    private Integer capacidad;

    @Column(
            nullable = false,
            columnDefinition = "double check (precio >= 0)"
    )
    private Double precio;

    @OneToMany(mappedBy = "vuelo", orphanRemoval = true)
    private List<Reserva> reservas;
}
