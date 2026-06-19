package com.boxfit.api.asistencia;

import com.boxfit.api.asistencia.dto.RespuestaAsistenciaHoy;
import com.boxfit.api.asistencia.dto.SolicitudRegistrarAsistencia;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/asistencias")
public class ControladorAsistencia {

    private final ServicioAsistencia servicioAsistencia;

    public ControladorAsistencia(ServicioAsistencia servicioAsistencia) {
        this.servicioAsistencia = servicioAsistencia;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('DUENO', 'ENTRENADOR')")
    public ResponseEntity<Void> registrarAsistencia(@RequestBody SolicitudRegistrarAsistencia solicitud) {
        servicioAsistencia.registrarAsistencia(solicitud);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/hoy")
    @PreAuthorize("hasAnyRole('DUENO', 'ENTRENADOR')")
    public ResponseEntity<List<RespuestaAsistenciaHoy>> listarAsistenciaHoy() {
        return ResponseEntity.ok(servicioAsistencia.listarAsistenciaHoy());
    }
}
