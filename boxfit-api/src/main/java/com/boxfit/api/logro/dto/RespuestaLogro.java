package com.boxfit.api.logro.dto;

import com.boxfit.api.logro.EntidadLogro;
import java.util.UUID;

public class RespuestaLogro {

    private UUID id;
    private String nombre;
    private String descripcion;
    private String icono;
    private String tipo;
    private boolean obtenido;

    public static RespuestaLogro desdeEntidad(EntidadLogro logro, boolean obtenido) {
        RespuestaLogro r = new RespuestaLogro();
        r.id = logro.getId();
        r.nombre = logro.getNombre();
        r.descripcion = logro.getDescripcion();
        r.icono = logro.getIcono();
        r.tipo = logro.getTipo();
        r.obtenido = obtenido;
        return r;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public String getIcono() { return icono; }
    public void setIcono(String icono) { this.icono = icono; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public boolean isObtenido() { return obtenido; }
    public void setObtenido(boolean obtenido) { this.obtenido = obtenido; }
}
