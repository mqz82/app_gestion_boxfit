package com.boxfit.api.membresia;

import com.boxfit.api.membresia.dto.RespuestaMembresia;
import com.boxfit.api.membresia.dto.SolicitudCongelarMembresia;
import com.boxfit.api.membresia.dto.SolicitudCrearMembresia;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class ControladorMembresia {

    private final ServicioMembresia servicioMembresia;

    public ControladorMembresia(ServicioMembresia servicioMembresia) {
        this.servicioMembresia = servicioMembresia;
    }

    @GetMapping("/miembros/{id}/membresias")
    @PreAuthorize("hasAnyRole('DUENO', 'ADMIN', 'ENTRENADOR')")
    public ResponseEntity<List<RespuestaMembresia>> listarMembresias(@PathVariable UUID id) {
        return ResponseEntity.ok(servicioMembresia.listarMembresiasPorMiembro(id));
    }

    @PostMapping("/miembros/{id}/membresias")
    @PreAuthorize("hasAnyRole('DUENO', 'ADMIN')")
    public ResponseEntity<RespuestaMembresia> crearMembresia(@PathVariable UUID id,
                                                             @Valid @RequestBody SolicitudCrearMembresia solicitud) {
        return ResponseEntity.status(HttpStatus.CREATED).body(servicioMembresia.crearMembresia(id, solicitud));
    }

    @PostMapping("/membresias/{id}/congelar")
    @PreAuthorize("hasAnyRole('DUENO', 'ADMIN')")
    public ResponseEntity<RespuestaMembresia> congelar(@PathVariable UUID id,
                                                       @Valid @RequestBody SolicitudCongelarMembresia solicitud) {
        return ResponseEntity.ok(servicioMembresia.congelar(id, solicitud));
    }

    @PostMapping("/membresias/{id}/reactivar")
    @PreAuthorize("hasAnyRole('DUENO', 'ADMIN')")
    public ResponseEntity<RespuestaMembresia> reactivar(@PathVariable UUID id) {
        return ResponseEntity.ok(servicioMembresia.reactivar(id));
    }

    @PostMapping("/membresias/{id}/cancelar")
    @PreAuthorize("hasAnyRole('DUENO', 'ADMIN')")
    public ResponseEntity<Void> cancelar(@PathVariable UUID id) {
        servicioMembresia.cancelar(id);
        return ResponseEntity.noContent().build();
    }
}
