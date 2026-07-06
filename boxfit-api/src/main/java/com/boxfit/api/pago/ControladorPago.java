package com.boxfit.api.pago;

import com.boxfit.api.pago.dto.RespuestaIngresosMes;
import com.boxfit.api.pago.dto.RespuestaMoroso;
import com.boxfit.api.pago.dto.RespuestaPago;
import com.boxfit.api.pago.dto.SolicitudCrearPago;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/pagos")
public class ControladorPago {

    private final ServicioPago servicioPago;

    public ControladorPago(ServicioPago servicioPago) {
        this.servicioPago = servicioPago;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('DUENO', 'ADMIN')")
    public ResponseEntity<RespuestaPago> crearPago(@Valid @RequestBody SolicitudCrearPago solicitud) {
        return ResponseEntity.status(HttpStatus.CREATED).body(servicioPago.crearPago(solicitud));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('DUENO', 'ADMIN', 'ENTRENADOR')")
    public ResponseEntity<List<RespuestaPago>> listarPagos(@RequestParam(required = false) String mes) {
        return ResponseEntity.ok(servicioPago.listarPagos(mes));
    }

    @GetMapping("/ingresos-mes")
    @PreAuthorize("hasAnyRole('DUENO', 'ADMIN', 'ENTRENADOR')")
    public ResponseEntity<RespuestaIngresosMes> obtenerIngresosMes(@RequestParam(required = false) String mes) {
        return ResponseEntity.ok(servicioPago.obtenerIngresosMes(mes));
    }

    @GetMapping("/morosos")
    @PreAuthorize("hasAnyRole('DUENO', 'ADMIN')")
    public ResponseEntity<List<RespuestaMoroso>> listarMorosos() {
        return ResponseEntity.ok(servicioPago.listarMorosos());
    }

    @PostMapping("/{id}/confirmar")
    @PreAuthorize("hasAnyRole('DUENO', 'ADMIN')")
    public ResponseEntity<RespuestaPago> confirmarPago(@PathVariable UUID id) {
        return ResponseEntity.ok(servicioPago.marcarPagado(id));
    }

    @PostMapping("/{id}/rechazar")
    @PreAuthorize("hasAnyRole('DUENO', 'ADMIN')")
    public ResponseEntity<RespuestaPago> rechazarPago(@PathVariable UUID id) {
        return ResponseEntity.ok(servicioPago.marcarRechazado(id));
    }

    @PostMapping("/{id}/reembolsar")
    @PreAuthorize("hasAnyRole('DUENO', 'ADMIN')")
    public ResponseEntity<RespuestaPago> reembolsarPago(@PathVariable UUID id) {
        return ResponseEntity.ok(servicioPago.marcarReembolsado(id));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('DUENO', 'ADMIN')")
    public ResponseEntity<Void> eliminarPago(@PathVariable UUID id) {
        servicioPago.eliminarPago(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/mios")
    @PreAuthorize("hasRole('MIEMBRO')")
    public ResponseEntity<List<RespuestaPago>> listarMisPagos() {
        return ResponseEntity.ok(servicioPago.listarPagosMiembroActual());
    }

    @GetMapping(value = "/{id}/recibo", produces = MediaType.APPLICATION_PDF_VALUE)
    @PreAuthorize("hasAnyRole('DUENO', 'ADMIN', 'MIEMBRO')")
    public ResponseEntity<byte[]> descargarRecibo(@PathVariable UUID id) {
        byte[] recibo = servicioPago.generarRecibo(id);
        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=recibo-" + id + ".pdf");
        return ResponseEntity.ok().headers(headers).body(recibo);
    }
}
