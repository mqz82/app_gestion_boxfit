package com.boxfit.api.miembro.dto;

import com.boxfit.api.miembro.EntidadMiembro;
import java.time.LocalDate;
import java.util.UUID;

public class RespuestaMiembro {

    private UUID id;
    private String nombre;
    private String apellido;
    private String correo;
    private String telefono;
    private LocalDate fechaIngreso;
    private LocalDate fechaNacimiento;
    private boolean activo;

    public static RespuestaMiembro desdeEntidad(EntidadMiembro miembro) {
        RespuestaMiembro respuesta = new RespuestaMiembro();
        respuesta.id = miembro.getId();
        respuesta.nombre = miembro.getNombre();
        respuesta.apellido = miembro.getApellido();
        respuesta.correo = miembro.getCorreo();
        respuesta.telefono = miembro.getTelefono();
        respuesta.fechaIngreso = miembro.getFechaIngreso();
        respuesta.fechaNacimiento = miembro.getFechaNacimiento();
        respuesta.activo = miembro.isActivo();
        return respuesta;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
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
    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
}
