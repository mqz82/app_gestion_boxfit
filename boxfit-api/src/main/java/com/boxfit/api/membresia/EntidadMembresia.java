package com.boxfit.api.membresia;

import com.boxfit.api.comun.EntidadBase;
import com.boxfit.api.gimnasio.ConscienteDeGimnasio;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "membresias")
public class EntidadMembresia extends EntidadBase implements ConscienteDeGimnasio {

    @Column(name = "gimnasio_id", nullable = false)
    private UUID gimnasioId;

    @Column(name = "miembro_id", nullable = false)
    private UUID miembroId;

    @Column(name = "plan_id", nullable = false)
    private UUID planId;

    @Column(name = "estado", nullable = false, length = 15)
    private String estado = "ACTIVA";

    @Column(name = "fecha_inicio", nullable = false)
    private LocalDate fechaInicio;

    @Column(name = "fecha_fin", nullable = false)
    private LocalDate fechaFin;

    @Column(name = "fecha_congelacion_inicio")
    private LocalDate fechaCongelacionInicio;

    @Column(name = "fecha_congelacion_fin")
    private LocalDate fechaCongelacionFin;

    @Column(name = "clases_consumidas", nullable = false)
    private int clasesConsumidas = 0;

    @Column(name = "clases_incluidas", nullable = false)
    private int clasesIncluidas = 0;

    @Column(name = "pago_id")
    private UUID pagoId;

    @Override
    public UUID getGimnasioId() { return gimnasioId; }
    @Override
    public void setGimnasioId(UUID gimnasioId) { this.gimnasioId = gimnasioId; }
    public UUID getMiembroId() { return miembroId; }
    public void setMiembroId(UUID miembroId) { this.miembroId = miembroId; }
    public UUID getPlanId() { return planId; }
    public void setPlanId(UUID planId) { this.planId = planId; }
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
    public UUID getPagoId() { return pagoId; }
    public void setPagoId(UUID pagoId) { this.pagoId = pagoId; }

    public boolean isActiva() {
        return "ACTIVA".equals(estado) && fechaFin != null && !fechaFin.isBefore(LocalDate.now());
    }

    public boolean isIlimitada() {
        return clasesIncluidas == 0;
    }

    public int getClasesRestantes() {
        if (isIlimitada()) return Integer.MAX_VALUE;
        return Math.max(0, clasesIncluidas - clasesConsumidas);
    }
}
