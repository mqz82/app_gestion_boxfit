package com.boxfit.api.reserva;

import com.boxfit.api.clase.EntidadClase;
import com.boxfit.api.clase.RepositorioClase;
import com.boxfit.api.comun.ManejadorGlobalExcepciones.RecursoNoEncontradoException;
import com.boxfit.api.gimnasio.ContextoGimnasio;
import com.boxfit.api.gimnasio.EntidadGimnasio;
import com.boxfit.api.gimnasio.RepositorioGimnasio;
import com.boxfit.api.horario.EntidadHorario;
import com.boxfit.api.horario.RepositorioHorario;
import com.boxfit.api.lista_espera.RepositorioListaEspera;
import com.boxfit.api.lista_espera.ServicioListaEspera;
import com.boxfit.api.miembro.EntidadMiembro;
import com.boxfit.api.miembro.RepositorioMiembro;
import com.boxfit.api.persona.EntidadPersona;
import com.boxfit.api.persona.RepositorioPersona;
import com.boxfit.api.membresia.IServicioMembresia;
import com.boxfit.api.reserva.dto.RespuestaReserva;
import com.boxfit.api.reserva.dto.RespuestaTurnoDia;
import com.boxfit.api.reserva.dto.SolicitudCrearReserva;
import com.boxfit.api.seguridad.UsuarioPrincipal;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class ServicioReserva implements IServicioReserva {

    private static final List<EstadoReserva> ESTADOS_ACTIVOS = List.of(EstadoReserva.ACTIVA, EstadoReserva.CONFIRMADA);
    private static final List<EstadoReserva> ESTADOS_STRIKEABLES = List.of(EstadoReserva.NO_ASISTIO, EstadoReserva.CANCELADA_TARDE);
    private static final int DIAS_VENTANA_STRIKES = 30;
    private static final int DIAS_BLOQUEO = 7;


    private final RepositorioReserva repositorioReserva;
    private final RepositorioMiembro repositorioMiembro;
    private final RepositorioPersona repositorioPersona;
    private final RepositorioHorario repositorioHorario;
    private final RepositorioClase repositorioClase;
    private final RepositorioGimnasio repositorioGimnasio;
    private final RepositorioListaEspera repositorioListaEspera;
    private final IServicioMembresia servicioMembresia;
    private final ServicioListaEspera servicioListaEspera;


    public ServicioReserva(RepositorioReserva repositorioReserva,
                           RepositorioMiembro repositorioMiembro,
                           RepositorioPersona repositorioPersona,
                           RepositorioHorario repositorioHorario,
                           RepositorioClase repositorioClase,
                           RepositorioGimnasio repositorioGimnasio,
                           RepositorioListaEspera repositorioListaEspera,
                           IServicioMembresia servicioMembresia,
                           @Lazy ServicioListaEspera servicioListaEspera) {
        this.repositorioReserva = repositorioReserva;
        this.repositorioMiembro = repositorioMiembro;
        this.repositorioPersona = repositorioPersona;
        this.repositorioHorario = repositorioHorario;
        this.repositorioClase = repositorioClase;
        this.repositorioGimnasio = repositorioGimnasio;
        this.repositorioListaEspera = repositorioListaEspera;
        this.servicioMembresia = servicioMembresia;
        this.servicioListaEspera = servicioListaEspera;
    }

    @Transactional
    public RespuestaReserva crearReserva(SolicitudCrearReserva solicitud) {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();

        EntidadMiembro miembro = obtenerMiembroActual(gimnasioId);
        validarNoBloqueado(miembro);

        EntidadHorario horario = repositorioHorario.findByIdAndGimnasioId(solicitud.getHorarioId(), gimnasioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Horario no encontrado"));

        validarFechaReserva(solicitud.getFecha(), horario);

        EntidadClase clase = obtenerOCrearClase(gimnasioId, horario, solicitud.getFecha());

        servicioMembresia.validarParaReservar(miembro, clase.getId(), solicitud.getFecha());

        boolean yaReservado = repositorioReserva
                .findByGimnasioIdAndMiembroIdAndClaseIdAndEstadoIn(
                        gimnasioId, miembro.getId(), clase.getId(), ESTADOS_ACTIVOS).isPresent();
        if (yaReservado) {
            throw new RuntimeException("Ya tienes una reserva activa para esta clase");
        }

        int reservasActuales = contarReservasActivasConLock(clase.getId());
        EntidadPersona persona = cargarPersona(miembro);
        String[] nombreCompleto = obtenerNombreApellido(persona, miembro);
        if (reservasActuales >= clase.getCupo()) {
            servicioListaEspera.inscribirDirecto(gimnasioId, clase.getId(), miembro.getId());
            return RespuestaReserva.desdeListaEspera(
                    miembro.getId(), nombreCompleto[0], nombreCompleto[1],
                    horario.getNombreClase(), horario.getDiaSemana(), horario.getHora(),
                    clase.getCupo(), clase.getFecha());
        }

        EntidadReserva reserva = new EntidadReserva();
        reserva.setGimnasioId(gimnasioId);
        reserva.setMiembroId(miembro.getId());
        reserva.setClaseId(clase.getId());
        reserva.setEstado(EstadoReserva.ACTIVA);
        repositorioReserva.save(reserva);

        servicioMembresia.consumirCredito(miembro.getId(), reserva.getId());

        return RespuestaReserva.desdeEntidad(reserva,
                nombreCompleto[0], nombreCompleto[1],
                horario.getNombreClase(), horario.getDiaSemana(), horario.getHora(),
                reservasActuales + 1, horario.getCupo(), clase.getFecha());
    }

    @Transactional
    public void cancelarReserva(UUID reservaId) {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();

        EntidadReserva reserva = repositorioReserva.findById(reservaId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Reserva no encontrada"));

        if (!reserva.getGimnasioId().equals(gimnasioId)) {
            throw new RuntimeException("Reserva no encontrada");
        }

        if (reserva.getEstado() != EstadoReserva.ACTIVA && reserva.getEstado() != EstadoReserva.CONFIRMADA) {
            throw new RuntimeException("La reserva ya fue cancelada");
        }

        EntidadClase clase = repositorioClase.findById(reserva.getClaseId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Clase no encontrada"));
        EntidadHorario horario = repositorioHorario.findById(clase.getHorarioId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Horario no encontrado"));

        EntidadGimnasio gimnasio = repositorioGimnasio.findById(gimnasioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Gimnasio no encontrado"));

        LocalDateTime inicioClase = clase.getFecha().atTime(horario.getHora());
        long horasHastaClase = java.time.Duration.between(LocalDateTime.now(), inicioClase).toHours();

        if (horasHastaClase < gimnasio.getHorasCancelacionSinPenalizacion()) {
            // Cancelación tardía — penaliza, no devuelve crédito
            reserva.setEstado(EstadoReserva.CANCELADA_TARDE);
            repositorioReserva.save(reserva);
            servicioMembresia.penalizarCredito(reserva.getMiembroId(), "Cancelacion tardia de reserva");
            verificarBloqueoPorStrikes(reserva.getMiembroId(), gimnasio);
        } else {
            // Cancelación temprano — devuelve crédito
            reserva.setEstado(EstadoReserva.CANCELADA_TEMPRANO);
            repositorioReserva.save(reserva);
            servicioMembresia.devolverCredito(reserva.getMiembroId(), reserva.getId(), "Cancelacion de reserva");
        }

        servicioListaEspera.procesarCupoLiberado(reserva.getClaseId());
    }

    /**
     * Versión interna de crearReserva para ser llamada desde la lista de espera.
     * Se salta validaciones de cupo.
     */
    @Override
    @Transactional
    public void crearReservaDesdeListaEspera(UUID miembroId, UUID claseId) {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();

        EntidadMiembro miembro = repositorioMiembro.findById(miembroId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Miembro no encontrado"));
        EntidadClase clase = repositorioClase.findById(claseId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Clase no encontrada"));

        servicioMembresia.validarParaReservar(miembro, clase.getId(), clase.getFecha());

        EntidadReserva reserva = new EntidadReserva();
        reserva.setGimnasioId(gimnasioId);
        reserva.setMiembroId(miembro.getId());
        reserva.setClaseId(clase.getId());
        reserva.setEstado(EstadoReserva.ACTIVA);
        repositorioReserva.save(reserva);

        servicioMembresia.consumirCredito(miembro.getId(), reserva.getId());
    }


    @Transactional
    public void confirmarReserva(UUID reservaId) {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();

        EntidadReserva reserva = repositorioReserva.findById(reservaId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Reserva no encontrada"));

        if (!reserva.getGimnasioId().equals(gimnasioId)) {
            throw new RecursoNoEncontradoException("Reserva no encontrada");
        }

        if (reserva.getEstado() != EstadoReserva.ACTIVA) {
            throw new RuntimeException("Solo se pueden confirmar reservas activas");
        }

        reserva.setEstado(EstadoReserva.CONFIRMADA);
        repositorioReserva.save(reserva);
    }

    @Transactional
    public void cancelarReservaAdmin(UUID reservaId) {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();

        EntidadReserva reserva = repositorioReserva.findById(reservaId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Reserva no encontrada"));

        if (!reserva.getGimnasioId().equals(gimnasioId)) {
            throw new RecursoNoEncontradoException("Reserva no encontrada");
        }

        if (reserva.getEstado() == EstadoReserva.CANCELADA_TEMPRANO || reserva.getEstado() == EstadoReserva.CANCELADA_TARDE) {
            throw new RuntimeException("La reserva ya fue cancelada");
        }

        reserva.setEstado(EstadoReserva.CANCELADA_TEMPRANO);
        repositorioReserva.save(reserva);

        servicioMembresia.devolverCredito(reserva.getMiembroId(), reserva.getId(), "Cancelacion admin");
    }

    public List<RespuestaReserva> listarMisReservas() {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();
        EntidadMiembro miembro = obtenerMiembroActual(gimnasioId);
        EntidadPersona persona = cargarPersona(miembro);
        String[] nombreCompleto = obtenerNombreApellido(persona, miembro);

        LocalDate hoy = LocalDate.now();
        LocalDate hasta = hoy.plusDays(14);

        List<EntidadClase> clasesFuturas = repositorioClase.findByGimnasioIdAndFechaBetween(gimnasioId, hoy, hasta);
        List<UUID> claseIds = clasesFuturas.stream().map(EntidadClase::getId).toList();

        List<EntidadReserva> reservas = repositorioReserva
                .findByGimnasioIdAndMiembroIdAndClaseIdIn(gimnasioId, miembro.getId(), claseIds);

        List<RespuestaReserva> respuesta = new ArrayList<>();
        for (EntidadReserva r : reservas) {
            clasesFuturas.stream().filter(c -> c.getId().equals(r.getClaseId())).findFirst().ifPresent(clase -> {
                repositorioHorario.findById(clase.getHorarioId()).ifPresent(horario -> {
                    int reservasActuales = contarReservasActivas(clase.getId());
                    respuesta.add(RespuestaReserva.desdeEntidad(r,
                            nombreCompleto[0], nombreCompleto[1],
                            horario.getNombreClase(), horario.getDiaSemana(), horario.getHora(),
                            reservasActuales, horario.getCupo(), clase.getFecha()));
                });
            });
        }
        return respuesta;
    }


    public List<RespuestaReserva> listarReservasPorClase(UUID claseId) {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();
        EntidadClase clase = repositorioClase.findById(claseId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Clase no encontrada"));
        EntidadHorario horario = repositorioHorario.findById(clase.getHorarioId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Horario no encontrado"));

        List<EntidadReserva> reservas = repositorioReserva
                .findByClaseIdAndEstadoIn(claseId, ESTADOS_ACTIVOS);

        Map<UUID, EntidadMiembro> miembros = cargarMiembrosPorIds(reservas.stream()
                .map(EntidadReserva::getMiembroId).distinct().toList());
        Map<UUID, EntidadPersona> personas = cargarPersonasPorMiembros(miembros.values());
        int total = reservas.size();
        List<RespuestaReserva> respuesta = new ArrayList<>();
        for (EntidadReserva r : reservas) {
            EntidadMiembro m = miembros.get(r.getMiembroId());
            if (m != null) {
                EntidadPersona persona = personas.get(m.getPersonaId());
                String[] nombreCompleto = obtenerNombreApellido(persona, m);
                respuesta.add(RespuestaReserva.desdeEntidad(r,
                        nombreCompleto[0], nombreCompleto[1],
                        horario.getNombreClase(), horario.getDiaSemana(), horario.getHora(),
                        total, horario.getCupo(), clase.getFecha()));
            }
        }
        return respuesta;
    }



    public RespuestaTurnoDia listarDetalleClase(UUID claseId) {
        EntidadClase clase = repositorioClase.findById(claseId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Clase no encontrada"));
        EntidadHorario horario = repositorioHorario.findById(clase.getHorarioId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Horario no encontrado"));

        List<EntidadReserva> reservas = repositorioReserva
                .findByClaseIdAndEstadoIn(claseId, ESTADOS_ACTIVOS);

        RespuestaTurnoDia turno = new RespuestaTurnoDia();
        turno.setClaseId(clase.getId());
        turno.setNombreClase(horario.getNombreClase());
        turno.setDiaSemana(horario.getDiaSemana());
        turno.setHora(horario.getHora());
        turno.setFecha(clase.getFecha());
        turno.setCupo(clase.getCupo());
        turno.setCapacidadListaEspera(clase.getCapacidadListaEspera());
        turno.setHorarioId(horario.getId());

        int confirmadas = 0;
        int pendientes = 0;
        List<RespuestaTurnoDia.DetalleReserva> detalles = new java.util.ArrayList<>();
        Map<UUID, EntidadMiembro> miembros = cargarMiembrosPorIds(reservas.stream()
                .map(EntidadReserva::getMiembroId).distinct().toList());
        Map<UUID, EntidadPersona> personas = cargarPersonasPorMiembros(miembros.values());
        for (EntidadReserva r : reservas) {
            EntidadMiembro m = miembros.get(r.getMiembroId());
            if (m != null) {
                EntidadPersona persona = personas.get(m.getPersonaId());
                String[] nombreCompleto = obtenerNombreApellido(persona, m);
                detalles.add(new RespuestaTurnoDia.DetalleReserva(
                        r.getId(), m.getId(), nombreCompleto[0], nombreCompleto[1], r.getEstado().name()));
            }

            if (r.getEstado() == EstadoReserva.CONFIRMADA) {
                confirmadas++;
            } else {
                pendientes++;
            }
        }
        turno.setReservasConfirmadas(confirmadas);
        turno.setReservasPendientes(pendientes);
        turno.setReservas(detalles);
        
        try {
            EntidadMiembro miembroActual = obtenerMiembroActual(ContextoGimnasio.obtenerGimnasioId());
            boolean tieneReserva = repositorioReserva.findByGimnasioIdAndMiembroIdAndClaseIdAndEstadoIn(miembroActual.getGimnasioId(), miembroActual.getId(), claseId, ESTADOS_ACTIVOS)
                .isPresent();
            boolean enListaEspera = repositorioListaEspera.findByClaseIdAndMiembroIdAndEstado(claseId, miembroActual.getId(), "ACTIVA").isPresent();

            if (tieneReserva) {
                repositorioReserva.findByGimnasioIdAndMiembroIdAndClaseIdAndEstadoIn(miembroActual.getGimnasioId(), miembroActual.getId(), claseId, ESTADOS_ACTIVOS)
                    .ifPresent(reserva -> {
                        turno.setEstadoMiReserva("RESERVADO");
                        turno.setMiReservaId(reserva.getId());
                    });
            } else if (enListaEspera) {
                turno.setEstadoMiReserva("EN_LISTA_ESPERA");
            } else {
                turno.setEstadoMiReserva("NO_INSCRITO");
            }
        } catch (RecursoNoEncontradoException e) {
            turno.setEstadoMiReserva("NO_INSCRITO");
        }

        turno.setEnListaEspera(repositorioListaEspera.countByClaseIdAndEstado(claseId, "ACTIVA"));

        return turno;
    }


    public List<RespuestaTurnoDia> listarTurnosHoy() {
        return listarTurnosPorFecha(LocalDate.now());
    }

    public List<RespuestaTurnoDia> listarTurnosPorFecha(LocalDate fecha) {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();

        List<EntidadClase> clasesDelDia = repositorioClase.findByGimnasioIdAndFechaBetween(gimnasioId, fecha, fecha);
        
        List<RespuestaTurnoDia> turnos = new ArrayList<>();
        for (EntidadClase clase : clasesDelDia) {
            turnos.add(listarDetalleClase(clase.getId()));
        }
        turnos.sort((a,b) -> a.getHora().compareTo(b.getHora()));
        return turnos;
    }


    public List<RespuestaTurnoDia> listarTurnosRango(LocalDate desde, LocalDate hasta) {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();
        List<EntidadClase> clasesEnRango = repositorioClase.findByGimnasioIdAndFechaBetween(gimnasioId, desde, hasta);

        List<RespuestaTurnoDia> turnos = new ArrayList<>();
        for (EntidadClase clase : clasesEnRango) {
            turnos.add(listarDetalleClase(clase.getId()));
        }
        turnos.sort((a,b) -> {
            int cmp = a.getFecha().compareTo(b.getFecha());
            if (cmp == 0) {
                return a.getHora().compareTo(b.getHora());
            }
            return cmp;
        });
        return turnos;
    }



    private EntidadClase obtenerOCrearClase(UUID gimnasioId, EntidadHorario horario, LocalDate fecha) {
        return repositorioClase.findByHorarioIdAndFecha(horario.getId(), fecha)
                .orElseGet(() -> {
                    EntidadClase nuevaClase = new EntidadClase();
                    nuevaClase.setGimnasioId(gimnasioId);
                    nuevaClase.setHorarioId(horario.getId());
                    nuevaClase.setFecha(fecha);
                    nuevaClase.setCupo(horario.getCupo());
                    nuevaClase.setCapacidadListaEspera(horario.getCapacidadListaEspera());
                    nuevaClase.setEstado("PROGRAMADA");
                    return repositorioClase.save(nuevaClase);
                });
    }

    @Override
    public int contarReservasActivas(UUID claseId) {
        return repositorioReserva.findByClaseIdAndEstadoIn(claseId, ESTADOS_ACTIVOS).size();
    }

    private int contarReservasActivasConLock(UUID claseId) {
        return repositorioReserva.findByClaseIdAndEstadoInWithLock(claseId, ESTADOS_ACTIVOS).size();
    }

    private void validarNoBloqueado(EntidadMiembro miembro) {
        if (miembro.getBloqueoHasta() != null && miembro.getBloqueoHasta().isAfter(LocalDateTime.now())) {
            throw new RuntimeException("Estás bloqueado por inasistencias hasta el "
                    + miembro.getBloqueoHasta().toLocalDate()
                    + ". Contacta al box para más información.");
        }
    }

    private void verificarBloqueoPorStrikes(UUID miembroId, EntidadGimnasio gimnasio) {
        LocalDateTime desde = LocalDateTime.now().minusDays(DIAS_VENTANA_STRIKES);
        List<EntidadReserva> reservasRecientes = repositorioReserva.findByGimnasioIdAndMiembroIdAndEstadoIn(
                gimnasio.getId(), miembroId, ESTADOS_STRIKEABLES);

        long strikes = reservasRecientes.stream()
                .filter(r -> {
                    EntidadClase c = repositorioClase.findById(r.getClaseId()).orElse(null);
                    return c != null && c.getFecha() != null
                            && c.getFecha().atStartOfDay().isAfter(desde);
                })
                .count();

        if (strikes >= gimnasio.getUmbralStrikes()) {
            EntidadMiembro miembro = repositorioMiembro.findById(miembroId)
                    .orElseThrow(() -> new RecursoNoEncontradoException("Miembro no encontrado"));
            miembro.setBloqueoHasta(LocalDateTime.now().plusDays(DIAS_BLOQUEO));
            repositorioMiembro.save(miembro);
        }
    }

    private void validarFechaReserva(LocalDate fecha, EntidadHorario horario) {
        LocalDate hoy = LocalDate.now();
        if (fecha.isBefore(hoy)) {
            throw new RuntimeException("No puedes reservar para una fecha pasada");
        }
        String[] dias = {"DOMINGO", "LUNES", "MARTES", "MIERCOLES", "JUEVES", "VIERNES", "SABADO"};
        String diaSemanaFecha = dias[fecha.getDayOfWeek().getValue() % 7];
        if (!diaSemanaFecha.equals(horario.getDiaSemana())) {
            throw new RuntimeException("El horario seleccionado no corresponde al dia de la fecha");
        }
    }

    private EntidadMiembro obtenerMiembroActual(UUID gimnasioId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        UsuarioPrincipal principal = (UsuarioPrincipal) auth.getPrincipal();
        return repositorioMiembro.findByUsuarioIdAndGimnasioId(principal.getId(), gimnasioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Miembro no encontrado"));
    }

    private EntidadPersona cargarPersona(EntidadMiembro miembro) {
        if (miembro.getPersonaId() == null) {
            return null;
        }
        return repositorioPersona.findById(miembro.getPersonaId()).orElse(null);
    }

    private Map<UUID, EntidadPersona> cargarPersonasPorMiembros(java.util.Collection<EntidadMiembro> miembros) {
        List<UUID> personaIds = miembros.stream()
                .map(EntidadMiembro::getPersonaId)
                .filter(id -> id != null)
                .distinct()
                .toList();
        Map<UUID, EntidadPersona> resultado = new java.util.HashMap<>();
        if (!personaIds.isEmpty()) {
            repositorioPersona.findAllById(personaIds).forEach(p -> resultado.put(p.getId(), p));
        }
        return resultado;
    }

    private Map<UUID, EntidadMiembro> cargarMiembrosPorIds(List<UUID> miembroIds) {
        return repositorioMiembro.findAllById(miembroIds).stream()
                .collect(java.util.stream.Collectors.toMap(EntidadMiembro::getId, m -> m));
    }

    private String[] obtenerNombreApellido(EntidadPersona persona, EntidadMiembro miembro) {
        return persona != null
                ? new String[]{persona.getNombre(), persona.getApellidoPaterno()}
                : new String[]{"", ""};
    }
}
