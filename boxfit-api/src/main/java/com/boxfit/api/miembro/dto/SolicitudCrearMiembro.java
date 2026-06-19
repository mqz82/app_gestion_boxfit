package com.boxfit.api.miembro.dto;

import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;

public class SolicitudCrearMiembro {

    @NotBlank
    private String nombre;

    @NotBlank
    private String apellido;

    private String correo;
    private String telefono;
    private LocalDate fechaIngreso;
    private LocalDate fechaNacimiento;
    private String contrasena;
    private LocalDate fechaExpiracionMembresia;
    private String planMembresia;

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getApellido() { return apellido; }
    public void setApellido(String apellido) { this.apellido = apellido; }
    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public LocalDate getFechaIngreso() { return fechaIngreso; }
    public void setFechaIngreso(LocalDate fechaIngreso) { this.fechaIngreso = fechaIngreso; }
    public LocalDate getFechaNacimiento() { return fechaNacimiento; }
    public void setFechaNacimiento(LocalDate fechaNacimiento) { this.fechaNacimiento = fechaNacimiento; }
    public String getContrasena() { return contrasena; }
    public void setContrasena(String contrasena) { this.contrasena = contrasena; }
    public LocalDate getFechaExpiracionMembresia() { return fechaExpiracionMembresia; }
    public void setFechaExpiracionMembresia(LocalDate fechaExpiracionMembresia) { this.fechaExpiracionMembresia = fechaExpiracionMembresia; }
    public String getPlanMembresia() { return planMembresia; }
    public void setPlanMembresia(String planMembresia) { this.planMembresia = planMembresia; }
}
