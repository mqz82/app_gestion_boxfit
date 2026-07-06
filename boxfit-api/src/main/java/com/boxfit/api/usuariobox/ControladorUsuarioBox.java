package com.boxfit.api.usuariobox;

import com.boxfit.api.usuariobox.dto.RespuestaUsuarioBox;
import com.boxfit.api.usuariobox.dto.SolicitudCambiarEstado;
import com.boxfit.api.usuariobox.dto.SolicitudCrearUsuarioBox;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/usuarios-box")
public class ControladorUsuarioBox {

    private final ServicioUsuarioBox servicioUsuarioBox;

    public ControladorUsuarioBox(ServicioUsuarioBox servicioUsuarioBox) {
        this.servicioUsuarioBox = servicioUsuarioBox;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('DUENO', 'ADMIN')")
    public ResponseEntity<List<RespuestaUsuarioBox>> listar() {
        return ResponseEntity.ok(servicioUsuarioBox.listar());
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('DUENO', 'ADMIN')")
    public ResponseEntity<RespuestaUsuarioBox> crear(@Valid @RequestBody SolicitudCrearUsuarioBox solicitud) {
        return ResponseEntity.status(HttpStatus.CREATED).body(servicioUsuarioBox.crear(solicitud));
    }

    @PutMapping("/{id}/estado")
    @PreAuthorize("hasAnyRole('DUENO', 'ADMIN')")
    public ResponseEntity<RespuestaUsuarioBox> cambiarEstado(
            @PathVariable UUID id,
            @Valid @RequestBody SolicitudCambiarEstado solicitud) {
        return ResponseEntity.ok(servicioUsuarioBox.cambiarEstado(id, solicitud));
    }
}
