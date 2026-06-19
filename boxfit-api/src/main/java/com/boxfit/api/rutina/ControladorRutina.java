package com.boxfit.api.rutina;

import com.boxfit.api.rutina.dto.RespuestaRutina;
import com.boxfit.api.rutina.dto.SolicitudActualizarRutina;
import com.boxfit.api.rutina.dto.SolicitudCrearRutina;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/rutinas")
public class ControladorRutina {

    private final ServicioRutina servicioRutina;

    public ControladorRutina(ServicioRutina servicioRutina) {
        this.servicioRutina = servicioRutina;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('DUENO', 'ENTRENADOR')")
    public ResponseEntity<List<RespuestaRutina>> listarRutinas() {
        return ResponseEntity.ok(servicioRutina.listarRutinas());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('DUENO', 'ENTRENADOR')")
    public ResponseEntity<RespuestaRutina> obtenerRutina(@PathVariable UUID id) {
        return ResponseEntity.ok(servicioRutina.obtenerRutina(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('DUENO', 'ENTRENADOR')")
    public ResponseEntity<RespuestaRutina> crearRutina(
            @Valid @RequestBody SolicitudCrearRutina solicitud) {
        return ResponseEntity.status(HttpStatus.CREATED).body(servicioRutina.crearRutina(solicitud));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('DUENO', 'ENTRENADOR')")
    public ResponseEntity<RespuestaRutina> actualizarRutina(
            @PathVariable UUID id,
            @Valid @RequestBody SolicitudActualizarRutina solicitud) {
        return ResponseEntity.ok(servicioRutina.actualizarRutina(id, solicitud));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('DUENO')")
    public ResponseEntity<Void> eliminarRutina(@PathVariable UUID id) {
        servicioRutina.eliminarRutina(id);
        return ResponseEntity.noContent().build();
    }
}
