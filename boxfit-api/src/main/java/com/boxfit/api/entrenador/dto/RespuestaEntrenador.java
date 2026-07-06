package com.boxfit.api.entrenador.dto;

import com.boxfit.api.entrenador.EntidadEntrenador;
import com.boxfit.api.persona.EntidadPersona;
import java.util.UUID;

public class RespuestaEntrenador {

    private UUID id;
    private String nombre;
    private String apellido;
    private String apellidoPaterno;
    private String apellidoMaterno;
    private String correo;
    private boolean activo;

    public static RespuestaEntrenador desdeEntidad(EntidadEntrenador entrenador) {
        return desdeEntidad(entrenador, null);
    }

    public static RespuestaEntrenador desdeEntidad(EntidadEntrenador entrenador, EntidadPersona persona) {
        RespuestaEntrenador respuesta = new RespuestaEntrenador();
        respuesta.id = entrenador.getId();
        respuesta.activo = entrenador.isActivo();

        if (persona == null) {
            throw new IllegalStateException("Entrenador sin persona asociada: " + entrenador.getId());
        }
        respuesta.nombre = persona.getNombre();
        respuesta.apellidoPaterno = persona.getApellidoPaterno();
        respuesta.apellidoMaterno = persona.getApellidoMaterno();
        respuesta.apellido = concatenarApellidos(respuesta.apellidoPaterno, respuesta.apellidoMaterno);
        respuesta.correo = persona.getCorreo();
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
    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
}
