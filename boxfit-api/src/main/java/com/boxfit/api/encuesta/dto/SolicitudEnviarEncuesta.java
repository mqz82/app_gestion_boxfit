package com.boxfit.api.encuesta.dto;

import java.util.List;
import java.util.UUID;

public class SolicitudEnviarEncuesta {

    private List<UUID> miembrosIds;

    public List<UUID> getMiembrosIds() { return miembrosIds; }
    public void setMiembrosIds(List<UUID> miembrosIds) { this.miembrosIds = miembrosIds; }
}
