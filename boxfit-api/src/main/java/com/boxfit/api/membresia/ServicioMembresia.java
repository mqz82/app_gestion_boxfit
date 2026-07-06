package com.boxfit.api.membresia;

import com.boxfit.api.comun.ManejadorGlobalExcepciones.EstadoInvalidoException;
import com.boxfit.api.comun.ManejadorGlobalExcepciones.RecursoNoEncontradoException;
import com.boxfit.api.credito.IServicioCredito;
import com.boxfit.api.gimnasio.ContextoGimnasio;
import com.boxfit.api.horario.EntidadHorario;
import com.boxfit.api.miembro.EntidadMiembro;
import com.boxfit.api.miembro.RepositorioMiembro;
import com.boxfit.api.membresia.dto.RespuestaMembresia;
import com.boxfit.api.membresia.dto.SolicitudCongelarMembresia;
import com.boxfit.api.membresia.dto.SolicitudCrearMembresia;
import com.boxfit.api.pago.EntidadPago;
import com.boxfit.api.pago.RepositorioPago;
import com.boxfit.api.plan.EntidadPlan;
import com.boxfit.api.plan.RepositorioPlan;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class ServicioMembresia implements IServicioMembresia {

    private final RepositorioMembresia repositorioMembresia;
    private final RepositorioMiembro repositorioMiembro;
    private final RepositorioPlan repositorioPlan;
    private final RepositorioPago repositorioPago;
    private final IServicioCredito servicioCredito;

    public ServicioMembresia(RepositorioMembresia repositorioMembresia,
                             RepositorioMiembro repositorioMiembro,
                             RepositorioPlan repositorioPlan,
                             RepositorioPago repositorioPago,
                             IServicioCredito servicioCredito) {
        this.repositorioMembresia = repositorioMembresia;
        this.repositorioMiembro = repositorioMiembro;
        this.repositorioPlan = repositorioPlan;
        this.repositorioPago = repositorioPago;
        this.servicioCredito = servicioCredito;
    }

    @Transactional
    public RespuestaMembresia crearMembresia(UUID miembroId, SolicitudCrearMembresia solicitud) {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();
        EntidadMiembro miembro = repositorioMiembro.findByIdAndGimnasioId(miembroId, gimnasioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Miembro no encontrado"));

        EntidadPlan plan = repositorioPlan.findByIdAndGimnasioId(solicitud.getPlanId(), gimnasioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Plan no encontrado"));

        LocalDate fechaInicio = solicitud.getFechaInicio();
        LocalDate fechaFin = fechaInicio.plusDays(plan.getDiasDuracion());

        EntidadMembresia membresia = new EntidadMembresia();
        membresia.setGimnasioId(gimnasioId);
        membresia.setMiembroId(miembroId);
        membresia.setPlanId(plan.getId());
        membresia.setEstado("ACTIVA");
        membresia.setFechaInicio(fechaInicio);
        membresia.setFechaFin(fechaFin);
        membresia.setClasesIncluidas(plan.isEsIlimitado() ? 0 : plan.getClasesPorMes());
        membresia.setClasesConsumidas(0);
        if (solicitud.getPagoId() != null) {
            membresia.setPagoId(solicitud.getPagoId());
        }
        membresia = repositorioMembresia.save(membresia);

        if (solicitud.getPagoId() != null) {
            servicioCredito.abonar(membresia, plan, solicitud.getPagoId());
        }

        sincronizarCache(miembro, plan, membresia);
        repositorioMiembro.save(miembro);

        return RespuestaMembresia.desdeEntidad(membresia, plan.getNombre());
    }

    @Transactional
    public RespuestaMembresia congelar(UUID membresiaId, SolicitudCongelarMembresia solicitud) {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();
        EntidadMembresia membresia = repositorioMembresia.findByIdAndGimnasioId(membresiaId, gimnasioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Membresia no encontrada"));

        if (!"ACTIVA".equals(membresia.getEstado())) {
            throw new EstadoInvalidoException("Solo se pueden congelar membresias activas");
        }

        long diasCongelamiento = solicitud.getHasta().toEpochDay() - solicitud.getDesde().toEpochDay();
        if (diasCongelamiento <= 0) {
            throw new EstadoInvalidoException("El periodo de congelacion debe ser valido");
        }

        membresia.setEstado("CONGELADA");
        membresia.setFechaCongelacionInicio(solicitud.getDesde());
        membresia.setFechaCongelacionFin(solicitud.getHasta());
        membresia.setFechaFin(membresia.getFechaFin().plusDays(diasCongelamiento));
        membresia = repositorioMembresia.save(membresia);

        EntidadPlan plan = repositorioPlan.findByIdAndGimnasioId(membresia.getPlanId(), gimnasioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Plan no encontrado"));
        return RespuestaMembresia.desdeEntidad(membresia, plan.getNombre());
    }

    @Transactional
    public RespuestaMembresia reactivar(UUID membresiaId) {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();
        EntidadMembresia membresia = repositorioMembresia.findByIdAndGimnasioId(membresiaId, gimnasioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Membresia no encontrada"));

        if (!"CONGELADA".equals(membresia.getEstado())) {
            throw new EstadoInvalidoException("Solo se pueden reactivar membresias congeladas");
        }

        membresia.setEstado("ACTIVA");
        membresia = repositorioMembresia.save(membresia);

        EntidadPlan plan = repositorioPlan.findByIdAndGimnasioId(membresia.getPlanId(), gimnasioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Plan no encontrado"));
        return RespuestaMembresia.desdeEntidad(membresia, plan.getNombre());
    }

    @Transactional
    public void cancelar(UUID membresiaId) {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();
        EntidadMembresia membresia = repositorioMembresia.findByIdAndGimnasioId(membresiaId, gimnasioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Membresia no encontrada"));

        membresia.setEstado("CANCELADA");
        repositorioMembresia.save(membresia);
    }

    public Optional<EntidadMembresia> obtenerMembresiaVigente(UUID miembroId) {
        return repositorioMembresia.findFirstByMiembroIdAndEstadoOrderByFechaInicioDesc(miembroId, "ACTIVA");
    }

    public List<RespuestaMembresia> listarMembresiasPorMiembro(UUID miembroId) {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();
        List<EntidadMembresia> membresias = repositorioMembresia.findByMiembroIdOrderByFechaInicioDesc(miembroId);
        return membresias.stream()
                .map(m -> {
                    EntidadPlan plan = repositorioPlan.findByIdAndGimnasioId(m.getPlanId(), gimnasioId)
                            .orElse(null);
                    return RespuestaMembresia.desdeEntidad(m, plan != null ? plan.getNombre() : "Plan eliminado");
                })
                .toList();
    }

    public RespuestaMembresia obtenerMembresiaRespuesta(UUID miembroId) {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();
        Optional<EntidadMembresia> opt = obtenerMembresiaVigente(miembroId);
        if (opt.isEmpty()) return null;
        EntidadMembresia membresia = opt.get();
        EntidadPlan plan = repositorioPlan.findByIdAndGimnasioId(membresia.getPlanId(), gimnasioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Plan no encontrado"));
        return RespuestaMembresia.desdeEntidad(membresia, plan.getNombre());
    }

    public void validarParaReservar(EntidadMiembro miembro, UUID horarioId, LocalDate fechaReserva) {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();
        EntidadMembresia membresia = obtenerMembresiaVigente(miembro.getId())
                .orElseThrow(() -> new RuntimeException("No tienes una membresia activa"));

        if (membresia.getFechaFin().isBefore(LocalDate.now())) {
            throw new RuntimeException("Tu membresia esta vencida");
        }
        if (fechaReserva != null && fechaReserva.isAfter(membresia.getFechaFin())) {
            throw new RuntimeException("Solo puedes reservar hasta el vencimiento de tu membresia ("
                    + membresia.getFechaFin() + ")");
        }

        EntidadPlan plan = repositorioPlan.findByIdAndGimnasioId(membresia.getPlanId(), gimnasioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Plan no encontrado"));

        if (!plan.isEsIlimitado() && membresia.getClasesConsumidas() >= plan.getClasesPorMes()) {
            throw new RuntimeException("Ya consumiste todas tus clases del mes (" + plan.getClasesPorMes() + ")");
        }

        boolean horarioEnPlan = plan.getHorarios().stream()
                .anyMatch(h -> h.getId().equals(horarioId));
        if (!horarioEnPlan) {
            throw new RuntimeException("Este horario no esta incluido en tu plan");
        }

        validarPagoAlDia(membresia);
    }

    public void validarParaAsistir(EntidadMiembro miembro, UUID horarioId) {
        validarParaReservar(miembro, horarioId, null);
    }

    private void validarPagoAlDia(EntidadMembresia membresia) {
        if (membresia.getPagoId() != null) {
            Optional<EntidadPago> optPago = repositorioPago.findByIdAndGimnasioId(
                    membresia.getPagoId(), membresia.getGimnasioId());
            if (optPago.isPresent()) {
                EntidadPago pago = optPago.get();
                if ("RECHAZADO".equals(pago.getEstado()) || "VENCIDO".equals(pago.getEstado())) {
                    throw new RuntimeException("Pago pendiente. Contacta al box para regularizar.");
                }
            }
        }
    }

    @Transactional
    public void consumirCredito(UUID miembroId, UUID reservaId) {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();
        EntidadMembresia membresia = obtenerMembresiaVigente(miembroId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Membresia no encontrada"));
        if (membresia.isIlimitada()) return;

        servicioCredito.consumir(membresia, reservaId);
        repositorioMembresia.save(membresia);

        EntidadMiembro miembro = repositorioMiembro.findByIdAndGimnasioId(miembroId, gimnasioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Miembro no encontrado"));
        miembro.setClasesConsumidasEsteMes(membresia.getClasesConsumidas());
        repositorioMiembro.save(miembro);
    }

    @Transactional
    public void penalizarCredito(UUID miembroId, String motivo) {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();
        EntidadMembresia membresia = obtenerMembresiaVigente(miembroId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Membresia no encontrada"));
        if (membresia.isIlimitada()) return;

        servicioCredito.penalizar(membresia, motivo);
        repositorioMembresia.save(membresia);

        EntidadMiembro miembro = repositorioMiembro.findByIdAndGimnasioId(miembroId, gimnasioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Miembro no encontrado"));
        miembro.setClasesConsumidasEsteMes(membresia.getClasesConsumidas());
        repositorioMiembro.save(miembro);
    }

    @Transactional
    public void devolverCredito(UUID miembroId, UUID reservaId, String motivo) {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();
        EntidadMembresia membresia = obtenerMembresiaVigente(miembroId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Membresia no encontrada"));
        if (membresia.isIlimitada()) return;

        servicioCredito.devolver(membresia, reservaId, motivo);
        repositorioMembresia.save(membresia);

        EntidadMiembro miembro = repositorioMiembro.findByIdAndGimnasioId(miembroId, gimnasioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Miembro no encontrado"));
        miembro.setClasesConsumidasEsteMes(membresia.getClasesConsumidas());
        repositorioMiembro.save(miembro);
    }

    public List<EntidadMembresia> listarVencimientosProximos(UUID gimnasioId, LocalDate desde, LocalDate hasta) {
        return repositorioMembresia.findByGimnasioIdAndFechaFinBetween(gimnasioId, desde, hasta);
    }

    public List<EntidadMembresia> listarMembresiasVencidas(UUID gimnasioId) {
        return repositorioMembresia.findByGimnasioIdAndEstado(gimnasioId, "VENCIDA");
    }

    private void sincronizarCache(EntidadMiembro miembro, EntidadPlan plan, EntidadMembresia membresia) {
        miembro.setPlanId(plan.getId());
        miembro.setFechaActivacionMembresia(membresia.getFechaInicio());
        miembro.setFechaExpiracionMembresia(membresia.getFechaFin());
        miembro.setClasesConsumidasEsteMes(membresia.getClasesConsumidas());
    }
}
