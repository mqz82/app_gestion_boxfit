package com.boxfit.api.superadmin;

import com.boxfit.api.gimnasio.EntidadGimnasio;
import com.boxfit.api.gimnasio.RepositorioGimnasio;
import com.boxfit.api.licencia.ServicioLicenciaSaaS;
import com.boxfit.api.miembro.RepositorioMiembro;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class ServicioSuperAdmin {

    private final RepositorioGimnasio repositorioGimnasio;
    private final RepositorioMiembro repositorioMiembro;
    private final ServicioLicenciaSaaS servicioLicenciaSaaS;

    public ServicioSuperAdmin(RepositorioGimnasio repositorioGimnasio,
                              RepositorioMiembro repositorioMiembro,
                              ServicioLicenciaSaaS servicioLicenciaSaaS) {
        this.repositorioGimnasio = repositorioGimnasio;
        this.repositorioMiembro = repositorioMiembro;
        this.servicioLicenciaSaaS = servicioLicenciaSaaS;
    }

    public Map<String, Object> obtenerDashboard() {
        List<EntidadGimnasio> gimnasios = repositorioGimnasio.findByActivoTrue();
        Map<String, Object> dashboard = new LinkedHashMap<>();

        dashboard.put("totalGimnasios", gimnasios.size());
        dashboard.put("gimnasiosActivos", gimnasios.stream().filter(EntidadGimnasio::isActivo).count());
        dashboard.put("boxesSuspendidos", gimnasios.stream().filter(EntidadGimnasio::isSuspendido).count());
        dashboard.put("boxesEnTrial", gimnasios.stream().filter(servicioLicenciaSaaS::esTrialActivo).count());
        dashboard.put("boxesConPagoVencido", gimnasios.stream().filter(g -> servicioLicenciaSaaS.esMoroso(g.getId())).count());

        int totalMiembros = 0;
        int miembrosActivos = 0;
        List<Map<String, Object>> listaGimnasios = new ArrayList<>();

        for (EntidadGimnasio g : gimnasios) {
            int miembrosGym = repositorioMiembro.findByGimnasioIdAndActivoTrue(g.getId()).size();
            totalMiembros += miembrosGym;
            miembrosActivos += miembrosGym;

            Map<String, Object> gymData = new LinkedHashMap<>();
            gymData.put("id", g.getId().toString());
            gymData.put("nombre", g.getNombre());
            gymData.put("planSaaSId", g.getPlanSaaS() != null ? g.getPlanSaaS().getId().toString() : null);
            gymData.put("planCodigo", g.getPlanSaaS() != null ? g.getPlanSaaS().getCodigo() : g.getPlan());
            gymData.put("planNombre", g.getPlanSaaS() != null ? g.getPlanSaaS().getNombre() : null);
            gymData.put("miembrosActivos", miembrosGym);
            gymData.put("trialActivo", servicioLicenciaSaaS.esTrialActivo(g));
            gymData.put("pagoVigente", servicioLicenciaSaaS.esPagoVigente(g.getId()));
            gymData.put("moroso", servicioLicenciaSaaS.esMoroso(g.getId()));
            gymData.put("suspendido", g.isSuspendido());
            gymData.put("fechaTrialExpiracion", g.getFechaTrialExpiracion());
            gymData.put("limiteMiembros", g.getLimiteMiembros());
            listaGimnasios.add(gymData);
        }

        dashboard.put("totalMiembros", totalMiembros);
        dashboard.put("miembrosActivos", miembrosActivos);

        dashboard.put("mrrTotal", servicioLicenciaSaaS.calcularMRR());
        dashboard.put("mrrPorPlan", servicioLicenciaSaaS.calcularMRRPorPlan());
        dashboard.put("arr", servicioLicenciaSaaS.calcularARR());
        dashboard.put("conversionTrialPago", servicioLicenciaSaaS.calcularConversionTrialPago());
        dashboard.put("ingresosAcumulados", servicioLicenciaSaaS.calcularIngresosAcumulados());
        dashboard.put("boxesCreadosPorMes", servicioLicenciaSaaS.boxesCreadosPorMes());

        dashboard.put("gimnasios", listaGimnasios);

        return dashboard;
    }
}
