package com.utnmdp.primerparcial.features.pasajeros;

import com.utnmdp.primerparcial.features.pasajeros.dto.PasajeroRequestDto;
import com.utnmdp.primerparcial.features.pasajeros.dto.PasajeroResponseDto;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pasajeros")
@RequiredArgsConstructor
public class PasajeroController {
    private final PasajeroService pasajeroService;

    @PostMapping
    public ResponseEntity<PasajeroResponseDto> create(@Valid @RequestBody PasajeroRequestDto request) {
        PasajeroResponseDto pasajeroResponseDto = pasajeroService.create(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(pasajeroResponseDto);
    }

    @GetMapping
    public ResponseEntity<List<PasajeroResponseDto>> getPasajeros(@RequestParam(required = false) String nombreApellido,
                                                                  @RequestParam(required = false) String pasaporte) {

        return ResponseEntity.ok(pasajeroService.getPasajeros(nombreApellido, pasaporte));
    }

    @GetMapping("/vuelo/{idVuelo}")
    public ResponseEntity<List<PasajeroResponseDto>> getPasajerosByVuelo(@PathVariable Long idVuelo) {
        return ResponseEntity.ok(pasajeroService.getPasajerosByVuelo(idVuelo));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> bajaPasajero(@PathVariable Long id) {
        pasajeroService.bajaPasajero(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
