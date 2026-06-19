package com.boxfit.api.gimnasio.dto;

import com.boxfit.api.gimnasio.EntidadGimnasio;
import java.util.UUID;

public class RespuestaGimnasio {

    private UUID id;
    private String nombre;
    private String emailContacto;
    private String telefono;
    private boolean activo;
    private String plan;

    public static RespuestaGimnasio desdeEntidad(EntidadGimnasio gimnasio) {
        RespuestaGimnasio r = new RespuestaGimnasio();
        r.id = gimnasio.getId();
        r.nombre = gimnasio.getNombre();
        r.emailContacto = gimnasio.getEmailContacto();
        r.telefono = gimnasio.getTelefono();
        r.activo = gimnasio.isActivo();
        r.plan = gimnasio.getPlan();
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
    public String getPlan() { return plan; }
    public void setPlan(String plan) { this.plan = plan; }
}
