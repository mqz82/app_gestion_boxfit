package com.boxfit.api.usuariobox.dto;

import com.boxfit.api.afiliacion.EntidadAfiliacionGimnasio;
import com.boxfit.api.persona.EntidadPersona;
import com.boxfit.api.seguridad.Rol;
import com.boxfit.api.usuario.EntidadUsuario;

import java.time.LocalDateTime;
import java.util.UUID;

public class RespuestaUsuarioBox {

    private UUID id;
    private String correo;
    private Rol rol;
    private boolean activo;
    private LocalDateTime creadoEn;
    private String nombre;
    private String apellidoPaterno;
    private String apellidoMaterno;

    public RespuestaUsuarioBox(UUID id, String correo, Rol rol, boolean activo, LocalDateTime creadoEn) {
        this.id = id;
        this.correo = correo;
        this.rol = rol;
        this.activo = activo;
        this.creadoEn = creadoEn;
    }

    public static RespuestaUsuarioBox desdeAfiliacion(EntidadAfiliacionGimnasio afiliacion,
                                                       EntidadPersona persona,
                                                       EntidadUsuario usuario) {
        RespuestaUsuarioBox respuesta = new RespuestaUsuarioBox(
                afiliacion.getId(),
                persona != null ? persona.getCorreo() : null,
                afiliacion.getRol(),
                afiliacion.isActivo(),
                afiliacion.getCreadoEn()
        );
        if (persona != null) {
            respuesta.setNombre(persona.getNombre());
            respuesta.setApellidoPaterno(persona.getApellidoPaterno());
            respuesta.setApellidoMaterno(persona.getApellidoMaterno());
        }
        return respuesta;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public Rol getRol() {
        return rol;
    }

    public void setRol(Rol rol) {
        this.rol = rol;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public LocalDateTime getCreadoEn() {
        return creadoEn;
    }

    public void setCreadoEn(LocalDateTime creadoEn) {
        this.creadoEn = creadoEn;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellidoPaterno() {
        return apellidoPaterno;
    }

    public void setApellidoPaterno(String apellidoPaterno) {
        this.apellidoPaterno = apellidoPaterno;
    }

    public String getApellidoMaterno() {
        return apellidoMaterno;
    }

    public void setApellidoMaterno(String apellidoMaterno) {
        this.apellidoMaterno = apellidoMaterno;
    }
}
