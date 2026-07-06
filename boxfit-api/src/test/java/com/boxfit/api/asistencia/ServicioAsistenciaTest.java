package com.boxfit.api.asistencia;

import com.boxfit.api.clase.EntidadClase;
import com.boxfit.api.clase.RepositorioClase;
import com.boxfit.api.comun.IClockProvider;
import com.boxfit.api.comun.ManejadorGlobalExcepciones;
import com.boxfit.api.gimnasio.ContextoGimnasio;
import com.boxfit.api.horario.EntidadHorario;
import com.boxfit.api.horario.RepositorioHorario;
import com.boxfit.api.membresia.EntidadMembresia;
import com.boxfit.api.miembro.EntidadMiembro;
import com.boxfit.api.miembro.IServicioMiembro;
import com.boxfit.api.reserva.EntidadReserva;
import com.boxfit.api.reserva.EstadoReserva;
import com.boxfit.api.reserva.RepositorioReserva;
import com.boxfit.api.asistencia.dto.SolicitudCheckIn;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ServicioAsistenciaTest {

    private static final UUID GIMNASIO_ID = UUID.randomUUID();
    private static final UUID MIEMBRO_ID = UUID.randomUUID();
    private static final UUID CLASE_ID = UUID.randomUUID();
    private static final UUID HORARIO_ID = UUID.randomUUID();
    private static final UUID RESERVA_ID = UUID.randomUUID();

    @Mock private RepositorioAsistencia repositorioAsistencia;
    @Mock private RepositorioReserva repositorioReserva;
    @Mock private RepositorioClase repositorioClase;
    @Mock private RepositorioHorario repositorioHorario;
    @Mock private IServicioMiembro servicioMiembro;
    @Mock private IClockProvider clockProvider;

    @InjectMocks
    private ServicioAsistencia servicioAsistencia;

    private EntidadMiembro miembro;
    private EntidadClase clase;
    private EntidadHorario horario;
    private EntidadReserva reserva;

    @BeforeEach
    void setUp() {
        ContextoGimnasio.establecerGimnasioId(GIMNASIO_ID);

        miembro = new EntidadMiembro();
        miembro.setId(MIEMBRO_ID);
        miembro.setGimnasioId(GIMNASIO_ID);

        horario = new EntidadHorario();
        horario.setId(HORARIO_ID);
        horario.setHora(LocalTime.of(18, 0));

        clase = new EntidadClase();
        clase.setId(CLASE_ID);
        clase.setHorarioId(HORARIO_ID);
        clase.setFecha(LocalDate.now());

        reserva = new EntidadReserva();
        reserva.setId(RESERVA_ID);
        reserva.setClaseId(CLASE_ID);
        reserva.setMiembroId(MIEMBRO_ID);
        reserva.setGimnasioId(GIMNASIO_ID);
        reserva.setEstado(EstadoReserva.ACTIVA);
    }

    @AfterEach
    void tearDown() {
        ContextoGimnasio.limpiar();
    }

    @Test
    void hacerCheckIn_exitoso_dentroDeVentana() {
        // Given
        SolicitudCheckIn solicitud = new SolicitudCheckIn();
        solicitud.setClaseId(CLASE_ID);

        EntidadMembresia membresia = new EntidadMembresia();
        membresia.setId(UUID.randomUUID());
        
        LocalDateTime tiempoSimulado = clase.getFecha().atTime(horario.getHora()).plusMinutes(5);
        when(clockProvider.now()).thenReturn(tiempoSimulado);

        when(servicioMiembro.obtenerMiembroActual()).thenReturn(miembro);
        when(repositorioClase.findById(CLASE_ID)).thenReturn(Optional.of(clase));
        when(repositorioHorario.findById(HORARIO_ID)).thenReturn(Optional.of(horario));
        when(repositorioReserva.findByGimnasioIdAndMiembroIdAndClaseIdAndEstadoIn(GIMNASIO_ID, MIEMBRO_ID, CLASE_ID, List.of(EstadoReserva.ACTIVA)))
                .thenReturn(Optional.of(reserva));
        when(servicioMiembro.obtenerMembresiaVigenteMiembroActual()).thenReturn(Optional.of(membresia));

        // When
        servicioAsistencia.hacerCheckIn(solicitud, "APP_MIEMBRO");

        // Then
        verify(repositorioReserva).save(argThat(r -> r.getEstado().equals(EstadoReserva.COMPLETADA)));
        verify(repositorioAsistencia).save(argThat(a ->
                a.getClaseId().equals(CLASE_ID) &&
                        a.getMiembroId().equals(MIEMBRO_ID) &&
                        a.getMembresiaId().equals(membresia.getId())
        ));
    }
    
    @Test
    void hacerCheckIn_falla_fueraDeVentana_antes() {
        // Given
        SolicitudCheckIn solicitud = new SolicitudCheckIn();
        solicitud.setClaseId(CLASE_ID);

        LocalDateTime tiempoSimulado = clase.getFecha().atTime(horario.getHora()).minusMinutes(45); // Fuera de ventana (antes)
        when(clockProvider.now()).thenReturn(tiempoSimulado);

        when(servicioMiembro.obtenerMiembroActual()).thenReturn(miembro);
        when(repositorioClase.findById(CLASE_ID)).thenReturn(Optional.of(clase));
        when(repositorioHorario.findById(HORARIO_ID)).thenReturn(Optional.of(horario));

        // When & Then
        Exception exception = assertThrows(RuntimeException.class, () -> {
            servicioAsistencia.hacerCheckIn(solicitud, "APP_MIEMBRO");
        });

        assertTrue(exception.getMessage().contains("Fuera de la ventana de check-in"));
    }

    @Test
    void hacerCheckIn_falla_fueraDeVentana_despues() {
        // Given
        SolicitudCheckIn solicitud = new SolicitudCheckIn();
        solicitud.setClaseId(CLASE_ID);

        LocalDateTime tiempoSimulado = clase.getFecha().atTime(horario.getHora()).plusMinutes(20); // Fuera de ventana (después)
        when(clockProvider.now()).thenReturn(tiempoSimulado);

        when(servicioMiembro.obtenerMiembroActual()).thenReturn(miembro);
        when(repositorioClase.findById(CLASE_ID)).thenReturn(Optional.of(clase));
        when(repositorioHorario.findById(HORARIO_ID)).thenReturn(Optional.of(horario));

        // When & Then
        Exception exception = assertThrows(RuntimeException.class, () -> {
            servicioAsistencia.hacerCheckIn(solicitud, "APP_MIEMBRO");
        });

        assertTrue(exception.getMessage().contains("Fuera de la ventana de check-in"));
    }
    
    @Test
    void hacerCheckIn_falla_sinReservaActiva() {
        // Given
        SolicitudCheckIn solicitud = new SolicitudCheckIn();
        solicitud.setClaseId(CLASE_ID);
        
        LocalDateTime tiempoSimulado = clase.getFecha().atTime(horario.getHora());
        when(clockProvider.now()).thenReturn(tiempoSimulado);
        
        when(servicioMiembro.obtenerMiembroActual()).thenReturn(miembro);
        when(repositorioClase.findById(CLASE_ID)).thenReturn(Optional.of(clase));
        when(repositorioHorario.findById(HORARIO_ID)).thenReturn(Optional.of(horario));
        when(repositorioReserva.findByGimnasioIdAndMiembroIdAndClaseIdAndEstadoIn(any(), any(), any(), any()))
                .thenReturn(Optional.empty());

        // When & Then
        Exception exception = assertThrows(ManejadorGlobalExcepciones.RecursoNoEncontradoException.class, () -> {
            servicioAsistencia.hacerCheckIn(solicitud, "APP_MIEMBRO");
        });

        assertEquals("No tienes una reserva activa para esta clase.", exception.getMessage());
    }

    @Test
    void hacerCheckIn_falla_sinMembresiaVigente() {
        // Given
        SolicitudCheckIn solicitud = new SolicitudCheckIn();
        solicitud.setClaseId(CLASE_ID);

        LocalDateTime tiempoSimulado = clase.getFecha().atTime(horario.getHora());
        when(clockProvider.now()).thenReturn(tiempoSimulado);

        when(servicioMiembro.obtenerMiembroActual()).thenReturn(miembro);
        when(repositorioClase.findById(CLASE_ID)).thenReturn(Optional.of(clase));
        when(repositorioHorario.findById(HORARIO_ID)).thenReturn(Optional.of(horario));
        when(repositorioReserva.findByGimnasioIdAndMiembroIdAndClaseIdAndEstadoIn(any(), any(), any(), any()))
                .thenReturn(Optional.of(reserva));
        when(servicioMiembro.obtenerMembresiaVigenteMiembroActual()).thenReturn(Optional.empty());

        // When & Then
        Exception exception = assertThrows(RuntimeException.class, () -> {
            servicioAsistencia.hacerCheckIn(solicitud, "APP_MIEMBRO");
        });

        assertEquals("No se encontró una membresía activa para registrar la asistencia.", exception.getMessage());
    }
}
