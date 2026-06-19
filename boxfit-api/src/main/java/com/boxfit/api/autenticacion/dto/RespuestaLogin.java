package com.boxfit.api.autenticacion.dto;

public class RespuestaLogin {

    private String token;
    private String rol;
    private String nombre;

    public RespuestaLogin(String token, String rol, String nombre) {
        this.token = token;
        this.rol = rol;
        this.nombre = nombre;
    }

    public String getToken() {
        return token;
    }

    public String getRol() {
        return rol;
    }

    public String getNombre() {
        return nombre;
    }
}
