package com.boxfit.api.contacto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/contacto")
public class ControladorContacto {

    private final ServicioContacto servicioContacto;

    public ControladorContacto(ServicioContacto servicioContacto) {
        this.servicioContacto = servicioContacto;
    }

    public record SolicitudEnviarMensaje(
            @NotBlank @Size(max = 200) String asunto,
            @NotBlank @Size(max = 5000) String mensaje
    ) {}

    @PostMapping
    @PreAuthorize("hasRole('MIEMBRO')")
    public ResponseEntity<Void> enviarMensaje(@Valid @RequestBody SolicitudEnviarMensaje solicitud) {
        servicioContacto.enviarMensaje(solicitud.asunto(), solicitud.mensaje());
        return ResponseEntity.ok().build();
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('DUENO', 'ADMIN')")
    public ResponseEntity<List<EntidadContactoMensaje>> listarMensajes() {
        return ResponseEntity.ok(servicioContacto.listarMensajes());
    }

    @PostMapping("/{id}/leido")
    @PreAuthorize("hasAnyRole('DUENO', 'ADMIN')")
    public ResponseEntity<Void> marcarLeido(@PathVariable UUID id) {
        servicioContacto.marcarLeido(id);
        return ResponseEntity.ok().build();
    }
}
