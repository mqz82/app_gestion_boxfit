package com.boxfit.api.notificacion;

import com.boxfit.api.notificacion.dto.SolicitudEnviarAlerta;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notificaciones")
public class ControladorNotificacion {

    private final ServicioNotificacion servicioNotificacion;

    public ControladorNotificacion(ServicioNotificacion servicioNotificacion) {
        this.servicioNotificacion = servicioNotificacion;
    }

    @PostMapping("/enviar-alerta")
    @PreAuthorize("hasAnyRole('DUENO', 'ADMIN')")
    public ResponseEntity<Void> enviarAlerta(@Valid @RequestBody SolicitudEnviarAlerta solicitud) {
        servicioNotificacion.enviarAlertaMiembro(solicitud.getMiembroId(), solicitud.getAsunto(), solicitud.getMensaje());
        return ResponseEntity.ok().build();
    }
}
