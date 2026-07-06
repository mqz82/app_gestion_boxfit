package com.boxfit.api.asistencia;

import com.boxfit.api.asistencia.dto.RespuestaCheckIn;
import com.boxfit.api.asistencia.dto.SolicitudCheckIn;
import com.boxfit.api.asistencia.dto.SolicitudCheckInManual;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/asistencias")
public class ControladorAsistencia {

    private final ServicioAsistencia servicioAsistencia;

    public ControladorAsistencia(ServicioAsistencia servicioAsistencia) {
        this.servicioAsistencia = servicioAsistencia;
    }

    @PostMapping("/check-in")
    @PreAuthorize("hasRole('MIEMBRO')")
    public ResponseEntity<RespuestaCheckIn> hacerCheckIn(@Valid @RequestBody SolicitudCheckIn solicitud) {
        return ResponseEntity.ok(servicioAsistencia.hacerCheckIn(solicitud, "APP_MIEMBRO"));
    }

    @PostMapping("/check-in/manual")
    @PreAuthorize("hasAnyRole('DUENO', 'ADMIN', 'ENTRENADOR')")
    public ResponseEntity<RespuestaCheckIn> hacerCheckInManual(@Valid @RequestBody SolicitudCheckInManual solicitud) {
        return ResponseEntity.ok(servicioAsistencia.hacerCheckInManual(solicitud));
    }

    @PutMapping("/{id}/estado")
    @PreAuthorize("hasAnyRole('DUENO', 'ADMIN', 'ENTRENADOR')")
    public ResponseEntity<EntidadAsistencia> actualizarEstado(@PathVariable UUID id, @RequestBody String estado) {
        return ResponseEntity.ok(servicioAsistencia.actualizarEstadoAsistencia(id, estado));
    }

    @GetMapping("/reporte")
    @PreAuthorize("hasAnyRole('DUENO', 'ADMIN', 'ENTRENADOR')")
    public ResponseEntity<List<EntidadAsistencia>> obtenerReporteAsistencias(
            @RequestParam(required = false) UUID miembroId,
            @RequestParam(required = false) UUID claseId,
            @RequestParam(required = false) LocalDate desde,
            @RequestParam(required = false) LocalDate hasta) {
        return ResponseEntity.ok(servicioAsistencia.obtenerReporteAsistencias(miembroId, claseId, desde, hasta));
    }
}
