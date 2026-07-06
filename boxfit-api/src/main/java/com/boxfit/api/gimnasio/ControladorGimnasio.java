package com.boxfit.api.gimnasio;

import com.boxfit.api.gimnasio.dto.RespuestaGimnasio;
import com.boxfit.api.gimnasio.dto.RespuestaSeleccionGimnasio;
import com.boxfit.api.gimnasio.dto.SolicitudCambiarPlanSaaS;
import com.boxfit.api.gimnasio.dto.SolicitudCrearGimnasio;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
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

    @PutMapping("/{id}/plan")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<RespuestaGimnasio> cambiarPlan(@PathVariable UUID id, @Valid @RequestBody SolicitudCambiarPlanSaaS solicitud) {
        return ResponseEntity.ok(servicioGimnasio.cambiarPlan(id, solicitud.getPlanSaaSId()));
    }

    @PutMapping("/{id}/suspender")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<RespuestaGimnasio> cambiarEstadoSuspendido(@PathVariable UUID id, @RequestParam boolean suspendido) {
        return ResponseEntity.ok(servicioGimnasio.cambiarEstadoSuspendido(id, suspendido));
    }

    @PutMapping("/{id}/trial")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<RespuestaGimnasio> actualizarFechaTrial(@PathVariable UUID id, @RequestParam LocalDate fechaTrialExpiracion) {
        return ResponseEntity.ok(servicioGimnasio.actualizarFechaTrial(id, fechaTrialExpiracion));
    }

    @PostMapping("/{id}/seleccionar")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<RespuestaSeleccionGimnasio> seleccionarGimnasio(@PathVariable UUID id) {
        return ResponseEntity.ok(servicioGimnasio.seleccionarGimnasio(id));
    }

    @GetMapping("/mi-gimnasio")
    @PreAuthorize("hasAnyRole('DUENO', 'ADMIN', 'MIEMBRO')")
    public ResponseEntity<RespuestaGimnasio> obtenerMiGimnasio() {
        return ResponseEntity.ok(servicioGimnasio.obtenerMiGimnasio());
    }

    @PutMapping("/mi-gimnasio")
    @PreAuthorize("hasRole('DUENO')")
    public ResponseEntity<RespuestaGimnasio> actualizarMiGimnasio(@Valid @RequestBody SolicitudCrearGimnasio solicitud) {
        return ResponseEntity.ok(servicioGimnasio.actualizarMiGimnasio(solicitud));
    }

    @PostMapping("/mi-gimnasio/logo")
    @PreAuthorize("hasRole('DUENO')")
    public ResponseEntity<RespuestaGimnasio> subirLogo(@RequestParam("logo") MultipartFile archivo) {
        return ResponseEntity.ok(servicioGimnasio.subirLogo(archivo));
    }
}
