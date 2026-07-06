package com.boxfit.api.asistencia.dto;

import com.boxfit.api.asistencia.EntidadAsistencia;

import java.time.LocalDateTime;
import java.util.UUID;

public class RespuestaCheckIn {
    private UUID asistenciaId;
    private UUID claseId;
    private UUID miembroId;
    private LocalDateTime fechaCheckin;
    private String origen;
    private String estado;

    public static RespuestaCheckIn desdeEntidad(EntidadAsistencia asistencia) {
        RespuestaCheckIn dto = new RespuestaCheckIn();
        dto.setAsistenciaId(asistencia.getId());
        dto.setClaseId(asistencia.getClaseId());
        dto.setMiembroId(asistencia.getMiembroId());
        dto.setFechaCheckin(asistencia.getFechaCheckin());
        dto.setOrigen(asistencia.getOrigen());
        dto.setEstado(asistencia.getEstado());
        return dto;
    }

    // Getters y Setters
    public UUID getAsistenciaId() { return asistenciaId; }
    public void setAsistenciaId(UUID asistenciaId) { this.asistenciaId = asistenciaId; }
    public UUID getClaseId() { return claseId; }
    public void setClaseId(UUID claseId) { this.claseId = claseId; }
    public UUID getMiembroId() { return miembroId; }
    public void setMiembroId(UUID miembroId) { this.miembroId = miembroId; }
    public LocalDateTime getFechaCheckin() { return fechaCheckin; }
    public void setFechaCheckin(LocalDateTime fechaCheckin) { this.fechaCheckin = fechaCheckin; }
    public String getOrigen() { return origen; }
    public void setOrigen(String origen) { this.origen = origen; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}
