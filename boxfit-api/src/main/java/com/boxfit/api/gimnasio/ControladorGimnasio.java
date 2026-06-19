package com.boxfit.api.gimnasio;

import com.boxfit.api.gimnasio.dto.RespuestaGimnasio;
import com.boxfit.api.gimnasio.dto.RespuestaSeleccionGimnasio;
import com.boxfit.api.gimnasio.dto.SolicitudCrearGimnasio;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/gimnasios")
public class ControladorGimnasio {

    private final ServicioGimnasio servicioGimnasio;

    public ControladorGimnasio(ServicioGimnasio servicioGimnasio) {
        this.servicioGimnasio = servicioGimnasio;
    }

    @GetMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<List<RespuestaGimnasio>> listarGimnasios() {
        return ResponseEntity.ok(servicioGimnasio.listarGimnasios());
    }

    @PostMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<RespuestaGimnasio> crearGimnasio(@Valid @RequestBody SolicitudCrearGimnasio solicitud) {
        return ResponseEntity.status(HttpStatus.CREATED).body(servicioGimnasio.crearGimnasio(solicitud));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<RespuestaGimnasio> actualizarGimnasio(@PathVariable UUID id, @Valid @RequestBody SolicitudCrearGimnasio solicitud) {
        return ResponseEntity.ok(servicioGimnasio.actualizarGimnasio(id, solicitud));
    }

    @PostMapping("/{id}/seleccionar")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<RespuestaSeleccionGimnasio> seleccionarGimnasio(@PathVariable UUID id) {
        return ResponseEntity.ok(servicioGimnasio.seleccionarGimnasio(id));
    }
}
