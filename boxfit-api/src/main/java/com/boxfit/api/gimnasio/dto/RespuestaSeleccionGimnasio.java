package com.boxfit.api.gimnasio.dto;

public class RespuestaSeleccionGimnasio {

    private String token;

    public RespuestaSeleccionGimnasio(String token) {
        this.token = token;
    }

    public String getToken() { return token; }
}
