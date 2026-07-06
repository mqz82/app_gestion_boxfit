package com.boxfit.api.plan.dto;

import com.boxfit.api.horario.dto.RespuestaHorario;
import com.boxfit.api.plan.EntidadPlan;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public class RespuestaPlan {

    private UUID id;
    private String nombre;
    private BigDecimal precio;
    private int clasesPorMes;
    private int diasDuracion;
    private String tipo;
    private boolean esIlimitado;
    private String descripcion;
    private String beneficios;
    private boolean esTrial;
    private List<RespuestaHorario> horarios;

    public static RespuestaPlan desdeEntidad(EntidadPlan plan) {
        RespuestaPlan r = new RespuestaPlan();
        r.id = plan.getId();
        r.nombre = plan.getNombre();
        r.precio = plan.getPrecio();
        r.clasesPorMes = plan.getClasesPorMes();
        r.diasDuracion = plan.getDiasDuracion();
        r.tipo = plan.getTipo();
        r.esIlimitado = plan.isEsIlimitado();
        r.descripcion = plan.getDescripcion();
        r.beneficios = plan.getBeneficios();
        r.esTrial = plan.isEsTrial();
        r.horarios = plan.getHorarios().stream()
            .map(RespuestaHorario::desdeEntidad)
            .toList();
        return r;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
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
    public List<RespuestaHorario> getHorarios() { return horarios; }
    public void setHorarios(List<RespuestaHorario> horarios) { this.horarios = horarios; }
}
