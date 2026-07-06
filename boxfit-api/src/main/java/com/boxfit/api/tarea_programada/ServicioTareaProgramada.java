package com.boxfit.api.tarea_programada;

import com.boxfit.api.asistencia.EntidadAsistencia;
import com.boxfit.api.asistencia.RepositorioAsistencia;
import com.boxfit.api.clase.EntidadClase;
import com.boxfit.api.clase.RepositorioClase;
import com.boxfit.api.gimnasio.EntidadGimnasio;
import com.boxfit.api.gimnasio.RepositorioGimnasio;
import com.boxfit.api.horario.RepositorioHorario;
import com.boxfit.api.membresia.IServicioMembresia;
import com.boxfit.api.miembro.EntidadMiembro;
import com.boxfit.api.miembro.RepositorioMiembro;
import com.boxfit.api.reserva.EntidadReserva;
import com.boxfit.api.reserva.EstadoReserva;
import com.boxfit.api.reserva.RepositorioReserva;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

@Service
public class ServicioTareaProgramada {

    private static final Logger logger = LoggerFactory.getLogger(ServicioTareaProgramada.class);
    private static final List<EstadoReserva> ESTADOS_CONCILIABLES = List.of(EstadoReserva.ACTIVA, EstadoReserva.CONFIRMADA);
    private static final List<EstadoReserva> ESTADOS_STRIKEABLES = List.of(EstadoReserva.NO_ASISTIO, EstadoReserva.CANCELADA_TARDE);
    private static final int DIAS_VENTANA_STRIKES = 30;
    private static final int DIAS_BLOQUEO = 7;

    private final RepositorioClase repositorioClase;
    private final RepositorioHorario repositorioHorario;
    private final RepositorioReserva repositorioReserva;
    private final RepositorioAsistencia repositorioAsistencia;
    private final RepositorioMiembro repositorioMiembro;
    private final RepositorioGimnasio repositorioGimnasio;
    private final IServicioMembresia servicioMembresia;

    public ServicioTareaProgramada(RepositorioClase repositorioClase,
                                   RepositorioHorario repositorioHorario,
                                   RepositorioReserva repositorioReserva,
                                   RepositorioAsistencia repositorioAsistencia,
                                   RepositorioMiembro repositorioMiembro,
                                   RepositorioGimnasio repositorioGimnasio,
                                   IServicioMembresia servicioMembresia) {
        this.repositorioClase = repositorioClase;
        this.repositorioHorario = repositorioHorario;
        this.repositorioReserva = repositorioReserva;
        this.repositorioAsistencia = repositorioAsistencia;
        this.repositorioMiembro = repositorioMiembro;
        this.repositorioGimnasio = repositorioGimnasio;
        this.servicioMembresia = servicioMembresia;
    }

    @Scheduled(fixedRate = 900000) // Cada 15 minutos
    @Transactional
    public void marcarAusentes() {
        logger.info("Ejecutando tarea programada: marcarAusentes");

        LocalDateTime cutoff = LocalDateTime.now().minusHours(2);

        List<EntidadClase> clasesPasadas = repositorioClase.findAllByEstado("PROGRAMADA").stream()
                .filter(clase -> {
                    var horario = repositorioHorario.findById(clase.getHorarioId()).orElse(null);
                    if (horario == null) return false;
                    return clase.getFecha().atTime(horario.getHora()).isBefore(cutoff);
                }).toList();

        if (clasesPasadas.isEmpty()) {
            logger.info("No hay clases pasadas para procesar.");
            return;
        }

        logger.info("Procesando {} clases pasadas.", clasesPasadas.size());

        for (EntidadClase clase : clasesPasadas) {
            procesarClasePasada(clase);

            clase.setEstado("COMPLETADA");
            repositorioClase.save(clase);
        }
        logger.info("Tarea marcarAusentes finalizada.");
    }

