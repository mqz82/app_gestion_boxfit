package com.boxfit.api.gimnasio.dto;

import com.boxfit.api.gimnasio.EntidadGimnasio;
import java.time.LocalDate;
import java.util.UUID;

public class RespuestaGimnasio {

    private UUID id;
    private String nombre;
    private String emailContacto;
    private String telefono;
    private boolean activo;
    private boolean suspendido;
    private String plan;
    private UUID planSaaSId;
    private String planCodigo;
    private String planNombre;
    private boolean permiteReportesAvanzados;
    private String logoUrl;
    private String colorPrimario;
    private String colorSecundario;
    private LocalDate fechaTrialExpiracion;
    private int limiteMiembros;
    private boolean trialActivo;
    private int horasCancelacionSinPenalizacion;
    private int umbralStrikes;
    private String direccion;

    public static RespuestaGimnasio desdeEntidad(EntidadGimnasio g) {
        RespuestaGimnasio r = new RespuestaGimnasio();
        r.id = g.getId();
        r.nombre = g.getNombre();
        r.emailContacto = g.getEmailContacto();
        r.telefono = g.getTelefono();
        r.activo = g.isActivo();
        r.suspendido = g.isSuspendido();
        r.plan = g.getPlan();
        if (g.getPlanSaaS() != null) {
            r.planSaaSId = g.getPlanSaaS().getId();
            r.planCodigo = g.getPlanSaaS().getCodigo();
            r.planNombre = g.getPlanSaaS().getNombre();
            r.permiteReportesAvanzados = g.getPlanSaaS().isPermiteReportesAvanzados();
        }
        r.logoUrl = g.getLogoUrl();
        r.colorPrimario = g.getColorPrimario();
        r.colorSecundario = g.getColorSecundario();
        r.fechaTrialExpiracion = g.getFechaTrialExpiracion();
        r.limiteMiembros = g.getLimiteMiembros();
        r.trialActivo = g.isTrialActivo();
        r.horasCancelacionSinPenalizacion = g.getHorasCancelacionSinPenalizacion();
        r.umbralStrikes = g.getUmbralStrikes();
        r.direccion = g.getDireccion();
        return r;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getEmailContacto() { return emailContacto; }
    public void setEmailContacto(String emailContacto) { this.emailContacto = emailContacto; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
    public boolean isSuspendido() { return suspendido; }
    public void setSuspendido(boolean suspendido) { this.suspendido = suspendido; }
    public String getPlan() { return plan; }
    public void setPlan(String plan) { this.plan = plan; }
    public UUID getPlanSaaSId() { return planSaaSId; }
    public void setPlanSaaSId(UUID planSaaSId) { this.planSaaSId = planSaaSId; }
    public String getPlanCodigo() { return planCodigo; }
    public void setPlanCodigo(String planCodigo) { this.planCodigo = planCodigo; }
    public String getPlanNombre() { return planNombre; }
    public void setPlanNombre(String planNombre) { this.planNombre = planNombre; }
    public boolean isPermiteReportesAvanzados() { return permiteReportesAvanzados; }
    public void setPermiteReportesAvanzados(boolean permiteReportesAvanzados) { this.permiteReportesAvanzados = permiteReportesAvanzados; }
    public String getLogoUrl() { return logoUrl; }
    public void setLogoUrl(String logoUrl) { this.logoUrl = logoUrl; }
    public String getColorPrimario() { return colorPrimario; }
    public void setColorPrimario(String colorPrimario) { this.colorPrimario = colorPrimario; }
    public String getColorSecundario() { return colorSecundario; }
    public void setColorSecundario(String colorSecundario) { this.colorSecundario = colorSecundario; }
    public LocalDate getFechaTrialExpiracion() { return fechaTrialExpiracion; }
    public void setFechaTrialExpiracion(LocalDate fechaTrialExpiracion) { this.fechaTrialExpiracion = fechaTrialExpiracion; }
    public int getLimiteMiembros() { return limiteMiembros; }
    public void setLimiteMiembros(int limiteMiembros) { this.limiteMiembros = limiteMiembros; }
    public boolean isTrialActivo() { return trialActivo; }
    public void setTrialActivo(boolean trialActivo) { this.trialActivo = trialActivo; }
    public int getHorasCancelacionSinPenalizacion() { return horasCancelacionSinPenalizacion; }
    public void setHorasCancelacionSinPenalizacion(int horasCancelacionSinPenalizacion) { this.horasCancelacionSinPenalizacion = horasCancelacionSinPenalizacion; }
    public int getUmbralStrikes() { return umbralStrikes; }
    public void setUmbralStrikes(int umbralStrikes) { this.umbralStrikes = umbralStrikes; }
    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }
}
