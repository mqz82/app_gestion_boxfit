package com.boxfit.api.membresia;

import com.boxfit.api.membresia.dto.RespuestaMembresia;
import com.boxfit.api.membresia.dto.SolicitudCongelarMembresia;
import com.boxfit.api.membresia.dto.SolicitudCrearMembresia;
import com.boxfit.api.miembro.EntidadMiembro;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface IServicioMembresia {
    RespuestaMembresia crearMembresia(UUID miembroId, SolicitudCrearMembresia solicitud);
    RespuestaMembresia congelar(UUID membresiaId, SolicitudCongelarMembresia solicitud);
    RespuestaMembresia reactivar(UUID membresiaId);
    void cancelar(UUID membresiaId);
    Optional<EntidadMembresia> obtenerMembresiaVigente(UUID miembroId);
    List<RespuestaMembresia> listarMembresiasPorMiembro(UUID miembroId);
    RespuestaMembresia obtenerMembresiaRespuesta(UUID miembroId);
    void validarParaReservar(EntidadMiembro miembro, UUID horarioId, LocalDate fechaReserva);
    void validarParaAsistir(EntidadMiembro miembro, UUID horarioId);
    void consumirCredito(UUID miembroId, UUID reservaId);
    void devolverCredito(UUID miembroId, UUID reservaId, String motivo);
    void penalizarCredito(UUID miembroId, String motivo);
}
