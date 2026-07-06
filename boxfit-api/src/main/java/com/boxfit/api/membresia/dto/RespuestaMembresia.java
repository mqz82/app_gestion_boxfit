package com.boxfit.api.membresia.dto;

import com.boxfit.api.membresia.EntidadMembresia;
import java.time.LocalDate;
import java.util.UUID;

public class RespuestaMembresia {

    private UUID id;
    private UUID miembroId;
    private UUID planId;
    private String planNombre;
    private String estado;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private LocalDate fechaCongelacionInicio;
    private LocalDate fechaCongelacionFin;
    private int clasesConsumidas;
    private int clasesIncluidas;
    private int clasesRestantes;
    private boolean activa;
    private boolean ilimitada;
    private UUID pagoId;

    public static RespuestaMembresia desdeEntidad(EntidadMembresia m, String planNombre) {
        RespuestaMembresia r = new RespuestaMembresia();
        r.id = m.getId();
        r.miembroId = m.getMiembroId();
        r.planId = m.getPlanId();
        r.planNombre = planNombre;
        r.estado = m.getEstado();
        r.fechaInicio = m.getFechaInicio();
        r.fechaFin = m.getFechaFin();
        r.fechaCongelacionInicio = m.getFechaCongelacionInicio();
        r.fechaCongelacionFin = m.getFechaCongelacionFin();
        r.clasesConsumidas = m.getClasesConsumidas();
        r.clasesIncluidas = m.getClasesIncluidas();
        r.activa = m.isActiva();
        r.ilimitada = m.isIlimitada();
        r.clasesRestantes = m.getClasesRestantes();
        r.pagoId = m.getPagoId();
        return r;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getMiembroId() { return miembroId; }
    public void setMiembroId(UUID miembroId) { this.miembroId = miembroId; }
    public UUID getPlanId() { return planId; }
    public void setPlanId(UUID planId) { this.planId = planId; }
    public String getPlanNombre() { return planNombre; }
    public void setPlanNombre(String planNombre) { this.planNombre = planNombre; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public LocalDate getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(LocalDate fechaInicio) { this.fechaInicio = fechaInicio; }
    public LocalDate getFechaFin() { return fechaFin; }
    public void setFechaFin(LocalDate fechaFin) { this.fechaFin = fechaFin; }
    public LocalDate getFechaCongelacionInicio() { return fechaCongelacionInicio; }
    public void setFechaCongelacionInicio(LocalDate fechaCongelacionInicio) { this.fechaCongelacionInicio = fechaCongelacionInicio; }
    public LocalDate getFechaCongelacionFin() { return fechaCongelacionFin; }
    public void setFechaCongelacionFin(LocalDate fechaCongelacionFin) { this.fechaCongelacionFin = fechaCongelacionFin; }
    public int getClasesConsumidas() { return clasesConsumidas; }
    public void setClasesConsumidas(int clasesConsumidas) { this.clasesConsumidas = clasesConsumidas; }
    public int getClasesIncluidas() { return clasesIncluidas; }
    public void setClasesIncluidas(int clasesIncluidas) { this.clasesIncluidas = clasesIncluidas; }
    public int getClasesRestantes() { return clasesRestantes; }
    public void setClasesRestantes(int clasesRestantes) { this.clasesRestantes = clasesRestantes; }
    public boolean isActiva() { return activa; }
    public void setActiva(boolean activa) { this.activa = activa; }
    public boolean isIlimitada() { return ilimitada; }
    public void setIlimitada(boolean ilimitada) { this.ilimitada = ilimitada; }
    public UUID getPagoId() { return pagoId; }
    public void setPagoId(UUID pagoId) { this.pagoId = pagoId; }
}
