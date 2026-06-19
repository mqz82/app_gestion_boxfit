package com.boxfit.api.reporte;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reportes")
public class ControladorReporte {

    private final ServicioReporte servicioReporte;

    public ControladorReporte(ServicioReporte servicioReporte) {
        this.servicioReporte = servicioReporte;
    }

    @GetMapping("/miembros-riesgo/pdf")
    @PreAuthorize("hasRole('DUENO')")
    public ResponseEntity<byte[]> descargarReporteRiesgo() {
        byte[] pdf = servicioReporte.generarReporteMiembrosRiesgo();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("attachment", "miembros-riesgo.pdf");

        return new ResponseEntity<>(pdf, headers, HttpStatus.OK);
    }

    @GetMapping("/completo/pdf")
    @PreAuthorize("hasRole('DUENO')")
    public ResponseEntity<byte[]> descargarReporteCompleto() {
        byte[] pdf = servicioReporte.generarReporteCompleto();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("attachment", "reporte-completo.pdf");

        return new ResponseEntity<>(pdf, headers, HttpStatus.OK);
    }
}
