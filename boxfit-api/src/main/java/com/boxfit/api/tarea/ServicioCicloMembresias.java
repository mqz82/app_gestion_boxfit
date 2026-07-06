package com.boxfit.api.tarea;

import com.boxfit.api.credito.IServicioCredito;
import com.boxfit.api.membresia.EntidadMembresia;
import com.boxfit.api.membresia.RepositorioMembresia;
import com.boxfit.api.plan.EntidadPlan;
import com.boxfit.api.plan.RepositorioPlan;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class ServicioCicloMembresias {

    private static final Logger log = LoggerFactory.getLogger(ServicioCicloMembresias.class);

    private final RepositorioMembresia repositorioMembresia;
    private final RepositorioPlan repositorioPlan;
    private final IServicioCredito servicioCredito;

    public ServicioCicloMembresias(RepositorioMembresia repositorioMembresia,
                                   RepositorioPlan repositorioPlan,
                                   IServicioCredito servicioCredito) {
        this.repositorioMembresia = repositorioMembresia;
        this.repositorioPlan = repositorioPlan;
        this.servicioCredito = servicioCredito;
    }

    @Scheduled(cron = "0 0 1 * * *")
    @Transactional
    public void resetMensualCreditos() {
        log.info("Ejecutando reset mensual de creditos");
        LocalDate hoy = LocalDate.now();
        List<EntidadMembresia> activas = repositorioMembresia.findByGimnasioIdAndEstado(null, "ACTIVA");
        for (EntidadMembresia m : activas) {
            if (m.getPlanId() == null) continue;
            EntidadPlan plan = repositorioPlan.findById(m.getPlanId()).orElse(null);
            if (plan == null) continue;
            if (plan.isEsIlimitado()) continue;
            if (!debeResetear(m, plan, hoy)) continue;
            servicioCredito.resetMensual(m);
            repositorioMembresia.save(m);
            log.info("Reset mensual aplicado a membresia {} (miembro {})", m.getId(), m.getMiembroId());
        }
    }

    private boolean debeResetear(EntidadMembresia m, EntidadPlan plan, LocalDate hoy) {
        String tipo = plan.getTipo();
        if (!"MENSUAL".equals(tipo) && !"SEMANAL".equals(tipo)) return false;
        LocalDate proximoCiclo = m.getFechaInicio().plusDays(plan.getDiasDuracion());
        while (proximoCiclo.isBefore(m.getFechaInicio())) {
            proximoCiclo = proximoCiclo.plusDays(plan.getDiasDuracion());
        }
        return !hoy.isBefore(proximoCiclo);
    }
}
