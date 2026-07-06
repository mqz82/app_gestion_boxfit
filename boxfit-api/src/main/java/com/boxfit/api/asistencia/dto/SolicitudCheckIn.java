package com.boxfit.api.asistencia.dto;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public class SolicitudCheckIn {
    @NotNull
    private UUID claseId;

    public UUID getClaseId() {
        return claseId;
    }

    public void setClaseId(UUID claseId) {
        this.claseId = claseId;
    }
}
