package com.boxfit.api.usuariobox.dto;

import jakarta.validation.constraints.NotNull;

public class SolicitudCambiarEstado {

    @NotNull(message = "El estado es obligatorio")
    private boolean activo;

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }
}
