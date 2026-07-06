package com.boxfit.api.autenticacion.dto;

import java.util.List;

public class RespuestaLogin {

    private String token;
    private String rol;
    private String nombre;
    private List<AfiliacionResumen> afiliaciones;

    public RespuestaLogin(String token, String rol, String nombre) {
        this.token = token;
        this.rol = rol;
        this.nombre = nombre;
    }

    public RespuestaLogin(String token, String rol, String nombre, List<AfiliacionResumen> afiliaciones) {
        this.token = token;
        this.rol = rol;
        this.nombre = nombre;
        this.afiliaciones = afiliaciones;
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

    public List<AfiliacionResumen> getAfiliaciones() {
        return afiliaciones;
    }

    public static class AfiliacionResumen {
        private String afiliacionId;
        private String gimnasioId;
        private String gimnasioNombre;
        private String rol;

        public AfiliacionResumen(String afiliacionId, String gimnasioId, String gimnasioNombre, String rol) {
            this.afiliacionId = afiliacionId;
            this.gimnasioId = gimnasioId;
            this.gimnasioNombre = gimnasioNombre;
            this.rol = rol;
        }

        public String getAfiliacionId() { return afiliacionId; }
        public String getGimnasioId() { return gimnasioId; }
        public String getGimnasioNombre() { return gimnasioNombre; }
        public String getRol() { return rol; }
    }
}
