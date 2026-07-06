package com.boxfit.api.plan.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public class SolicitudCrearPlan {

    @NotBlank
    private String nombre;

    @Positive
    private BigDecimal precio;

    @Positive
    private int clasesPorMes;

    private int diasDuracion = 30;

    private String tipo = "MENSUAL";

    private boolean esIlimitado;

    private String descripcion;

    private String beneficios = "[]";

    private boolean esTrial;

    private List<UUID> horariosIds;

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public BigDecimal getPrecio() { return precio; }
    public void setPrecio(BigDecimal precio) { this.precio = precio; }
    public int getClasesPorMes() { return clasesPorMes; }
    public void setClasesPorMes(int clasesPorMes) { this.clasesPorMes = clasesPorMes; }
    public int getDiasDuracion() { return diasDuracion; }
    public void setDiasDuracion(int diasDuracion) { this.diasDuracion = diasDuracion; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public boolean isEsIlimitado() { return esIlimitado; }
    public void setEsIlimitado(boolean esIlimitado) { this.esIlimitado = esIlimitado; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public String getBeneficios() { return beneficios; }
    public void setBeneficios(String beneficios) { this.beneficios = beneficios; }
    public boolean isEsTrial() { return esTrial; }
    public void setEsTrial(boolean esTrial) { this.esTrial = esTrial; }
    public List<UUID> getHorariosIds() { return horariosIds; }
    public void setHorariosIds(List<UUID> horariosIds) { this.horariosIds = horariosIds; }
}
