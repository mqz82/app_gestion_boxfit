package com.boxfit.api.rutina.dto;

import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class SolicitudActualizarRutina {

    @NotBlank
    private String nombre;
    private String descripcion;

    @NotBlank
    private String tipoWod;

    private List<EjercicioDto> ejercicios = new ArrayList<>();
    private String urlVideo;
    private LocalDate fechaProgramada;
    private UUID entrenadorId;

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
