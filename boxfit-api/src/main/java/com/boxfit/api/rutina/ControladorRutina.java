package com.boxfit.api.rutina;

import com.boxfit.api.gimnasio.ContextoGimnasio;
import com.boxfit.api.rutina.dto.RespuestaRutina;
import com.boxfit.api.rutina.dto.SolicitudActualizarRutina;
import com.boxfit.api.rutina.dto.SolicitudCrearRutina;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/rutinas")
public class ControladorRutina {

    private final ServicioRutina servicioRutina;
    private final RepositorioRutina repositorioRutina;

    public ControladorRutina(ServicioRutina servicioRutina, RepositorioRutina repositorioRutina) {
        this.servicioRutina = servicioRutina;
        this.repositorioRutina = repositorioRutina;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('DUENO', 'ADMIN', 'ENTRENADOR')")
    public ResponseEntity<List<RespuestaRutina>> listarRutinas() {
        return ResponseEntity.ok(servicioRutina.listarRutinas());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('DUENO', 'ADMIN', 'ENTRENADOR')")
    public ResponseEntity<RespuestaRutina> obtenerRutina(@PathVariable UUID id) {
        return ResponseEntity.ok(servicioRutina.obtenerRutina(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('DUENO', 'ADMIN', 'ENTRENADOR')")
    public ResponseEntity<RespuestaRutina> crearRutina(
            @Valid @RequestBody SolicitudCrearRutina solicitud) {
        return ResponseEntity.status(HttpStatus.CREATED).body(servicioRutina.crearRutina(solicitud));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('DUENO', 'ADMIN', 'ENTRENADOR')")
    public ResponseEntity<RespuestaRutina> actualizarRutina(
            @PathVariable UUID id,
            @Valid @RequestBody SolicitudActualizarRutina solicitud) {
        return ResponseEntity.ok(servicioRutina.actualizarRutina(id, solicitud));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('DUENO', 'ADMIN')")
    public ResponseEntity<Void> eliminarRutina(@PathVariable UUID id) {
        servicioRutina.eliminarRutina(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/del-dia")
    @PreAuthorize("hasAnyRole('DUENO', 'ADMIN', 'ENTRENADOR', 'MIEMBRO')")
    public ResponseEntity<RespuestaRutina> obtenerRutinaDelDia() {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();
        LocalDate hoy = LocalDate.now();

        EntidadRutina rutina = repositorioRutina.findByGimnasioId(gimnasioId).stream()
                .filter(r -> r.getFechaProgramada() != null && r.getFechaProgramada().equals(hoy))
                .findFirst()
                .orElse(null);

        if (rutina == null) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(RespuestaRutina.desdeEntidad(rutina));
    }
}
