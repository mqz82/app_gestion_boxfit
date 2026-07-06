package com.boxfit.api.encuesta;

import com.boxfit.api.encuesta.dto.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/encuestas")
public class ControladorEncuesta {

    private final ServicioEncuesta servicioEncuesta;

    public ControladorEncuesta(ServicioEncuesta servicioEncuesta) {
        this.servicioEncuesta = servicioEncuesta;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('DUENO', 'ADMIN')")
    public ResponseEntity<List<RespuestaEncuesta>> listarEncuestas() {
        return ResponseEntity.ok(servicioEncuesta.listarEncuestas());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('DUENO', 'ADMIN', 'MIEMBRO')")
    public ResponseEntity<RespuestaEncuesta> obtenerEncuesta(@PathVariable UUID id) {
        return ResponseEntity.ok(servicioEncuesta.obtenerEncuesta(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('DUENO', 'ADMIN')")
    public ResponseEntity<RespuestaEncuesta> crearEncuesta(@Valid @RequestBody SolicitudCrearEncuesta solicitud) {
        return ResponseEntity.status(HttpStatus.CREATED).body(servicioEncuesta.crearEncuesta(solicitud));
    }

    @PostMapping("/{id}/enviar")
    @PreAuthorize("hasAnyRole('DUENO', 'ADMIN')")
    public ResponseEntity<Void> enviarEncuesta(@PathVariable UUID id, @RequestBody SolicitudEnviarEncuesta solicitud) {
        servicioEncuesta.enviarEncuesta(id, solicitud);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/pendientes")
    @PreAuthorize("hasRole('MIEMBRO')")
    public ResponseEntity<List<RespuestaEncuestaPendiente>> listarPendientes() {
        return ResponseEntity.ok(servicioEncuesta.listarEncuestasPendientes());
    }

    @PostMapping("/{id}/responder")
    @PreAuthorize("hasRole('MIEMBRO')")
    public ResponseEntity<Void> responderEncuesta(@PathVariable UUID id, @RequestBody SolicitudResponderEncuesta solicitud) {
        servicioEncuesta.responderEncuesta(id, solicitud);
        return ResponseEntity.ok().build();
    }
}
