package com.boxfit.api.entrenador.dto;

import com.boxfit.api.entrenador.EntidadEntrenador;
import java.util.UUID;

public class RespuestaEntrenador {

    private UUID id;
    private String nombre;
    private String apellido;
    private String correo;
    private boolean activo;

    public static RespuestaEntrenador desdeEntidad(EntidadEntrenador entrenador) {
        RespuestaEntrenador respuesta = new RespuestaEntrenador();
        respuesta.id = entrenador.getId();
        respuesta.nombre = entrenador.getNombre();
        respuesta.apellido = entrenador.getApellido();
        respuesta.correo = entrenador.getCorreo();
        respuesta.activo = entrenador.isActivo();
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
    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
}
