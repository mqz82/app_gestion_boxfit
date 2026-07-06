package com.boxfit.api.gimnasio.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import java.util.UUID;

public class SolicitudCrearGimnasio {

    @NotBlank
    private String nombre;
    private String emailContacto;
    private String telefono;
    private UUID planSaaSId;
    private Boolean suspendido;

    @Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = "El color debe tener formato #RRGGBB")
    private String colorPrimario;

    @Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = "El color debe tener formato #RRGGBB")
    private String colorSecundario;

    private Integer horasCancelacionSinPenalizacion;
    private Integer umbralStrikes;
    private String direccion;

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getEmailContacto() { return emailContacto; }
    public void setEmailContacto(String emailContacto) { this.emailContacto = emailContacto; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public UUID getPlanSaaSId() { return planSaaSId; }
    public void setPlanSaaSId(UUID planSaaSId) { this.planSaaSId = planSaaSId; }
    public Boolean getSuspendido() { return suspendido; }
    public void setSuspendido(Boolean suspendido) { this.suspendido = suspendido; }
    public String getColorPrimario() { return colorPrimario; }
    public void setColorPrimario(String colorPrimario) { this.colorPrimario = colorPrimario; }
    public String getColorSecundario() { return colorSecundario; }
    public void setColorSecundario(String colorSecundario) { this.colorSecundario = colorSecundario; }
    public Integer getHorasCancelacionSinPenalizacion() { return horasCancelacionSinPenalizacion; }
    public void setHorasCancelacionSinPenalizacion(Integer horasCancelacionSinPenalizacion) { this.horasCancelacionSinPenalizacion = horasCancelacionSinPenalizacion; }
    public Integer getUmbralStrikes() { return umbralStrikes; }
    public void setUmbralStrikes(Integer umbralStrikes) { this.umbralStrikes = umbralStrikes; }
    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }
}
