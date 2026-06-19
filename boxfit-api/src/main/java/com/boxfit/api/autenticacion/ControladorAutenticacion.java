package com.boxfit.api.autenticacion;

import com.boxfit.api.autenticacion.dto.RespuestaLogin;
import com.boxfit.api.autenticacion.dto.SolicitudLogin;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/autenticacion")
public class ControladorAutenticacion {

    private final ServicioAutenticacion servicioAutenticacion;

    public ControladorAutenticacion(ServicioAutenticacion servicioAutenticacion) {
        this.servicioAutenticacion = servicioAutenticacion;
    }

    @PostMapping("/login")
    public ResponseEntity<RespuestaLogin> iniciarSesion(@Valid @RequestBody SolicitudLogin solicitud) {
        RespuestaLogin respuesta = servicioAutenticacion.iniciarSesion(solicitud);
        return ResponseEntity.ok(respuesta);
    }
}
