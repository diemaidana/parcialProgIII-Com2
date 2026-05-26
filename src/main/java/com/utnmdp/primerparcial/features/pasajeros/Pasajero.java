package com.utnmdp.primerparcial.features.pasajeros;

import com.utnmdp.primerparcial.features.reservas.Reserva;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

import java.util.List;

@Entity
@Table(name = "pasajeros")
@Getter
@Setter
@NoArgsConstructor
public class Pasajero {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nombreApellido;

    @Column(nullable = false, unique = true)
    private String pasaporte;

    @Column(nullable = false)
    private Boolean esFrecuenteVip;

    @Column(nullable = false)
    private Boolean activo;

    @OneToMany(mappedBy = "pasajero", orphanRemoval = true)
    private List<Reserva> reservas;
}
