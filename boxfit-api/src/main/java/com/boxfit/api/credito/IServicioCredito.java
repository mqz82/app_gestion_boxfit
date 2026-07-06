package com.boxfit.api.credito;

import com.boxfit.api.membresia.EntidadMembresia;
import com.boxfit.api.plan.EntidadPlan;

import java.util.List;
import java.util.UUID;

public interface IServicioCredito {
    void abonar(EntidadMembresia membresia, EntidadPlan plan, UUID pagoId);
    void consumir(EntidadMembresia membresia, UUID reservaId);
    void devolver(EntidadMembresia membresia, UUID reservaId, String motivo);
    void penalizar(EntidadMembresia membresia, String motivo);
    void resetMensual(EntidadMembresia membresia);
    List<EntidadMovimientoCredito> listarMovimientos(UUID membresiaId);
}
