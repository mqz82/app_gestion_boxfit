package com.boxfit.api.gimnasio.dto;

import jakarta.validation.constraints.NotBlank;

public class SolicitudCrearGimnasio {

    @NotBlank
    private String nombre;
    private String emailContacto;
    private String telefono;
    private String plan;

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getEmailContacto() { return emailContacto; }
    public void setEmailContacto(String emailContacto) { this.emailContacto = emailContacto; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public String getPlan() { return plan; }
    public void setPlan(String plan) { this.plan = plan; }
}
