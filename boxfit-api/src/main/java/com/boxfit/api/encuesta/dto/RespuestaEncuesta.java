package com.boxfit.api.encuesta.dto;

import com.boxfit.api.encuesta.EntidadEncuesta;
import java.util.List;
import java.util.UUID;

public class RespuestaEncuesta {

    private UUID id;
    private String titulo;
    private List<PreguntaDto> preguntas;
    private boolean activa;

    public static RespuestaEncuesta desdeEntidad(EntidadEncuesta encuesta) {
        RespuestaEncuesta r = new RespuestaEncuesta();
        r.id = encuesta.getId();
        r.titulo = encuesta.getTitulo();
        r.preguntas = encuesta.getPreguntas().stream().map(p -> {
            PreguntaDto dto = new PreguntaDto();
            dto.setTexto(p.getTexto());
            dto.setTipo(p.getTipo());
            return dto;
        }).toList();
        r.activa = encuesta.isActiva();
        return r;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public List<PreguntaDto> getPreguntas() { return preguntas; }
    public void setPreguntas(List<PreguntaDto> preguntas) { this.preguntas = preguntas; }
    public boolean isActiva() { return activa; }
    public void setActiva(boolean activa) { this.activa = activa; }
}
