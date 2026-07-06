package com.boxfit.api.membresia;

import com.boxfit.api.comun.ManejadorGlobalExcepciones.EstadoInvalidoException;
import com.boxfit.api.comun.ManejadorGlobalExcepciones.RecursoNoEncontradoException;
import com.boxfit.api.credito.IServicioCredito;
import com.boxfit.api.gimnasio.ContextoGimnasio;
import com.boxfit.api.miembro.EntidadMiembro;
import com.boxfit.api.miembro.RepositorioMiembro;
import com.boxfit.api.membresia.dto.RespuestaMembresia;
import com.boxfit.api.membresia.dto.SolicitudCongelarMembresia;
import com.boxfit.api.membresia.dto.SolicitudCrearMembresia;
import com.boxfit.api.pago.EntidadPago;
import com.boxfit.api.pago.RepositorioPago;
import com.boxfit.api.plan.EntidadPlan;
import com.boxfit.api.plan.RepositorioPlan;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ServicioMembresiaTest {

    private static final UUID GIMNASIO_ID = UUID.randomUUID();
    private static final UUID MIEMBRO_ID = UUID.randomUUID();
    private static final UUID PLAN_ID = UUID.randomUUID();

    @Mock
    private RepositorioMembresia repositorioMembresia;
    @Mock
    private RepositorioMiembro repositorioMiembro;
    @Mock
    private RepositorioPlan repositorioPlan;
    @Mock
    private RepositorioPago repositorioPago;
    @Mock
    private IServicioCredito servicioCredito;

    @InjectMocks
    private ServicioMembresia servicioMembresia;

    @BeforeEach
    void setUp() {
        ContextoGimnasio.establecerGimnasioId(GIMNASIO_ID);
    }

    @AfterEach
    void tearDown() {
        ContextoGimnasio.limpiar();
    }

    @Test
    void crearMembresia_calculaFechaFinYSincronizaCache() {
        EntidadMiembro miembro = new EntidadMiembro();
        miembro.setId(MIEMBRO_ID);
        miembro.setGimnasioId(GIMNASIO_ID);

        EntidadPlan plan = new EntidadPlan();
        plan.setId(PLAN_ID);
        plan.setDiasDuracion(30);
        plan.setClasesPorMes(8);
        plan.setTipo("PACK_CLASES");
        plan.setEsIlimitado(false);

        SolicitudCrearMembresia solicitud = new SolicitudCrearMembresia();
        solicitud.setPlanId(PLAN_ID);
        solicitud.setFechaInicio(LocalDate.now());

        when(repositorioMiembro.findByIdAndGimnasioId(MIEMBRO_ID, GIMNASIO_ID)).thenReturn(Optional.of(miembro));
        when(repositorioPlan.findByIdAndGimnasioId(PLAN_ID, GIMNASIO_ID)).thenReturn(Optional.of(plan));
        when(repositorioMembresia.save(any(EntidadMembresia.class))).thenAnswer(inv -> inv.getArgument(0));
        when(repositorioMiembro.save(any(EntidadMiembro.class))).thenAnswer(inv -> inv.getArgument(0));

        RespuestaMembresia respuesta = servicioMembresia.crearMembresia(MIEMBRO_ID, solicitud);

        assertEquals("ACTIVA", respuesta.getEstado());
        assertEquals(LocalDate.now().plusDays(30), respuesta.getFechaFin());
        assertEquals(8, respuesta.getClasesIncluidas());
        assertEquals(PLAN_ID, miembro.getPlanId());
        assertEquals(LocalDate.now(), miembro.getFechaActivacionMembresia());
        assertEquals(0, miembro.getClasesConsumidasEsteMes());
        verify(repositorioMiembro).save(miembro);
    }

    @Test
    void congelar_extiendeFechaFinYPausa() {
        UUID membresiaId = UUID.randomUUID();
        EntidadMembresia membresia = new EntidadMembresia();
        membresia.setId(membresiaId);
        membresia.setGimnasioId(GIMNASIO_ID);
        membresia.setMiembroId(MIEMBRO_ID);
        membresia.setPlanId(PLAN_ID);
        membresia.setEstado("ACTIVA");
        membresia.setFechaInicio(LocalDate.now());
        membresia.setFechaFin(LocalDate.now().plusDays(20));

        EntidadPlan plan = new EntidadPlan();
        plan.setId(PLAN_ID);

        SolicitudCongelarMembresia solicitud = new SolicitudCongelarMembresia();
        solicitud.setDesde(LocalDate.now().plusDays(5));
        solicitud.setHasta(LocalDate.now().plusDays(10));

        when(repositorioMembresia.findByIdAndGimnasioId(membresiaId, GIMNASIO_ID)).thenReturn(Optional.of(membresia));
        when(repositorioPlan.findByIdAndGimnasioId(PLAN_ID, GIMNASIO_ID)).thenReturn(Optional.of(plan));
        when(repositorioMembresia.save(any(EntidadMembresia.class))).thenAnswer(inv -> inv.getArgument(0));

        RespuestaMembresia respuesta = servicioMembresia.congelar(membresiaId, solicitud);

        assertEquals("CONGELADA", respuesta.getEstado());
        assertEquals(LocalDate.now().plusDays(25), respuesta.getFechaFin());
    }

    @Test
    void congelar_soloMembresiasActivas_lanzaEstadoInvalido() {
        UUID membresiaId = UUID.randomUUID();
        EntidadMembresia membresia = new EntidadMembresia();
        membresia.setId(membresiaId);
        membresia.setGimnasioId(GIMNASIO_ID);
        membresia.setEstado("VENCIDA");

        when(repositorioMembresia.findByIdAndGimnasioId(membresiaId, GIMNASIO_ID)).thenReturn(Optional.of(membresia));

        SolicitudCongelarMembresia solicitud = new SolicitudCongelarMembresia();
        solicitud.setDesde(LocalDate.now());
        solicitud.setHasta(LocalDate.now().plusDays(5));

        assertThrows(EstadoInvalidoException.class, () -> servicioMembresia.congelar(membresiaId, solicitud));
    }

    @Test
    void validarParaReservar_membresiaVencida_lanza() {
        EntidadMiembro miembro = new EntidadMiembro();
        miembro.setId(MIEMBRO_ID);

        EntidadMembresia membresia = new EntidadMembresia();
        membresia.setMiembroId(MIEMBRO_ID);
        membresia.setPlanId(PLAN_ID);
        membresia.setEstado("ACTIVA");
        membresia.setFechaFin(LocalDate.now().minusDays(1));

        when(repositorioMembresia.findFirstByMiembroIdAndEstadoOrderByFechaInicioDesc(MIEMBRO_ID, "ACTIVA"))
                .thenReturn(Optional.of(membresia));

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> servicioMembresia.validarParaReservar(miembro, UUID.randomUUID(), LocalDate.now()));
        assertTrue(ex.getMessage().contains("vencida"));
    }

    @Test
    void validarParaReservar_pagoRechazado_lanza() {
        UUID pagoId = UUID.randomUUID();
        UUID horarioId = UUID.randomUUID();
        EntidadMiembro miembro = new EntidadMiembro();
        miembro.setId(MIEMBRO_ID);

        com.boxfit.api.horario.EntidadHorario horario = new com.boxfit.api.horario.EntidadHorario();
        horario.setId(horarioId);

        EntidadPlan plan = new EntidadPlan();
        plan.setId(PLAN_ID);
        plan.setEsIlimitado(true);
        plan.setHorarios(java.util.List.of(horario));

        EntidadMembresia membresia = new EntidadMembresia();
        membresia.setMiembroId(MIEMBRO_ID);
        membresia.setPlanId(PLAN_ID);
        membresia.setGimnasioId(GIMNASIO_ID);
        membresia.setEstado("ACTIVA");
        membresia.setFechaFin(LocalDate.now().plusDays(30));
        membresia.setPagoId(pagoId);

        EntidadPago pago = new EntidadPago();
        pago.setId(pagoId);
        pago.setEstado("RECHAZADO");

        when(repositorioMembresia.findFirstByMiembroIdAndEstadoOrderByFechaInicioDesc(MIEMBRO_ID, "ACTIVA"))
                .thenReturn(Optional.of(membresia));
        when(repositorioPlan.findByIdAndGimnasioId(PLAN_ID, GIMNASIO_ID)).thenReturn(Optional.of(plan));
        when(repositorioPago.findByIdAndGimnasioId(pagoId, GIMNASIO_ID)).thenReturn(Optional.of(pago));

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> servicioMembresia.validarParaReservar(miembro, horarioId, null));
        assertTrue(ex.getMessage().contains("Pago pendiente"));
    }
}
