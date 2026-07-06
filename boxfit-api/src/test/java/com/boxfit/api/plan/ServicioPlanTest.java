package com.boxfit.api.plan;

import com.boxfit.api.comun.ManejadorGlobalExcepciones.RecursoNoEncontradoException;
import com.boxfit.api.gimnasio.ContextoGimnasio;
import com.boxfit.api.horario.EntidadHorario;
import com.boxfit.api.horario.RepositorioHorario;
import com.boxfit.api.plan.dto.RespuestaPlan;
import com.boxfit.api.plan.dto.SolicitudCrearPlan;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ServicioPlanTest {

    private static final UUID GIMNASIO_ID = UUID.randomUUID();
    private static final UUID HORARIO_PROPIO_ID = UUID.randomUUID();
    private static final UUID HORARIO_AJENO_ID = UUID.randomUUID();

    @Mock
    private RepositorioPlan repositorioPlan;
    @Mock
    private RepositorioHorario repositorioHorario;

    @InjectMocks
    private ServicioPlan servicioPlan;

    @BeforeEach
    void setUp() {
        ContextoGimnasio.establecerGimnasioId(GIMNASIO_ID);
    }

    @AfterEach
    void tearDown() {
        ContextoGimnasio.limpiar();
    }

    @Test
    void crearPlan_conHorariosIds_filtraHorariosPorGimnasio() {
        SolicitudCrearPlan solicitud = new SolicitudCrearPlan();
        solicitud.setNombre("CrossFit Ilimitado");
        solicitud.setPrecio(new BigDecimal("50.00"));
        solicitud.setClasesPorMes(20);
        solicitud.setDiasDuracion(30);
        solicitud.setHorariosIds(List.of(HORARIO_PROPIO_ID, HORARIO_AJENO_ID));

        EntidadHorario horarioPropio = new EntidadHorario();
        horarioPropio.setId(HORARIO_PROPIO_ID);
        horarioPropio.setGimnasioId(GIMNASIO_ID);
        horarioPropio.setDiaSemana("LUNES");
        horarioPropio.setHora(LocalTime.of(6, 0));
        horarioPropio.setNombreClase("CrossFit 6AM");

        when(repositorioHorario.findAllByIdInAndGimnasioId(List.of(HORARIO_PROPIO_ID, HORARIO_AJENO_ID), GIMNASIO_ID))
                .thenReturn(List.of(horarioPropio));
        when(repositorioPlan.save(any(EntidadPlan.class))).thenAnswer(inv -> inv.getArgument(0));

        RespuestaPlan respuesta = servicioPlan.crearPlan(solicitud);

        verify(repositorioHorario).findAllByIdInAndGimnasioId(List.of(HORARIO_PROPIO_ID, HORARIO_AJENO_ID), GIMNASIO_ID);
        verify(repositorioHorario, never()).findAllById(any());
        assertEquals(1, respuesta.getHorarios().size());
        assertEquals(HORARIO_PROPIO_ID, respuesta.getHorarios().get(0).getId());
    }

    @Test
    void actualizarPlan_conHorariosIds_filtraHorariosPorGimnasio() {
        UUID planId = UUID.randomUUID();
        EntidadPlan planExistente = new EntidadPlan();
        planExistente.setId(planId);
        planExistente.setGimnasioId(GIMNASIO_ID);

        SolicitudCrearPlan solicitud = new SolicitudCrearPlan();
        solicitud.setNombre("Pack 8 clases");
        solicitud.setPrecio(new BigDecimal("40.00"));
        solicitud.setClasesPorMes(8);
        solicitud.setDiasDuracion(30);
        solicitud.setHorariosIds(List.of(HORARIO_PROPIO_ID));

        EntidadHorario horarioPropio = new EntidadHorario();
        horarioPropio.setId(HORARIO_PROPIO_ID);
        horarioPropio.setGimnasioId(GIMNASIO_ID);

        when(repositorioPlan.findByIdAndGimnasioId(planId, GIMNASIO_ID))
                .thenReturn(java.util.Optional.of(planExistente));
        when(repositorioHorario.findAllByIdInAndGimnasioId(List.of(HORARIO_PROPIO_ID), GIMNASIO_ID))
                .thenReturn(List.of(horarioPropio));
        when(repositorioPlan.save(any(EntidadPlan.class))).thenAnswer(inv -> inv.getArgument(0));

        servicioPlan.actualizarPlan(planId, solicitud);

        verify(repositorioHorario).findAllByIdInAndGimnasioId(List.of(HORARIO_PROPIO_ID), GIMNASIO_ID);
        verify(repositorioHorario, never()).findAllById(any());
    }

    @Test
    void crearPlan_ilimitado_seteaEsIlimitado() {
        SolicitudCrearPlan solicitud = new SolicitudCrearPlan();
        solicitud.setNombre("Ilimitado");
        solicitud.setPrecio(new BigDecimal("80.00"));
        solicitud.setClasesPorMes(30);
        solicitud.setDiasDuracion(30);
        solicitud.setTipo("ILIMITADO");

        when(repositorioPlan.save(any(EntidadPlan.class))).thenAnswer(inv -> inv.getArgument(0));

        RespuestaPlan respuesta = servicioPlan.crearPlan(solicitud);

        assertEquals("ILIMITADO", respuesta.getTipo());
        assertTrue(respuesta.isEsIlimitado());
    }

    @Test
    void crearPlan_packClases_sinClasesPorMes_lanza() {
        SolicitudCrearPlan solicitud = new SolicitudCrearPlan();
        solicitud.setNombre("Pack 0 clases");
        solicitud.setPrecio(new BigDecimal("40.00"));
        solicitud.setClasesPorMes(0);
        solicitud.setDiasDuracion(30);
        solicitud.setTipo("PACK_CLASES");

        assertThrows(RecursoNoEncontradoException.class, () -> servicioPlan.crearPlan(solicitud));
    }

    @Test
    void crearPlan_prueba_seteaEsTrial() {
        SolicitudCrearPlan solicitud = new SolicitudCrearPlan();
        solicitud.setNombre("Trial");
        solicitud.setPrecio(new BigDecimal("0.00"));
        solicitud.setClasesPorMes(1);
        solicitud.setDiasDuracion(7);
        solicitud.setTipo("PRUEBA");

        when(repositorioPlan.save(any(EntidadPlan.class))).thenAnswer(inv -> inv.getArgument(0));

        RespuestaPlan respuesta = servicioPlan.crearPlan(solicitud);

        assertEquals("PRUEBA", respuesta.getTipo());
        assertTrue(respuesta.isEsTrial());
    }
}
