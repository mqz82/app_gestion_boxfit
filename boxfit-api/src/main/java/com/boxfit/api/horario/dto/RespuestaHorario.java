package com.boxfit.api.horario.dto;

import com.boxfit.api.horario.EntidadHorario;
import java.time.LocalTime;
import java.util.UUID;

public class RespuestaHorario {

    private UUID id;
    private String diaSemana;
    private LocalTime hora;
    private String nombreClase;

    public static RespuestaHorario desdeEntidad(EntidadHorario h) {
        RespuestaHorario r = new RespuestaHorario();
        r.id = h.getId();
        r.diaSemana = h.getDiaSemana();
        r.hora = h.getHora();
        r.nombreClase = h.getNombreClase();
        return r;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getDiaSemana() { return diaSemana; }
    public void setDiaSemana(String diaSemana) { this.diaSemana = diaSemana; }
    public LocalTime getHora() { return hora; }
    public void setHora(LocalTime hora) { this.hora = hora; }
    public String getNombreClase() { return nombreClase; }
    public void setNombreClase(String nombreClase) { this.nombreClase = nombreClase; }
}
