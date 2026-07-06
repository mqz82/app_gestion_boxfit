package com.boxfit.api.pago;

import com.boxfit.api.comun.ManejadorGlobalExcepciones.EstadoInvalidoException;
import com.boxfit.api.gimnasio.ContextoGimnasio;
import com.boxfit.api.membresia.EntidadMembresia;
import com.boxfit.api.membresia.IServicioMembresia;
import com.boxfit.api.miembro.EntidadMiembro;
import com.boxfit.api.miembro.RepositorioMiembro;
import com.boxfit.api.persona.EntidadPersona;
import com.boxfit.api.persona.RepositorioPersona;
import com.boxfit.api.pago.dto.RespuestaPago;
import com.boxfit.api.pago.dto.SolicitudCrearPago;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ServicioPagoTest {

    private static final UUID GIMNASIO_ID = UUID.randomUUID();
    private static final UUID MIEMBRO_ID = UUID.randomUUID();
    private static final UUID PERSONA_ID = UUID.randomUUID();
    private static final UUID PLAN_ID = UUID.randomUUID();

    @Mock
    private RepositorioPago repositorioPago;
    @Mock
    private RepositorioMiembro repositorioMiembro;
    @Mock
    private RepositorioPersona repositorioPersona;
    @Mock
    private IServicioMembresia servicioMembresia;

    @InjectMocks
    private ServicioPago servicioPago;

    @BeforeEach
    void setUp() {
        ContextoGimnasio.establecerGimnasioId(GIMNASIO_ID);
    }

    @AfterEach
    void tearDown() {
        ContextoGimnasio.limpiar();
    }

    @Test
    void crearPago_pendiente_noCreaMembresia() {
        EntidadMiembro miembro = new EntidadMiembro();
        miembro.setId(MIEMBRO_ID);
        miembro.setGimnasioId(GIMNASIO_ID);

        SolicitudCrearPago solicitud = new SolicitudCrearPago();
        solicitud.setMiembroId(MIEMBRO_ID);
        solicitud.setMonto(new BigDecimal("50.00"));
        solicitud.setFecha(LocalDate.now());
        solicitud.setPlanId(PLAN_ID);
        solicitud.setPendiente(true);

        when(repositorioMiembro.findByIdAndGimnasioId(MIEMBRO_ID, GIMNASIO_ID)).thenReturn(Optional.of(miembro));
        when(repositorioPago.save(any(EntidadPago.class))).thenAnswer(inv -> inv.getArgument(0));

        RespuestaPago respuesta = servicioPago.crearPago(solicitud);

        assertEquals("PENDIENTE", respuesta.getEstado());
        verify(servicioMembresia, never()).crearMembresia(any(), any());
    }

    @Test
    void marcarPagado_disparaCreacionMembresia() {
        UUID pagoId = UUID.randomUUID();
        EntidadPago pago = new EntidadPago();
        pago.setId(pagoId);
        pago.setGimnasioId(GIMNASIO_ID);
        pago.setMiembroId(MIEMBRO_ID);
        pago.setPlanId(PLAN_ID);
        pago.setEstado("PENDIENTE");
        pago.setFecha(LocalDate.now());

        EntidadMiembro miembro = new EntidadMiembro();
        miembro.setId(MIEMBRO_ID);
        miembro.setGimnasioId(GIMNASIO_ID);

        when(repositorioPago.findByIdAndGimnasioId(pagoId, GIMNASIO_ID)).thenReturn(Optional.of(pago));
        when(repositorioMiembro.findByIdAndGimnasioId(MIEMBRO_ID, GIMNASIO_ID)).thenReturn(Optional.of(miembro));
        when(repositorioPago.save(any(EntidadPago.class))).thenAnswer(inv -> inv.getArgument(0));
        EntidadMembresia membresia = new EntidadMembresia();
        membresia.setId(UUID.randomUUID());
        when(servicioMembresia.obtenerMembresiaVigente(MIEMBRO_ID)).thenReturn(Optional.of(membresia));

        RespuestaPago respuesta = servicioPago.marcarPagado(pagoId);

        assertEquals("PAGADO", respuesta.getEstado());
        verify(servicioMembresia).crearMembresia(eq(MIEMBRO_ID), any());
    }

    @Test
    void marcarPagado_yaPagado_lanzaEstadoInvalido() {
        UUID pagoId = UUID.randomUUID();
        EntidadPago pago = new EntidadPago();
        pago.setId(pagoId);
        pago.setGimnasioId(GIMNASIO_ID);
        pago.setEstado("PAGADO");

        when(repositorioPago.findByIdAndGimnasioId(pagoId, GIMNASIO_ID)).thenReturn(Optional.of(pago));

        assertThrows(EstadoInvalidoException.class, () -> servicioPago.marcarPagado(pagoId));
    }

    @Test
    void listarMorosos_devuelvePagosPendientes() {
        EntidadPago pagoPendiente = new EntidadPago();
        pagoPendiente.setId(UUID.randomUUID());
        pagoPendiente.setGimnasioId(GIMNASIO_ID);
        pagoPendiente.setMiembroId(MIEMBRO_ID);
        pagoPendiente.setEstado("PENDIENTE");
        pagoPendiente.setMonto(new BigDecimal("50.00"));
        pagoPendiente.setFecha(LocalDate.now());

        EntidadMiembro miembro = new EntidadMiembro();
        miembro.setId(MIEMBRO_ID);
        miembro.setGimnasioId(GIMNASIO_ID);
        miembro.setPersonaId(PERSONA_ID);

        EntidadPersona persona = new EntidadPersona();
        persona.setId(PERSONA_ID);
        persona.setNombre("Juan");
        persona.setApellidoPaterno("Perez");

        when(repositorioPago.findByGimnasioIdAndEstadoIn(GIMNASIO_ID, List.of("PENDIENTE", "VENCIDO", "RECHAZADO")))
                .thenReturn(List.of(pagoPendiente));
        when(repositorioMiembro.findAllById(List.of(MIEMBRO_ID))).thenReturn(List.of(miembro));
        when(repositorioPersona.findAllById(List.of(PERSONA_ID))).thenReturn(List.of(persona));

        var morosos = servicioPago.listarMorosos();

        assertEquals(1, morosos.size());
        assertEquals("Juan", morosos.get(0).getNombre());
        assertEquals("Perez", morosos.get(0).getApellido());
        assertEquals("PENDIENTE", morosos.get(0).getEstadoPago());
    }
}
