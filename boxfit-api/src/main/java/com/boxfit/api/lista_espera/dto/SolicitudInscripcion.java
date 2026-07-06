package com.boxfit.api.lista_espera.dto;

import java.util.UUID;

public class SolicitudInscripcion {
    private UUID claseId;

    public UUID getClaseId() {
        return claseId;
    }

    public void setClaseId(UUID claseId) {
        this.claseId = claseId;
    }
}
