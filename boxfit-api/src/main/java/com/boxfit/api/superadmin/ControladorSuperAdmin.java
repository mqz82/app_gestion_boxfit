package com.boxfit.api.superadmin;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/superadmin")
public class ControladorSuperAdmin {

    private final ServicioSuperAdmin servicioSuperAdmin;

    public ControladorSuperAdmin(ServicioSuperAdmin servicioSuperAdmin) {
        this.servicioSuperAdmin = servicioSuperAdmin;
    }

    @GetMapping("/dashboard")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<Map<String, Object>> obtenerDashboard() {
        return ResponseEntity.ok(servicioSuperAdmin.obtenerDashboard());
    }
}
