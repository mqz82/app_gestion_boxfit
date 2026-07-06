package com.boxfit.api.gimnasio;

import com.boxfit.api.comun.EntidadBase;
import com.boxfit.api.planessaas.EntidadPlanSaaS;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;

@Entity
@Table(name = "gimnasios")
public class EntidadGimnasio extends EntidadBase {

    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;

    @Column(name = "email_contacto", length = 255)
    private String emailContacto;

    @Column(name = "telefono", length = 20)
    private String telefono;

    @Column(name = "activo", nullable = false)
    private boolean activo = true;

    @Column(name = "suspendido", nullable = false)
    private boolean suspendido = false;

    @Column(name = "plan", length = 20)
    private String plan = "BASICO";

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "plan_saas_id", nullable = false)
    private EntidadPlanSaaS planSaaS;

    @Column(name = "logo_url", length = 500)
    private String logoUrl;

    @Column(name = "color_primario", length = 7)
    private String colorPrimario = "#0ea5e9";

    @Column(name = "color_secundario", length = 7)
    private String colorSecundario = "#0f172a";

    @Column(name = "fecha_trial_expiracion")
    private LocalDate fechaTrialExpiracion;

    @Column(name = "limite_miembros")
    private int limiteMiembros = 50;

    @Column(name = "direccion", columnDefinition = "TEXT")
    private String direccion;

    @Column(name = "horas_cancelacion_sin_penalizacion")
    private int horasCancelacionSinPenalizacion = 4;

    @Column(name = "umbral_strikes")
    private int umbralStrikes = 3;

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
    public EntidadPlanSaaS getPlanSaaS() { return planSaaS; }
    public void setPlanSaaS(EntidadPlanSaaS planSaaS) { this.planSaaS = planSaaS; }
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
    public int getHorasCancelacionSinPenalizacion() { return horasCancelacionSinPenalizacion; }
    public void setHorasCancelacionSinPenalizacion(int horasCancelacionSinPenalizacion) { this.horasCancelacionSinPenalizacion = horasCancelacionSinPenalizacion; }
    public int getUmbralStrikes() { return umbralStrikes; }
    public void setUmbralStrikes(int umbralStrikes) { this.umbralStrikes = umbralStrikes; }
    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }

    public boolean isTrialActivo() {
        return fechaTrialExpiracion != null && !fechaTrialExpiracion.isBefore(LocalDate.now());
    }
}
