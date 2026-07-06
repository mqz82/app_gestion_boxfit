package com.boxfit.api.miembro;

import com.boxfit.api.miembro.dto.*;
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
    // private final ServicioScoring servicioScoring;

    public ControladorMiembro(ServicioMiembro servicioMiembro) { //, ServicioScoring servicioScoring) {
        this.servicioMiembro = servicioMiembro;
        // this.servicioScoring = servicioScoring;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('DUENO', 'ADMIN', 'ENTRENADOR')")
    public ResponseEntity<List<RespuestaMiembro>> listarMiembros(
            @RequestParam(required = false) String busqueda,
            @RequestParam(required = false) String filtro) {
        return ResponseEntity.ok(servicioMiembro.listarMiembros(busqueda, filtro));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('DUENO', 'ADMIN', 'ENTRENADOR')")
    public ResponseEntity<RespuestaMiembro> obtenerMiembro(@PathVariable UUID id) {
        return ResponseEntity.ok(servicioMiembro.obtenerMiembro(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('DUENO', 'ADMIN')")
    public ResponseEntity<RespuestaMiembro> crearMiembro(
            @Valid @RequestBody SolicitudCrearMiembro solicitud) {
        return ResponseEntity.status(HttpStatus.CREATED).body(servicioMiembro.crearMiembro(solicitud));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('DUENO', 'ADMIN')")
    public ResponseEntity<RespuestaMiembro> actualizarMiembro(
            @PathVariable UUID id,
            @Valid @RequestBody SolicitudActualizarMiembro solicitud) {
        return ResponseEntity.ok(servicioMiembro.actualizarMiembro(id, solicitud));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('DUENO', 'ADMIN')")
    public ResponseEntity<Void> desactivarMiembro(@PathVariable UUID id) {
        servicioMiembro.desactivarMiembro(id);
        return ResponseEntity.noContent().build();
    }

/*
    @PostMapping("/{id}/recalcular-score")
    @PreAuthorize("hasAnyRole('DUENO', 'ADMIN', 'ENTRENADOR')")
    public ResponseEntity<Void> recalcularScore(@PathVariable UUID id) {
        servicioScoring.recalcularScoreMiembro(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/recalcular-scores")
    @PreAuthorize("hasAnyRole('DUENO', 'ADMIN')")
    public ResponseEntity<Void> recalcularScores() {
        servicioScoring.recalcularScores();
        return ResponseEntity.ok().build();
    }
    */

    @PostMapping("/{id}/activar-membresia")
    @PreAuthorize("hasAnyRole('DUENO', 'ADMIN')")
    public ResponseEntity<RespuestaMembresiaMiembro> activarMembresia(
            @PathVariable UUID id,
            @Valid @RequestBody SolicitudActivarMembresia solicitud) {
        return ResponseEntity.ok(servicioMiembro.activarMembresia(id, solicitud));
    }

    @GetMapping("/{id}/membresia")
    @PreAuthorize("hasAnyRole('DUENO', 'ADMIN', 'ENTRENADOR')")
    public ResponseEntity<RespuestaMembresiaMiembro> obtenerMembresia(@PathVariable UUID id) {
        RespuestaMembresiaMiembro membresia = servicioMiembro.obtenerMembresia(id);
        if (membresia == null) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(membresia);
    }

    @GetMapping("/me/perfil")
    @PreAuthorize("hasRole('MIEMBRO')")
    public ResponseEntity<RespuestaMiembro> obtenerPerfil() {
        return ResponseEntity.ok(RespuestaMiembro.desdeEntidad(servicioMiembro.obtenerMiembroActual()));
    }

    @GetMapping("/me/membresia")
    @PreAuthorize("hasRole('MIEMBRO')")
    public ResponseEntity<RespuestaMembresiaMiembro> obtenerMiMembresia() {
        RespuestaMembresiaMiembro membresia = servicioMiembro.obtenerMembresia(servicioMiembro.obtenerMiembroActual().getId());
        if (membresia == null) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(membresia);
    }

    @GetMapping("/me/dashboard")
    @PreAuthorize("hasRole('MIEMBRO')")
    public ResponseEntity<RespuestaDashboardMiembro> obtenerDashboard() {
        return ResponseEntity.ok(servicioMiembro.obtenerDashboardMiembro());
    }

    @PostMapping("/me/solicitar-plan")
    @PreAuthorize("hasRole('MIEMBRO')")
    public ResponseEntity<Void> solicitarPlan(@RequestBody SolicitudPlan solicitud) {
        servicioMiembro.solicitarPlan(solicitud.getPlanId());
        return ResponseEntity.ok().build();
    }

    public static class SolicitudPlan {
        private UUID planId;
        public UUID getPlanId() { return planId; }
        public void setPlanId(UUID planId) { this.planId = planId; }
    }

    @GetMapping("/vencimientos")
    @PreAuthorize("hasAnyRole('DUENO', 'ADMIN')")
    public ResponseEntity<List<RespuestaMiembro>> listarVencimientos(@RequestParam(defaultValue = "7") int rango) {
        return ResponseEntity.ok(servicioMiembro.listarVencimientos(rango));
    }
}
