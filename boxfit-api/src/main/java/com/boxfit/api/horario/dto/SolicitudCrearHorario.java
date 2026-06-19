package com.boxfit.api.horario.dto;

import jakarta.validation.constraints.NotBlank;
import java.time.LocalTime;

public class SolicitudCrearHorario {

    @NotBlank
    private String diaSemana;

    private LocalTime hora;

    @NotBlank
    private String nombreClase;

    public String getDiaSemana() { return diaSemana; }
    public void setDiaSemana(String diaSemana) { this.diaSemana = diaSemana; }
    public LocalTime getHora() { return hora; }
    public void setHora(LocalTime hora) { this.hora = hora; }
    public String getNombreClase() { return nombreClase; }
    public void setNombreClase(String nombreClase) { this.nombreClase = nombreClase; }
}
