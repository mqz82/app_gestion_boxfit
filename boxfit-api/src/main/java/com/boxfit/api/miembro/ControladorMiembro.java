package com.boxfit.api.miembro;

import com.boxfit.api.miembro.dto.RespuestaMiembro;
import com.boxfit.api.miembro.dto.SolicitudActualizarMiembro;
import com.boxfit.api.miembro.dto.SolicitudCrearMiembro;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/miembros")
public class ControladorMiembro {

    private final ServicioMiembro servicioMiembro;
    private final ServicioScoring servicioScoring;

    public ControladorMiembro(ServicioMiembro servicioMiembro, ServicioScoring servicioScoring) {
        this.servicioMiembro = servicioMiembro;
        this.servicioScoring = servicioScoring;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('DUENO', 'ENTRENADOR')")
    public ResponseEntity<List<RespuestaMiembro>> listarMiembros(
            @RequestParam(required = false) String busqueda) {
        return ResponseEntity.ok(servicioMiembro.listarMiembros(busqueda));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('DUENO', 'ENTRENADOR')")
    public ResponseEntity<RespuestaMiembro> obtenerMiembro(@PathVariable UUID id) {
        return ResponseEntity.ok(servicioMiembro.obtenerMiembro(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('DUENO')")
    public ResponseEntity<RespuestaMiembro> crearMiembro(
            @Valid @RequestBody SolicitudCrearMiembro solicitud) {
        return ResponseEntity.status(HttpStatus.CREATED).body(servicioMiembro.crearMiembro(solicitud));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('DUENO')")
    public ResponseEntity<RespuestaMiembro> actualizarMiembro(
            @PathVariable UUID id,
            @Valid @RequestBody SolicitudActualizarMiembro solicitud) {
        return ResponseEntity.ok(servicioMiembro.actualizarMiembro(id, solicitud));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('DUENO')")
    public ResponseEntity<Void> desactivarMiembro(@PathVariable UUID id) {
        servicioMiembro.desactivarMiembro(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/recalcular-score")
    @PreAuthorize("hasAnyRole('DUENO', 'ENTRENADOR')")
    public ResponseEntity<Void> recalcularScore(@PathVariable UUID id) {
        servicioScoring.recalcularScoreMiembro(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/recalcular-scores")
    @PreAuthorize("hasRole('DUENO')")
    public ResponseEntity<Void> recalcularScores() {
        servicioScoring.recalcularScores();
        return ResponseEntity.ok().build();
    }
}
