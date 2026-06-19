package com.boxfit.api.miembro.dto;

public class RespuestaDashboardMiembro {

    private String nombre;
    private int rachaActual;
    private Integer score;
    private int nivel;
    private int badges;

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
}
