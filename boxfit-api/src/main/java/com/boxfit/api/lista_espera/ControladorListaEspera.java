package com.boxfit.api.lista_espera;

import com.boxfit.api.lista_espera.dto.SolicitudInscripcion;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/lista-espera")
public class ControladorListaEspera {

    private final ServicioListaEspera servicioListaEspera;

    public ControladorListaEspera(ServicioListaEspera servicioListaEspera) {
        this.servicioListaEspera = servicioListaEspera;
    }

    @PostMapping("/inscribir")
    @PreAuthorize("hasRole('MIEMBRO')")
    public ResponseEntity<Void> inscribir(@RequestBody SolicitudInscripcion solicitud) {
        servicioListaEspera.inscribir(solicitud);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/salir/{claseId}")
    @PreAuthorize("hasRole('MIEMBRO')")
    public ResponseEntity<Void> salir(@PathVariable UUID claseId) {
        servicioListaEspera.salir(claseId);
        return ResponseEntity.ok().build();
    }
}
