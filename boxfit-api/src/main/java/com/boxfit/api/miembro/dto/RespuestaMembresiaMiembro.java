package com.boxfit.api.miembro.dto;

import com.boxfit.api.miembro.EntidadMiembro;
import com.boxfit.api.plan.EntidadPlan;
import java.time.LocalDate;
import java.util.UUID;

public class RespuestaMembresiaMiembro {

    private UUID planId;
    private String planNombre;
    private int clasesPorMes;
    private int clasesConsumidas;
    private int clasesRestantes;
    private LocalDate fechaActivacion;
    private LocalDate fechaExpiracion;
    private boolean activa;

    public static RespuestaMembresiaMiembro desdeEntidad(EntidadMiembro miembro, EntidadPlan plan) {
        RespuestaMembresiaMiembro r = new RespuestaMembresiaMiembro();
        r.planId = plan.getId();
        r.planNombre = plan.getNombre();
        r.clasesPorMes = plan.getClasesPorMes();
        r.clasesConsumidas = miembro.getClasesConsumidasEsteMes();
        r.clasesRestantes = Math.max(0, plan.getClasesPorMes() - miembro.getClasesConsumidasEsteMes());
        r.fechaActivacion = miembro.getFechaActivacionMembresia();
        r.fechaExpiracion = miembro.getFechaExpiracionMembresia();
        r.activa = miembro.getFechaExpiracionMembresia() != null
            && !miembro.getFechaExpiracionMembresia().isBefore(LocalDate.now());
        return r;
    }

    public UUID getPlanId() { return planId; }
    public void setPlanId(UUID planId) { this.planId = planId; }
    public String getPlanNombre() { return planNombre; }
    public void setPlanNombre(String planNombre) { this.planNombre = planNombre; }
    public int getClasesPorMes() { return clasesPorMes; }
    public void setClasesPorMes(int clasesPorMes) { this.clasesPorMes = clasesPorMes; }
    public int getClasesConsumidas() { return clasesConsumidas; }
    public void setClasesConsumidas(int clasesConsumidas) { this.clasesConsumidas = clasesConsumidas; }
    public int getClasesRestantes() { return clasesRestantes; }
    public void setClasesRestantes(int clasesRestantes) { this.clasesRestantes = clasesRestantes; }
    public LocalDate getFechaActivacion() { return fechaActivacion; }
    public void setFechaActivacion(LocalDate fechaActivacion) { this.fechaActivacion = fechaActivacion; }
    public LocalDate getFechaExpiracion() { return fechaExpiracion; }
    public void setFechaExpiracion(LocalDate fechaExpiracion) { this.fechaExpiracion = fechaExpiracion; }
    public boolean isActiva() { return activa; }
    public void setActiva(boolean activa) { this.activa = activa; }
}
