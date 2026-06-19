package com.boxfit.api.asistencia.dto;

import java.util.UUID;

public class RespuestaAsistenciaHoy {

    private UUID miembroId;
    private String nombre;
    private String apellido;

    public RespuestaAsistenciaHoy(UUID miembroId, String nombre, String apellido) {
        this.miembroId = miembroId;
        this.nombre = nombre;
        this.apellido = apellido;
    }

    public UUID getMiembroId() { return miembroId; }
    public String getNombre() { return nombre; }
    public String getApellido() { return apellido; }
}
