package com.boxfit.api.asistencia;

import com.boxfit.api.asistencia.dto.RespuestaCheckIn;
import com.boxfit.api.asistencia.dto.SolicitudCheckIn;
import com.boxfit.api.asistencia.dto.SolicitudCheckInManual;
import com.boxfit.api.clase.EntidadClase;
import com.boxfit.api.clase.RepositorioClase;
import com.boxfit.api.comun.IClockProvider;
import com.boxfit.api.comun.ManejadorGlobalExcepciones;
import com.boxfit.api.gimnasio.ContextoGimnasio;
import com.boxfit.api.horario.EntidadHorario;
import com.boxfit.api.horario.RepositorioHorario;
import com.boxfit.api.membresia.IServicioMembresia;
import com.boxfit.api.miembro.EntidadMiembro;
import com.boxfit.api.miembro.IServicioMiembro;
import com.boxfit.api.miembro.RepositorioMiembro;
import com.boxfit.api.reserva.EntidadReserva;
import com.boxfit.api.reserva.EstadoReserva;
import com.boxfit.api.reserva.RepositorioReserva;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class ServicioAsistencia {

    private static final long MINUTOS_ANTES_PARA_CHECKIN = 30;
    private static final long MINUTOS_DESPUES_PARA_CHECKIN = 15;

    private final RepositorioAsistencia repositorioAsistencia;
    private final RepositorioReserva repositorioReserva;
    private final RepositorioClase repositorioClase;
    private final RepositorioHorario repositorioHorario;
    private final RepositorioMiembro repositorioMiembro;
    private final IServicioMiembro servicioMiembro;
    private final IServicioMembresia servicioMembresia;
    private final IClockProvider clockProvider;


    public ServicioAsistencia(RepositorioAsistencia repositorioAsistencia, RepositorioReserva repositorioReserva, RepositorioClase repositorioClase, RepositorioHorario repositorioHorario, RepositorioMiembro repositorioMiembro, IServicioMiembro servicioMiembro, IServicioMembresia servicioMembresia, IClockProvider clockProvider) {
        this.repositorioAsistencia = repositorioAsistencia;
        this.repositorioReserva = repositorioReserva;
        this.repositorioClase = repositorioClase;
        this.repositorioHorario = repositorioHorario;
        this.repositorioMiembro = repositorioMiembro;
        this.servicioMiembro = servicioMiembro;
        this.servicioMembresia = servicioMembresia;
        this.clockProvider = clockProvider;
    }

    @Transactional
    public RespuestaCheckIn hacerCheckIn(SolicitudCheckIn solicitud, String origen) {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();
        EntidadMiembro miembro = servicioMiembro.obtenerMiembroActual();

        EntidadClase clase = repositorioClase.findById(solicitud.getClaseId())
                .orElseThrow(() -> new ManejadorGlobalExcepciones.RecursoNoEncontradoException("Clase no encontrada"));

        EntidadHorario horario = repositorioHorario.findById(clase.getHorarioId())
                .orElseThrow(() -> new ManejadorGlobalExcepciones.RecursoNoEncontradoException("Horario no encontrado"));

        LocalDateTime ahora = clockProvider.now();
        LocalDateTime inicioClase = clase.getFecha().atTime(horario.getHora());

        if (ahora.isBefore(inicioClase.minusMinutes(MINUTOS_ANTES_PARA_CHECKIN)) ||
            ahora.isAfter(inicioClase.plusMinutes(MINUTOS_DESPUES_PARA_CHECKIN))) {
            throw new RuntimeException("Fuera de la ventana de check-in. Disponible desde " + MINUTOS_ANTES_PARA_CHECKIN + " min antes hasta " + MINUTOS_DESPUES_PARA_CHECKIN + " min después.");
        }
        
        EntidadReserva reserva = repositorioReserva.findByGimnasioIdAndMiembroIdAndClaseIdAndEstadoIn(gimnasioId, miembro.getId(), clase.getId(), List.of(EstadoReserva.ACTIVA))
                .orElseThrow(() -> new ManejadorGlobalExcepciones.RecursoNoEncontradoException("No tienes una reserva activa para esta clase."));

        reserva.setEstado(EstadoReserva.COMPLETADA);
        repositorioReserva.save(reserva);

        var membresiaVigente = servicioMiembro.obtenerMembresiaVigenteMiembroActual()
                .orElseThrow(() -> new RuntimeException("No se encontró una membresía activa para registrar la asistencia."));

        EntidadAsistencia asistencia = new EntidadAsistencia();
        asistencia.setGimnasioId(gimnasioId);
        asistencia.setClaseId(clase.getId());
        asistencia.setMiembroId(miembro.getId());
        asistencia.setMembresiaId(membresiaVigente.getId());
        asistencia.setFechaCheckin(ahora);
        asistencia.setEstado("ASISTIO");
        asistencia.setOrigen(origen);
        asistencia.setReservaId(reserva.getId());

        repositorioAsistencia.save(asistencia);
        
        return RespuestaCheckIn.desdeEntidad(asistencia);
    }

    @Transactional
    public RespuestaCheckIn hacerCheckInManual(SolicitudCheckInManual solicitud) {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();

        EntidadMiembro miembro = repositorioMiembro.findByIdAndGimnasioId(solicitud.getMiembroId(), gimnasioId)
                .orElseThrow(() -> new ManejadorGlobalExcepciones.RecursoNoEncontradoException("Miembro no encontrado"));

        var membresiaVigente = servicioMembresia.obtenerMembresiaVigente(miembro.getId())
                .orElseThrow(() -> new RuntimeException("El miembro no tiene una membresía activa."));

        LocalDate hoy = LocalDate.now();

        EntidadClase clase = repositorioClase.findByHorarioIdAndFecha(solicitud.getHorarioId(), hoy)
                .orElseThrow(() -> new ManejadorGlobalExcepciones.RecursoNoEncontradoException("No hay clase programada para este horario hoy"));

        var reservaOpt = repositorioReserva.findByGimnasioIdAndMiembroIdAndClaseIdAndEstadoIn(
                gimnasioId, miembro.getId(), clase.getId(), List.of(EstadoReserva.ACTIVA, EstadoReserva.CONFIRMADA));

        reservaOpt.ifPresent(reserva -> {
            reserva.setEstado(EstadoReserva.COMPLETADA);
            repositorioReserva.save(reserva);
        });

        EntidadAsistencia asistencia = new EntidadAsistencia();
        asistencia.setGimnasioId(gimnasioId);
        asistencia.setClaseId(clase.getId());
        asistencia.setMiembroId(miembro.getId());
        asistencia.setMembresiaId(membresiaVigente.getId());
        asistencia.setFechaCheckin(clockProvider.now());
        asistencia.setEstado("ASISTIO");
        asistencia.setOrigen("PRESENCIAL");
        asistencia.setReservaId(reservaOpt.map(EntidadReserva::getId).orElse(null));

        repositorioAsistencia.save(asistencia);

        return RespuestaCheckIn.desdeEntidad(asistencia);
    }

    @Transactional
    public EntidadAsistencia actualizarEstadoAsistencia(UUID asistenciaId, String nuevoEstado) {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();
        EntidadAsistencia asistencia = repositorioAsistencia.findById(asistenciaId)
                .orElseThrow(() -> new ManejadorGlobalExcepciones.RecursoNoEncontradoException("Asistencia no encontrada"));

        if (!asistencia.getGimnasioId().equals(gimnasioId)) {
            throw new RuntimeException("Asistencia no encontrada");
        }

        if (!List.of("ASISTIO", "NO_ASISTIO", "TARDIO", "JUSTIFICADO").contains(nuevoEstado)) {
            throw new RuntimeException("Estado inválido: " + nuevoEstado);
        }

        asistencia.setEstado(nuevoEstado);
        return repositorioAsistencia.save(asistencia);
    }

    public List<EntidadAsistencia> obtenerReporteAsistencias(UUID miembroId, UUID claseId, LocalDate desde, LocalDate hasta) {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();

        if (miembroId != null) {
            return repositorioAsistencia.findByGimnasioIdAndMiembroIdAndFechaCheckinBetween(gimnasioId, miembroId, desde.atStartOfDay(), hasta.plusDays(1).atStartOfDay());
        } else if (claseId != null) {
            return repositorioAsistencia.findByGimnasioIdAndClaseIdAndFechaCheckinBetween(gimnasioId, claseId, desde.atStartOfDay(), hasta.plusDays(1).atStartOfDay());
        } else {
            return repositorioAsistencia.findByGimnasioIdAndFechaCheckinBetween(gimnasioId, desde.atStartOfDay(), hasta.plusDays(1).atStartOfDay());
        }
    }
}
