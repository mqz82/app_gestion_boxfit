package com.boxfit.api.encuesta.dto;

import jakarta.validation.constraints.NotBlank;
import java.util.ArrayList;
import java.util.List;

public class SolicitudCrearEncuesta {

    @NotBlank
    private String titulo;

    private List<PreguntaDto> preguntas = new ArrayList<>();

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public List<PreguntaDto> getPreguntas() { return preguntas; }
    public void setPreguntas(List<PreguntaDto> preguntas) { this.preguntas = preguntas; }
}