    @Scheduled(cron = "0 0 2 * * *") // Cada día a las 2 AM
    @Transactional
    public void conciliacionNocturna() {
        logger.info("Ejecutando conciliación nocturna");

        LocalDate ayer = LocalDate.now().minusDays(1);

        List<EntidadClase> clasesDeAyer = repositorioClase.findAllByEstado("PROGRAMADA").stream()
                .filter(clase -> clase.getFecha().equals(ayer))
                .toList();

        if (clasesDeAyer.isEmpty()) {
            logger.info("No hay clases de ayer para conciliar.");
            return;
        }

        logger.info("Conciliando {} clases de ayer.", clasesDeAyer.size());

        for (EntidadClase clase : clasesDeAyer) {
            List<EntidadReserva> reservasSinAsistir = repositorioReserva
                    .findByClaseIdAndEstadoIn(clase.getId(), ESTADOS_CONCILIABLES);

            if (reservasSinAsistir.isEmpty()) continue;

            boolean yaHayAsistencia = repositorioAsistencia
                    .findByGimnasioIdAndClaseIdAndFechaCheckinBetween(
                            clase.getGimnasioId(), clase.getId(),
                            ayer.atStartOfDay(), ayer.atTime(LocalTime.MAX))
                    .stream()
                    .anyMatch(a -> reservasSinAsistir.stream()
                            .anyMatch(r -> r.getMiembroId().equals(a.getMiembroId())));

            for (EntidadReserva reserva : reservasSinAsistir) {
                boolean tieneAsistencia = repositorioAsistencia
                        .findByGimnasioIdAndClaseIdAndFechaCheckinBetween(
                                clase.getGimnasioId(), clase.getId(),
                                ayer.atStartOfDay(), ayer.atTime(LocalTime.MAX))
                        .stream()
                        .anyMatch(a -> a.getMiembroId().equals(reserva.getMiembroId()));

                if (!tieneAsistencia) {
                    reserva.setEstado(EstadoReserva.NO_ASISTIO);
                    repositorioReserva.save(reserva);

                    EntidadAsistencia asistencia = new EntidadAsistencia();
                    asistencia.setGimnasioId(clase.getGimnasioId());
                    asistencia.setClaseId(clase.getId());
                    asistencia.setMiembroId(reserva.getMiembroId());
                    asistencia.setReservaId(reserva.getId());
                    asistencia.setFechaCheckin(ayer.atTime(23, 59));
                    asistencia.setEstado("NO_ASISTIO");
                    asistencia.setOrigen("APP_MIEMBRO");
                    repositorioAsistencia.save(asistencia);

                    servicioMembresia.penalizarCredito(reserva.getMiembroId(),
                            "No asistio a clase del " + ayer);

                    verificarBloqueoPorStrikes(reserva.getMiembroId(), clase.getGimnasioId());
                }
            }
        }
        logger.info("Conciliación nocturna finalizada.");
    }

    private void procesarClasePasada(EntidadClase clase) {
        List<EntidadReserva> reservasActivas = repositorioReserva
                .findAllByClaseIdAndEstado(clase.getId(), EstadoReserva.ACTIVA);

        if (!reservasActivas.isEmpty()) {
            logger.info("Marcando {} reservas como AUSENTE para la clase {}",
                    reservasActivas.size(), clase.getId());
            for (EntidadReserva reserva : reservasActivas) {
                reserva.setEstado(EstadoReserva.NO_ASISTIO);
            }
            repositorioReserva.saveAll(reservasActivas);
        }
    }

    private void verificarBloqueoPorStrikes(UUID miembroId, UUID gimnasioId) {
        EntidadGimnasio gimnasio = repositorioGimnasio.findById(gimnasioId).orElse(null);
        if (gimnasio == null) return;

        LocalDateTime desde = LocalDateTime.now().minusDays(DIAS_VENTANA_STRIKES);
        List<EntidadReserva> reservasRecientes = repositorioReserva
                .findByGimnasioIdAndMiembroIdAndEstadoIn(gimnasioId, miembroId, ESTADOS_STRIKEABLES);

        long strikes = reservasRecientes.stream()
                .filter(r -> {
                    EntidadClase c = repositorioClase.findById(r.getClaseId()).orElse(null);
                    return c != null && c.getFecha() != null
                            && c.getFecha().atStartOfDay().isAfter(desde);
                })
                .count();

        if (strikes >= gimnasio.getUmbralStrikes()) {
            EntidadMiembro miembro = repositorioMiembro.findById(miembroId).orElse(null);
            if (miembro != null) {
                miembro.setBloqueoHasta(LocalDateTime.now().plusDays(DIAS_BLOQUEO));
                repositorioMiembro.save(miembro);
                logger.info("Miembro {} bloqueado por {} días por alcanzar {} strikes",
                        miembroId, DIAS_BLOQUEO, strikes);
            }
        }
    }
}
