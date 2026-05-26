package com.utnmdp.primerparcial.features.reservas;

import com.utnmdp.primerparcial.features.pasajeros.dto.ReembolsoDto;
import com.utnmdp.primerparcial.features.reservas.dto.ReservaRequestDto;
import com.utnmdp.primerparcial.features.reservas.dto.ReservaResponseDto;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reservas")
@RequiredArgsConstructor
public class ReservaController {
    private final ReservaService reservaService;

    @PostMapping
    public ResponseEntity<ReservaResponseDto> create(@Valid @RequestBody ReservaRequestDto reservaRequestDto) {
        ReservaResponseDto reservaResponseDto = reservaService.create(reservaRequestDto);

        return ResponseEntity.status(HttpStatus.CREATED).body(reservaResponseDto);
    }

    @PostMapping("/{id}/cancelar")
    public ResponseEntity<ReembolsoDto> cancelarReserva(@PathVariable Long id) {
        return ResponseEntity.ok(reservaService.cancelar(id));
    }

    @PostMapping("/{id}/confirmar")
    public ResponseEntity<Object> confirmarReserva(@PathVariable Long id) {
        return ResponseEntity.ok(reservaService.confirmarReserva(id));
    }
}
