package com.boxfit.api.credito;

import com.boxfit.api.membresia.EntidadMembresia;
import com.boxfit.api.plan.EntidadPlan;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ServicioCreditoTest {

    @Mock
    private RepositorioMovimientoCredito repositorioMovimientoCredito;

    @InjectMocks
    private ServicioCredito servicioCredito;

    @Test
    void consumir_incrementaClasesConsumidasYRegistraMovimiento() {
        UUID membresiaId = UUID.randomUUID();
        EntidadMembresia membresia = new EntidadMembresia();
        membresia.setId(membresiaId);
        membresia.setClasesIncluidas(8);
        membresia.setClasesConsumidas(2);

        when(repositorioMovimientoCredito.save(any(EntidadMovimientoCredito.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        servicioCredito.consumir(membresia, UUID.randomUUID());

        assertEquals(3, membresia.getClasesConsumidas());
        verify(repositorioMovimientoCredito).save(any(EntidadMovimientoCredito.class));
    }

    @Test
    void consumir_membresiaIlimitada_noRegistraMovimiento() {
        EntidadMembresia membresia = new EntidadMembresia();
        membresia.setClasesIncluidas(0);

        servicioCredito.consumir(membresia, UUID.randomUUID());

        assertEquals(0, membresia.getClasesConsumidas());
        verify(repositorioMovimientoCredito, never()).save(any());
    }

    @Test
    void devolver_decrementaClasesConsumidas() {
        EntidadMembresia membresia = new EntidadMembresia();
        membresia.setClasesIncluidas(8);
        membresia.setClasesConsumidas(3);

        when(repositorioMovimientoCredito.save(any(EntidadMovimientoCredito.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        servicioCredito.devolver(membresia, UUID.randomUUID(), "Cancelacion");

        assertEquals(2, membresia.getClasesConsumidas());
    }

    @Test
    void devolver_noBajaDeCero() {
        EntidadMembresia membresia = new EntidadMembresia();
        membresia.setClasesIncluidas(8);
        membresia.setClasesConsumidas(0);

        servicioCredito.devolver(membresia, UUID.randomUUID(), "Cancelacion");

        assertEquals(0, membresia.getClasesConsumidas());
    }

    @Test
    void abonar_registraAltaPago() {
        EntidadMembresia membresia = new EntidadMembresia();
        membresia.setClasesIncluidas(8);

        EntidadPlan plan = new EntidadPlan();
        plan.setClasesPorMes(8);
        plan.setEsIlimitado(false);

        when(repositorioMovimientoCredito.save(any(EntidadMovimientoCredito.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        servicioCredito.abonar(membresia, plan, UUID.randomUUID());

        verify(repositorioMovimientoCredito).save(any(EntidadMovimientoCredito.class));
    }

    @Test
    void abonar_planIlimitado_noRegistraMovimiento() {
        EntidadMembresia membresia = new EntidadMembresia();
        membresia.setClasesIncluidas(0);

        EntidadPlan plan = new EntidadPlan();
        plan.setEsIlimitado(true);

        servicioCredito.abonar(membresia, plan, UUID.randomUUID());

        verify(repositorioMovimientoCredito, never()).save(any());
    }

    @Test
    void resetMensual_reiniciaClasesConsumidas() {
        EntidadMembresia membresia = new EntidadMembresia();
        membresia.setClasesIncluidas(8);
        membresia.setClasesConsumidas(5);

        when(repositorioMovimientoCredito.save(any(EntidadMovimientoCredito.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        servicioCredito.resetMensual(membresia);

        assertEquals(0, membresia.getClasesConsumidas());
    }
}
