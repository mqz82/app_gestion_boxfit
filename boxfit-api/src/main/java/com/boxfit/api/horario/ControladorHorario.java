package com.boxfit.api.horario;

import com.boxfit.api.horario.dto.RespuestaHorario;
import com.boxfit.api.horario.dto.SolicitudCrearHorario;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/horarios")
public class ControladorHorario {

    private final ServicioHorario servicioHorario;

    public ControladorHorario(ServicioHorario servicioHorario) {
        this.servicioHorario = servicioHorario;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('DUENO', 'ADMIN', 'ENTRENADOR', 'MIEMBRO')")
    public ResponseEntity<List<RespuestaHorario>> listarHorarios() {
        return ResponseEntity.ok(servicioHorario.listarHorarios());
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('DUENO', 'ADMIN', 'ENTRENADOR')")
    public ResponseEntity<RespuestaHorario> crearHorario(@Valid @RequestBody SolicitudCrearHorario solicitud) {
        return ResponseEntity.status(HttpStatus.CREATED).body(servicioHorario.crearHorario(solicitud));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('DUENO', 'ADMIN', 'ENTRENADOR')")
    public ResponseEntity<RespuestaHorario> actualizarHorario(@PathVariable UUID id, @Valid @RequestBody SolicitudCrearHorario solicitud) {
        return ResponseEntity.ok(servicioHorario.actualizarHorario(id, solicitud));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('DUENO', 'ADMIN')")
    public ResponseEntity<Void> eliminarHorario(@PathVariable UUID id) {
        servicioHorario.eliminarHorario(id);
        return ResponseEntity.noContent().build();
    }
}
