package com.boxfit.api.reserva;

import com.boxfit.api.reserva.dto.RespuestaReserva;
import com.boxfit.api.reserva.dto.RespuestaTurnoDia;
import com.boxfit.api.reserva.dto.SolicitudCrearReserva;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/reservas")
public class ControladorReserva {

    private final ServicioReserva servicioReserva;

    public ControladorReserva(ServicioReserva servicioReserva) {
        this.servicioReserva = servicioReserva;
    }

    @PostMapping
    @PreAuthorize("hasRole('MIEMBRO')")
    public ResponseEntity<RespuestaReserva> crearReserva(@Valid @RequestBody SolicitudCrearReserva solicitud) {
        return ResponseEntity.status(HttpStatus.CREATED).body(servicioReserva.crearReserva(solicitud));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('MIEMBRO')")
    public ResponseEntity<Void> cancelarReserva(@PathVariable UUID id) {
        servicioReserva.cancelarReserva(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping
    @PreAuthorize("hasRole('MIEMBRO')")
    public ResponseEntity<List<RespuestaReserva>> listarMisReservas() {
        return ResponseEntity.ok(servicioReserva.listarMisReservas());
    }

    @GetMapping("/clase/{claseId}")
    @PreAuthorize("hasAnyRole('DUENO', 'ADMIN', 'ENTRENADOR')")
    public ResponseEntity<RespuestaTurnoDia> listarReservasDeClase(
            @PathVariable UUID claseId) {
        return ResponseEntity.ok(servicioReserva.listarDetalleClase(claseId));
    }

    @GetMapping("/hoy")
    @PreAuthorize("hasAnyRole('DUENO', 'ADMIN', 'ENTRENADOR')")
    public ResponseEntity<List<RespuestaTurnoDia>> listarTurnosHoy() {
        return ResponseEntity.ok(servicioReserva.listarTurnosHoy());
    }

    @GetMapping("/rango")
    @PreAuthorize("hasAnyRole('DUENO', 'ADMIN', 'ENTRENADOR', 'MIEMBRO')")
    public ResponseEntity<List<RespuestaTurnoDia>> listarTurnosRango(
            @RequestParam LocalDate desde, @RequestParam LocalDate hasta) {
        return ResponseEntity.ok(servicioReserva.listarTurnosRango(desde, hasta));
    }

    @GetMapping("/por-clase/{claseId}")
    @PreAuthorize("hasAnyRole('DUENO', 'ADMIN', 'ENTRENADOR')")
    public ResponseEntity<List<RespuestaReserva>> listarReservasPorClase(
            @PathVariable UUID claseId) {
        return ResponseEntity.ok(servicioReserva.listarReservasPorClase(claseId));
    }

    @PostMapping("/{id}/confirmar")
    @PreAuthorize("hasAnyRole('DUENO', 'ADMIN', 'ENTRENADOR')")
    public ResponseEntity<Void> confirmarReserva(@PathVariable UUID id) {
        servicioReserva.confirmarReserva(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/cancelar")
    @PreAuthorize("hasAnyRole('DUENO', 'ADMIN', 'ENTRENADOR')")
    public ResponseEntity<Void> cancelarReservaAdmin(@PathVariable UUID id) {
        servicioReserva.cancelarReservaAdmin(id);
        return ResponseEntity.ok().build();
    }
}
