package com.boxfit.api.autenticacion.dto;

import jakarta.validation.constraints.NotBlank;

public class SolicitudSeleccionarAfiliacion {

    @NotBlank(message = "La afiliación es obligatoria")
    private String afiliacionId;

    public String getAfiliacionId() {
        return afiliacionId;
    }

    public void setAfiliacionId(String afiliacionId) {
        this.afiliacionId = afiliacionId;
    }
}
