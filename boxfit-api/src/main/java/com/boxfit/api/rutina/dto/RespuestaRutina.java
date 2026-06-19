package com.boxfit.api.rutina.dto;

import com.boxfit.api.rutina.EntidadRutina;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public class RespuestaRutina {

    private UUID id;
    private String nombre;
    private String descripcion;
    private String tipoWod;
    private List<EjercicioDto> ejercicios;
    private String urlVideo;
    private LocalDate fechaProgramada;
    private UUID entrenadorId;

    public static RespuestaRutina desdeEntidad(EntidadRutina rutina) {
        RespuestaRutina respuesta = new RespuestaRutina();
        respuesta.id = rutina.getId();
        respuesta.nombre = rutina.getNombre();
        respuesta.descripcion = rutina.getDescripcion();
        respuesta.tipoWod = rutina.getTipoWod();
        respuesta.ejercicios = rutina.getEjercicios().stream().map(e -> {
            EjercicioDto dto = new EjercicioDto();
            dto.setNombre(e.getNombre());
            dto.setRepeticiones(e.getRepeticiones());
            dto.setPeso(e.getPeso());
            dto.setNotas(e.getNotas());
            return dto;
        }).toList();
        respuesta.urlVideo = rutina.getUrlVideo();
        respuesta.fechaProgramada = rutina.getFechaProgramada();
        respuesta.entrenadorId = rutina.getEntrenadorId();
        return respuesta;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public String getTipoWod() { return tipoWod; }
    public void setTipoWod(String tipoWod) { this.tipoWod = tipoWod; }
    public List<EjercicioDto> getEjercicios() { return ejercicios; }
    public void setEjercicios(List<EjercicioDto> ejercicios) { this.ejercicios = ejercicios; }
    public String getUrlVideo() { return urlVideo; }
    public void setUrlVideo(String urlVideo) { this.urlVideo = urlVideo; }
    public LocalDate getFechaProgramada() { return fechaProgramada; }
    public void setFechaProgramada(LocalDate fechaProgramada) { this.fechaProgramada = fechaProgramada; }
    public UUID getEntrenadorId() { return entrenadorId; }
    public void setEntrenadorId(UUID entrenadorId) { this.entrenadorId = entrenadorId; }
}
