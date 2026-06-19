package com.boxfit.api.gimnasio;

import com.boxfit.api.comun.EntidadBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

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

    @Column(name = "plan", length = 20)
    private String plan = "FREE";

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
