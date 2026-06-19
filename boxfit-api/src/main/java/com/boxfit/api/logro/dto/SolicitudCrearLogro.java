package com.boxfit.api.logro.dto;

import jakarta.validation.constraints.NotBlank;
import java.util.Map;

public class SolicitudCrearLogro {

    @NotBlank
    private String nombre;
    private String descripcion;
    private String icono;

    @NotBlank
    private String tipo;

    private Map<String, Object> condicion;

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public String getIcono() { return icono; }
    public void setIcono(String icono) { this.icono = icono; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public Map<String, Object> getCondicion() { return condicion; }
    public void setCondicion(Map<String, Object> condicion) { this.condicion = condicion; }
}
