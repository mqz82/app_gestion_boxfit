package com.boxfit.api.logro;

import com.boxfit.api.logro.dto.RespuestaLogro;
import com.boxfit.api.logro.dto.SolicitudCrearLogro;
import com.boxfit.api.logro.dto.SolicitudOtorgarLogro;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/logros")
public class ControladorLogro {

    private final ServicioLogro servicioLogro;

    public ControladorLogro(ServicioLogro servicioLogro) {
        this.servicioLogro = servicioLogro;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('DUENO', 'ADMIN')")
    public ResponseEntity<List<RespuestaLogro>> listarLogros() {
        return ResponseEntity.ok(servicioLogro.listarLogros());
    }

    @GetMapping("/mis-logros")
    @PreAuthorize("hasRole('MIEMBRO')")
    public ResponseEntity<List<RespuestaLogro>> listarMisLogros() {
        return ResponseEntity.ok(servicioLogro.listarMisLogros());
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('DUENO', 'ADMIN')")
    public ResponseEntity<RespuestaLogro> crearLogro(@Valid @RequestBody SolicitudCrearLogro solicitud) {
        return ResponseEntity.status(HttpStatus.CREATED).body(servicioLogro.crearLogro(solicitud));
    }

    @PostMapping("/{id}/otorgar")
    @PreAuthorize("hasAnyRole('DUENO', 'ADMIN')")
    public ResponseEntity<Void> otorgarLogro(@PathVariable UUID id, @RequestBody SolicitudOtorgarLogro solicitud) {
        servicioLogro.otorgarLogro(id, solicitud);
        return ResponseEntity.ok().build();
    }
}
