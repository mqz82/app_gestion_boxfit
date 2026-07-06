package com.boxfit.api.entrenador;

import com.boxfit.api.entrenador.dto.RespuestaEntrenador;
import com.boxfit.api.entrenador.dto.SolicitudActualizarEntrenador;
import com.boxfit.api.entrenador.dto.SolicitudCrearEntrenador;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/entrenadores")
public class ControladorEntrenador {

    private final ServicioEntrenador servicioEntrenador;

    public ControladorEntrenador(ServicioEntrenador servicioEntrenador) {
        this.servicioEntrenador = servicioEntrenador;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('DUENO', 'ADMIN')")
    public ResponseEntity<List<RespuestaEntrenador>> listarEntrenadores() {
        return ResponseEntity.ok(servicioEntrenador.listarEntrenadores());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('DUENO', 'ADMIN')")
    public ResponseEntity<RespuestaEntrenador> obtenerEntrenador(@PathVariable UUID id) {
        return ResponseEntity.ok(servicioEntrenador.obtenerEntrenador(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('DUENO', 'ADMIN')")
    public ResponseEntity<RespuestaEntrenador> crearEntrenador(
            @Valid @RequestBody SolicitudCrearEntrenador solicitud) {
        return ResponseEntity.status(HttpStatus.CREATED).body(servicioEntrenador.crearEntrenador(solicitud));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('DUENO', 'ADMIN')")
    public ResponseEntity<RespuestaEntrenador> actualizarEntrenador(
            @PathVariable UUID id,
            @Valid @RequestBody SolicitudActualizarEntrenador solicitud) {
        return ResponseEntity.ok(servicioEntrenador.actualizarEntrenador(id, solicitud));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('DUENO', 'ADMIN')")
    public ResponseEntity<Void> desactivarEntrenador(@PathVariable UUID id) {
        servicioEntrenador.desactivarEntrenador(id);
        return ResponseEntity.noContent().build();
    }
}
