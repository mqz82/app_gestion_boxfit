package com.boxfit.api.pagogimnasio;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/superadmin/pagos-gimnasios")
public class ControladorPagoGimnasio {

    private final ServicioPagoGimnasio servicioPagoGimnasio;

    public ControladorPagoGimnasio(ServicioPagoGimnasio servicioPagoGimnasio) {
        this.servicioPagoGimnasio = servicioPagoGimnasio;
    }

    @PostMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<EntidadPagoGimnasio> registrarPago(@Valid @RequestBody SolicitudPagoGimnasio solicitud) {
        return ResponseEntity.ok(servicioPagoGimnasio.registrarPago(solicitud));
    }

    @GetMapping("/{gimnasioId}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<List<EntidadPagoGimnasio>> listarPorGimnasio(@PathVariable UUID gimnasioId) {
        return ResponseEntity.ok(servicioPagoGimnasio.listarPorGimnasio(gimnasioId));
    }
}
