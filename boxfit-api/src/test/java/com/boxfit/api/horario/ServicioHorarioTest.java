package com.boxfit.api.horario;

import com.boxfit.api.gimnasio.ContextoGimnasio;
import com.boxfit.api.horario.dto.RespuestaHorario;
import com.boxfit.api.horario.dto.SolicitudCrearHorario;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ServicioHorarioTest {

    private static final UUID GIMNASIO_ID = UUID.randomUUID();

    @Mock
    private RepositorioHorario repositorioHorario;

    @InjectMocks
    private ServicioHorario servicioHorario;

    @BeforeEach
    void setUp() {
        ContextoGimnasio.establecerGimnasioId(GIMNASIO_ID);
    }

    @AfterEach
    void tearDown() {
        ContextoGimnasio.limpiar();
    }

    @Test
    void crearHorario_conCupoEnDto_persisteCupoIndicado() {
        SolicitudCrearHorario solicitud = new SolicitudCrearHorario();
        solicitud.setDiaSemana("LUNES");
        solicitud.setHora(LocalTime.of(7, 0));
        solicitud.setNombreClase("CrossFit 7AM");
        solicitud.setCupo(20);

        when(repositorioHorario.save(any(EntidadHorario.class))).thenAnswer(inv -> inv.getArgument(0));

        RespuestaHorario respuesta = servicioHorario.crearHorario(solicitud);

        assertEquals(20, respuesta.getCupo());
    }

    @Test
    void crearHorario_sinCupoEnDto_usaDefault15() {
        SolicitudCrearHorario solicitud = new SolicitudCrearHorario();
        solicitud.setDiaSemana("MARTES");
        solicitud.setHora(LocalTime.of(18, 0));
        solicitud.setNombreClase("CrossFit 18PM");

        when(repositorioHorario.save(any(EntidadHorario.class))).thenAnswer(inv -> inv.getArgument(0));

        RespuestaHorario respuesta = servicioHorario.crearHorario(solicitud);

        assertEquals(15, respuesta.getCupo());
    }

    @Test
    void actualizarHorario_conCupoEnDto_actualizaCupo() {
        UUID horarioId = UUID.randomUUID();
        EntidadHorario existente = new EntidadHorario();
        existente.setId(horarioId);
        existente.setGimnasioId(GIMNASIO_ID);
        existente.setCupo(15);

        SolicitudCrearHorario solicitud = new SolicitudCrearHorario();
        solicitud.setDiaSemana("LUNES");
        solicitud.setHora(LocalTime.of(7, 0));
        solicitud.setNombreClase("CrossFit 7AM");
        solicitud.setCupo(25);

        when(repositorioHorario.findByIdAndGimnasioId(horarioId, GIMNASIO_ID))
                .thenReturn(java.util.Optional.of(existente));
        when(repositorioHorario.save(any(EntidadHorario.class))).thenAnswer(inv -> inv.getArgument(0));

        RespuestaHorario respuesta = servicioHorario.actualizarHorario(horarioId, solicitud);

        assertEquals(25, respuesta.getCupo());
    }
}
