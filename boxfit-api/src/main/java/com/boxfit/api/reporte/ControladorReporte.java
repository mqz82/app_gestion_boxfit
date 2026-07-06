package com.boxfit.api.reporte;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reportes")
public class ControladorReporte {

    private final ServicioReporte servicioReporte;

    public ControladorReporte(ServicioReporte servicioReporte) {
        this.servicioReporte = servicioReporte;
    }

    @GetMapping("/miembros-riesgo/pdf")
    @PreAuthorize("hasAnyRole('DUENO', 'ADMIN')")
    public ResponseEntity<byte[]> descargarReporteRiesgo() {
        byte[] pdf = servicioReporte.generarReporteMiembrosRiesgo();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("attachment", "miembros-riesgo.pdf");

        return new ResponseEntity<>(pdf, headers, HttpStatus.OK);
    }

    @GetMapping("/completo/pdf")
    @PreAuthorize("hasAnyRole('DUENO', 'ADMIN')")
    public ResponseEntity<byte[]> descargarReporteCompleto() {
        byte[] pdf = servicioReporte.generarReporteCompleto();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("attachment", "reporte-completo.pdf");

        return new ResponseEntity<>(pdf, headers, HttpStatus.OK);
    }

    @GetMapping("/ingresos-mensuales")
    @PreAuthorize("hasAnyRole('DUENO', 'ADMIN')")
    public ResponseEntity<List<Map<String, Object>>> obtenerIngresosMensuales() {
        return ResponseEntity.ok(servicioReporte.obtenerIngresosMensuales());
    }

    @GetMapping("/asistencia-semanal")
    @PreAuthorize("hasAnyRole('DUENO', 'ADMIN')")
    public ResponseEntity<List<Map<String, Object>>> obtenerAsistenciaSemanal() {
        return ResponseEntity.ok(servicioReporte.obtenerAsistenciaSemanal());
    }

    @GetMapping("/retencion-cohorte")
    @PreAuthorize("hasAnyRole('DUENO', 'ADMIN')")
    public ResponseEntity<List<Map<String, Object>>> obtenerRetencionCohorte() {
        return ResponseEntity.ok(servicioReporte.obtenerRetencionCohorte());
    }

    @GetMapping("/conversion-trial")
    @PreAuthorize("hasAnyRole('DUENO', 'ADMIN')")
    public ResponseEntity<List<Map<String, Object>>> obtenerConversionTrial() {
        return ResponseEntity.ok(servicioReporte.obtenerConversionTrial());
    }
}
