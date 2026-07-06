package com.boxfit.api.miembro;

import com.boxfit.api.membresia.EntidadMembresia;
import com.boxfit.api.miembro.dto.RespuestaDashboardMiembro;

import java.util.Optional;

public interface IServicioMiembro {
    EntidadMiembro obtenerMiembroActual();
    Optional<EntidadMembresia> obtenerMembresiaVigenteMiembroActual();
    RespuestaDashboardMiembro obtenerDashboardMiembro();
}
