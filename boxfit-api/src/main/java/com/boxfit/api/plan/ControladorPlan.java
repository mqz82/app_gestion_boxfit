package com.boxfit.api.plan;

import com.boxfit.api.plan.dto.RespuestaPlan;
import com.boxfit.api.plan.dto.SolicitudCrearPlan;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/planes")
public class ControladorPlan {

    private final ServicioPlan servicioPlan;

    public ControladorPlan(ServicioPlan servicioPlan) {
        this.servicioPlan = servicioPlan;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('DUENO', 'ADMIN', 'ENTRENADOR', 'MIEMBRO')")
    public ResponseEntity<List<RespuestaPlan>> listarPlanes() {
        return ResponseEntity.ok(servicioPlan.listarPlanes());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('DUENO', 'ADMIN', 'ENTRENADOR', 'MIEMBRO')")
    public ResponseEntity<RespuestaPlan> obtenerPlan(@PathVariable UUID id) {
        return ResponseEntity.ok(servicioPlan.obtenerPlan(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('DUENO', 'ADMIN')")
    public ResponseEntity<RespuestaPlan> crearPlan(@Valid @RequestBody SolicitudCrearPlan solicitud) {
        return ResponseEntity.status(HttpStatus.CREATED).body(servicioPlan.crearPlan(solicitud));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('DUENO', 'ADMIN')")
    public ResponseEntity<RespuestaPlan> actualizarPlan(@PathVariable UUID id, @Valid @RequestBody SolicitudCrearPlan solicitud) {
        return ResponseEntity.ok(servicioPlan.actualizarPlan(id, solicitud));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('DUENO', 'ADMIN')")
    public ResponseEntity<Void> eliminarPlan(@PathVariable UUID id) {
        servicioPlan.eliminarPlan(id);
        return ResponseEntity.noContent().build();
    }
}
