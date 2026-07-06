package com.boxfit.api.pago.dto;

import com.boxfit.api.pago.EntidadPago;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public class RespuestaPago {

    private UUID id;
    private UUID miembroId;
    private String miembroNombre;
    private String miembroApellido;
    private BigDecimal monto;
    private LocalDate fecha;
    private String metodoPago;
    private String descripcion;
    private String estado;
    private UUID planId;
    private UUID membresiaId;
    private LocalDate periodoInicio;
    private LocalDate periodoFin;
    private String referencia;

    public static RespuestaPago desdeEntidad(EntidadPago p, String nombre, String apellido) {
        RespuestaPago r = new RespuestaPago();
        r.id = p.getId();
        r.miembroId = p.getMiembroId();
        r.miembroNombre = nombre;
        r.miembroApellido = apellido;
        r.monto = p.getMonto();
        r.fecha = p.getFecha();
        r.metodoPago = p.getMetodoPago();
        r.descripcion = p.getDescripcion();
        r.estado = p.getEstado();
        r.planId = p.getPlanId();
        r.membresiaId = p.getMembresiaId();
        r.periodoInicio = p.getPeriodoInicio();
        r.periodoFin = p.getPeriodoFin();
        r.referencia = p.getReferencia();
        return r;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getMiembroId() { return miembroId; }
    public void setMiembroId(UUID miembroId) { this.miembroId = miembroId; }
    public String getMiembroNombre() { return miembroNombre; }
    public void setMiembroNombre(String miembroNombre) { this.miembroNombre = miembroNombre; }
    public String getMiembroApellido() { return miembroApellido; }
    public void setMiembroApellido(String miembroApellido) { this.miembroApellido = miembroApellido; }
    public BigDecimal getMonto() { return monto; }
    public void setMonto(BigDecimal monto) { this.monto = monto; }
    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }
    public String getMetodoPago() { return metodoPago; }
    public void setMetodoPago(String metodoPago) { this.metodoPago = metodoPago; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public UUID getPlanId() { return planId; }
    public void setPlanId(UUID planId) { this.planId = planId; }
    public UUID getMembresiaId() { return membresiaId; }
    public void setMembresiaId(UUID membresiaId) { this.membresiaId = membresiaId; }
    public LocalDate getPeriodoInicio() { return periodoInicio; }
    public void setPeriodoInicio(LocalDate periodoInicio) { this.periodoInicio = periodoInicio; }
    public LocalDate getPeriodoFin() { return periodoFin; }
    public void setPeriodoFin(LocalDate periodoFin) { this.periodoFin = periodoFin; }
    public String getReferencia() { return referencia; }
    public void setReferencia(String referencia) { this.referencia = referencia; }
}
