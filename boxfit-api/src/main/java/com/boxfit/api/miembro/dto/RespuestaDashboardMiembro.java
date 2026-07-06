package com.boxfit.api.miembro.dto;

import java.time.LocalDate;

public class RespuestaDashboardMiembro {

    private String nombre;
    private int rachaActual;
    private Integer score;
    private int nivel;
    private int badges;
    private String planNombre;
    private int clasesConsumidas;
    private int clasesPorMes;
    private int clasesRestantes;
    private LocalDate fechaExpiracion;
    private boolean membresiaActiva;
    private String estadoUltimoPago;
    private Long diasParaVencimiento;
    private Integer creditos;

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public int getRachaActual() { return rachaActual; }
    public void setRachaActual(int rachaActual) { this.rachaActual = rachaActual; }
    public Integer getScore() { return score; }
    public void setScore(Integer score) { this.score = score; }
    public int getNivel() { return nivel; }
    public void setNivel(int nivel) { this.nivel = nivel; }
    public int getBadges() { return badges; }
    public void setBadges(int badges) { this.badges = badges; }
    public String getPlanNombre() { return planNombre; }
    public void setPlanNombre(String planNombre) { this.planNombre = planNombre; }
    public int getClasesConsumidas() { return clasesConsumidas; }
    public void setClasesConsumidas(int clasesConsumidas) { this.clasesConsumidas = clasesConsumidas; }
    public int getClasesPorMes() { return clasesPorMes; }
    public void setClasesPorMes(int clasesPorMes) { this.clasesPorMes = clasesPorMes; }
    public int getClasesRestantes() { return clasesRestantes; }
    public void setClasesRestantes(int clasesRestantes) { this.clasesRestantes = clasesRestantes; }
    public LocalDate getFechaExpiracion() { return fechaExpiracion; }
    public void setFechaExpiracion(LocalDate fechaExpiracion) { this.fechaExpiracion = fechaExpiracion; }
    public boolean isMembresiaActiva() { return membresiaActiva; }
    public void setMembresiaActiva(boolean membresiaActiva) { this.membresiaActiva = membresiaActiva; }
    public String getEstadoUltimoPago() { return estadoUltimoPago; }
    public void setEstadoUltimoPago(String estadoUltimoPago) { this.estadoUltimoPago = estadoUltimoPago; }
    public Long getDiasParaVencimiento() { return diasParaVencimiento; }
    public void setDiasParaVencimiento(Long diasParaVencimiento) { this.diasParaVencimiento = diasParaVencimiento; }
    public Integer getCreditos() { return creditos; }
    public void setCreditos(Integer creditos) { this.creditos = creditos; }
}
