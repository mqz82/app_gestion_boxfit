package com.boxfit.api.horario.dto;

import jakarta.validation.constraints.NotBlank;
import java.time.LocalTime;
import java.util.UUID;

public class SolicitudCrearHorario {

    @NotBlank
    private String diaSemana;

    private LocalTime hora;

    @NotBlank
    private String nombreClase;

    private Integer cupo;

    private UUID entrenadorId;

    private String nivel;

    private LocalTime horaFin;

    public String getDiaSemana() { return diaSemana; }
    public void setDiaSemana(String diaSemana) { this.diaSemana = diaSemana; }
    public LocalTime getHora() { return hora; }
    public void setHora(LocalTime hora) { this.hora = hora; }
    public String getNombreClase() { return nombreClase; }
    public void setNombreClase(String nombreClase) { this.nombreClase = nombreClase; }
    public Integer getCupo() { return cupo; }
    public void setCupo(Integer cupo) { this.cupo = cupo; }
    public UUID getEntrenadorId() { return entrenadorId; }
    public void setEntrenadorId(UUID entrenadorId) { this.entrenadorId = entrenadorId; }
    public String getNivel() { return nivel; }
    public void setNivel(String nivel) { this.nivel = nivel; }
    public LocalTime getHoraFin() { return horaFin; }
    public void setHoraFin(LocalTime horaFin) { this.horaFin = horaFin; }
}
