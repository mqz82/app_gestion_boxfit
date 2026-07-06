package com.boxfit.api.asistencia.dto;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public class SolicitudCheckInManual {
    @NotNull
    private UUID miembroId;

    @NotNull
    private UUID horarioId;

    public UUID getMiembroId() { return miembroId; }
    public void setMiembroId(UUID miembroId) { this.miembroId = miembroId; }
    public UUID getHorarioId() { return horarioId; }
    public void setHorarioId(UUID horarioId) { this.horarioId = horarioId; }
}
