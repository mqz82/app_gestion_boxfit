package com.boxfit.api.miembro.dto;

import com.boxfit.api.miembro.EntidadMiembro;
import com.boxfit.api.persona.EntidadPersona;
import java.time.LocalDate;
import java.util.UUID;

public class RespuestaMiembro {

    private UUID id;
    private String nombre;
    private String apellido;
    private String apellidoPaterno;
    private String apellidoMaterno;
    private String correo;
    private String telefono;
    private LocalDate fechaIngreso;
    private LocalDate fechaNacimiento;
    private boolean activo;
    private int rachaActual;
    private int nivel;
    private String contrasenaGenerada;
    private UUID planId;
    private LocalDate fechaActivacionMembresia;
    private LocalDate fechaExpiracionMembresia;
    private int clasesConsumidasEsteMes;
    private LocalDate ultimoPagoFecha;
    private String ultimoPagoEstado;

    public static RespuestaMiembro desdeEntidad(EntidadMiembro miembro) {
        return desdeEntidad(miembro, null);
    }

    public static RespuestaMiembro desdeEntidad(EntidadMiembro miembro, EntidadPersona persona) {
        RespuestaMiembro respuesta = new RespuestaMiembro();
        respuesta.id = miembro.getId();
        respuesta.activo = miembro.isActivo();
        respuesta.rachaActual = miembro.getRachaActual();
        respuesta.nivel = miembro.getNivel();
        respuesta.planId = miembro.getPlanId();
        respuesta.fechaActivacionMembresia = miembro.getFechaActivacionMembresia();
        respuesta.fechaExpiracionMembresia = miembro.getFechaExpiracionMembresia();
        respuesta.clasesConsumidasEsteMes = miembro.getClasesConsumidasEsteMes();
        respuesta.fechaIngreso = miembro.getFechaIngreso();

        if (persona == null) {
            throw new IllegalStateException("Miembro sin persona asociada: " + miembro.getId());
        }
        respuesta.nombre = persona.getNombre();
        respuesta.apellidoPaterno = persona.getApellidoPaterno();
        respuesta.apellidoMaterno = persona.getApellidoMaterno();
        respuesta.apellido = concatenarApellidos(respuesta.apellidoPaterno, respuesta.apellidoMaterno);
        respuesta.correo = persona.getCorreo();
        respuesta.telefono = persona.getTelefono();
        respuesta.fechaNacimiento = persona.getFechaNacimiento();
        return respuesta;
    }

    private static String concatenarApellidos(String paterno, String materno) {
        if (materno != null && !materno.isBlank()) {
            return (paterno != null ? paterno : "") + " " + materno;
        }
        return paterno;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getApellido() { return apellido; }
    public void setApellido(String apellido) { this.apellido = apellido; }
    public String getApellidoPaterno() { return apellidoPaterno; }
    public void setApellidoPaterno(String apellidoPaterno) { this.apellidoPaterno = apellidoPaterno; }
    public String getApellidoMaterno() { return apellidoMaterno; }
    public void setApellidoMaterno(String apellidoMaterno) { this.apellidoMaterno = apellidoMaterno; }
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
    public int getRachaActual() { return rachaActual; }
    public void setRachaActual(int rachaActual) { this.rachaActual = rachaActual; }
    public int getNivel() { return nivel; }
    public void setNivel(int nivel) { this.nivel = nivel; }
    public String getContrasenaGenerada() { return contrasenaGenerada; }
    public void setContrasenaGenerada(String contrasenaGenerada) { this.contrasenaGenerada = contrasenaGenerada; }
    public UUID getPlanId() { return planId; }
    public void setPlanId(UUID planId) { this.planId = planId; }
    public LocalDate getFechaActivacionMembresia() { return fechaActivacionMembresia; }
    public void setFechaActivacionMembresia(LocalDate fechaActivacionMembresia) { this.fechaActivacionMembresia = fechaActivacionMembresia; }
    public LocalDate getFechaExpiracionMembresia() { return fechaExpiracionMembresia; }
    public void setFechaExpiracionMembresia(LocalDate fechaExpiracionMembresia) { this.fechaExpiracionMembresia = fechaExpiracionMembresia; }
    public int getClasesConsumidasEsteMes() { return clasesConsumidasEsteMes; }
    public void setClasesConsumidasEsteMes(int clasesConsumidasEsteMes) { this.clasesConsumidasEsteMes = clasesConsumidasEsteMes; }
    public LocalDate getUltimoPagoFecha() { return ultimoPagoFecha; }
    public void setUltimoPagoFecha(LocalDate ultimoPagoFecha) { this.ultimoPagoFecha = ultimoPagoFecha; }
    public String getUltimoPagoEstado() { return ultimoPagoEstado; }
    public void setUltimoPagoEstado(String ultimoPagoEstado) { this.ultimoPagoEstado = ultimoPagoEstado; }
}
