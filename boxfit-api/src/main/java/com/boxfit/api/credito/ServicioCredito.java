package com.boxfit.api.credito;

import com.boxfit.api.membresia.EntidadMembresia;
import com.boxfit.api.plan.EntidadPlan;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class ServicioCredito implements IServicioCredito {

    private final RepositorioMovimientoCredito repositorioMovimientoCredito;

    public ServicioCredito(RepositorioMovimientoCredito repositorioMovimientoCredito) {
        this.repositorioMovimientoCredito = repositorioMovimientoCredito;
    }

    @Transactional
    public void abonar(EntidadMembresia membresia, EntidadPlan plan, UUID pagoId) {
        if (plan.isEsIlimitado()) return;
        EntidadMovimientoCredito mov = nuevoMovimiento(membresia, "ALTA_PAGO", plan.getClasesPorMes(), pagoId);
        repositorioMovimientoCredito.save(mov);
    }

    @Transactional
    public void consumir(EntidadMembresia membresia, UUID reservaId) {
        if (membresia.isIlimitada()) return;
        EntidadMovimientoCredito mov = nuevoMovimiento(membresia, "CONSUMO_RESERVA", -1, reservaId);
        repositorioMovimientoCredito.save(mov);
        membresia.setClasesConsumidas(membresia.getClasesConsumidas() + 1);
    }

    @Transactional
    public void devolver(EntidadMembresia membresia, UUID reservaId, String motivo) {
        if (membresia.isIlimitada()) return;
        if (membresia.getClasesConsumidas() <= 0) return;
        EntidadMovimientoCredito mov = nuevoMovimiento(membresia, "DEVOLUCION_CANCEL", 1, reservaId);
        mov.setDescripcion(motivo);
        repositorioMovimientoCredito.save(mov);
        membresia.setClasesConsumidas(Math.max(0, membresia.getClasesConsumidas() - 1));
    }

    @Transactional
    public void penalizar(EntidadMembresia membresia, String motivo) {
        if (membresia.isIlimitada()) return;
        EntidadMovimientoCredito mov = nuevoMovimiento(membresia, "PENALIZACION_NOSHOW", -1, null);
        mov.setDescripcion(motivo);
        repositorioMovimientoCredito.save(mov);
        membresia.setClasesConsumidas(membresia.getClasesConsumidas() + 1);
    }

    @Transactional
    public void resetMensual(EntidadMembresia membresia) {
        if (membresia.isIlimitada()) return;
        EntidadMovimientoCredito mov = nuevoMovimiento(membresia, "RESET_MENSUAL", 0, null);
        mov.setDescripcion("Reset mensual automatico");
        repositorioMovimientoCredito.save(mov);
        membresia.setClasesConsumidas(0);
    }

    public List<EntidadMovimientoCredito> listarMovimientos(UUID membresiaId) {
        return repositorioMovimientoCredito.findByMembresiaIdOrderByFechaDesc(membresiaId);
    }

    private EntidadMovimientoCredito nuevoMovimiento(EntidadMembresia membresia, String tipo, int cantidad, UUID referenciaId) {
        EntidadMovimientoCredito mov = new EntidadMovimientoCredito();
        mov.setGimnasioId(membresia.getGimnasioId());
        mov.setMembresiaId(membresia.getId());
        mov.setMiembroId(membresia.getMiembroId());
        mov.setTipoMovimiento(tipo);
        mov.setCantidad(cantidad);
        mov.setReferenciaId(referenciaId);
        mov.setFecha(LocalDateTime.now());
        return mov;
    }
}
