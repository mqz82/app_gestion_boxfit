package com.boxfit.api.miembro;

import com.boxfit.api.miembro.dto.RespuestaDashboardMiembro;
import com.boxfit.api.miembro.dto.RespuestaMiembro;
import com.boxfit.api.miembro.dto.SolicitudActualizarMiembro;
import com.boxfit.api.miembro.dto.SolicitudCrearMiembro;
import com.boxfit.api.seguridad.UsuarioPrincipal;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/miembros")
public class ControladorMiembro {

    private final ServicioMiembro servicioMiembro;
    private final ServicioScoring servicioScoring;
    private final RepositorioMiembro repositorioMiembro;

    public ControladorMiembro(ServicioMiembro servicioMiembro, ServicioScoring servicioScoring, RepositorioMiembro repositorioMiembro) {
        this.servicioMiembro = servicioMiembro;
        this.servicioScoring = servicioScoring;
        this.repositorioMiembro = repositorioMiembro;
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

    @GetMapping("/me/perfil")
    @PreAuthorize("hasRole('MIEMBRO')")
    public ResponseEntity<RespuestaMiembro> obtenerPerfil() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        UsuarioPrincipal principal = (UsuarioPrincipal) auth.getPrincipal();
        EntidadMiembro miembro = repositorioMiembro.findAll().stream()
                .filter(m -> m.getUsuarioId() != null && m.getUsuarioId().equals(principal.getId()))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Miembro no encontrado"));
        return ResponseEntity.ok(RespuestaMiembro.desdeEntidad(miembro));
    }

    @GetMapping("/me/dashboard")
    @PreAuthorize("hasRole('MIEMBRO')")
    public ResponseEntity<RespuestaDashboardMiembro> obtenerDashboard() {
        return ResponseEntity.ok(servicioMiembro.obtenerDashboardMiembro());
    }
}
