package com.boxfit.api.asistencia.dto;

import java.util.List;
import java.util.UUID;

public class SolicitudRegistrarAsistencia {

    private List<UUID> miembrosIds;

    public List<UUID> getMiembrosIds() { return miembrosIds; }
    public void setMiembrosIds(List<UUID> miembrosIds) { this.miembrosIds = miembrosIds; }
}
