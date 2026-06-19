package com.boxfit.api.encuesta.dto;

import java.util.UUID;

public class RespuestaEncuestaPendiente {

    private UUID id;
    private String titulo;
    private int totalPreguntas;

    public RespuestaEncuestaPendiente(UUID id, String titulo, int totalPreguntas) {
        this.id = id;
        this.titulo = titulo;
        this.totalPreguntas = totalPreguntas;
    }

    public UUID getId() { return id; }
    public String getTitulo() { return titulo; }
    public int getTotalPreguntas() { return totalPreguntas; }
}
