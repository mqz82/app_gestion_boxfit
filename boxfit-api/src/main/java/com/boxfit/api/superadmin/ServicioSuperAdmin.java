package com.boxfit.api.superadmin;

import com.boxfit.api.gimnasio.EntidadGimnasio;
import com.boxfit.api.gimnasio.RepositorioGimnasio;
import com.boxfit.api.miembro.RepositorioMiembro;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class ServicioSuperAdmin {

    private final RepositorioGimnasio repositorioGimnasio;
    private final RepositorioMiembro repositorioMiembro;

    public ServicioSuperAdmin(RepositorioGimnasio repositorioGimnasio, RepositorioMiembro repositorioMiembro) {
        this.repositorioGimnasio = repositorioGimnasio;
        this.repositorioMiembro = repositorioMiembro;
    }

    public Map<String, Object> obtenerDashboard() {
        List<EntidadGimnasio> gimnasios = repositorioGimnasio.findByActivoTrue();
        Map<String, Object> dashboard = new LinkedHashMap<>();

        dashboard.put("totalGimnasios", gimnasios.size());
        dashboard.put("gimnasiosActivos", gimnasios.stream().filter(EntidadGimnasio::isActivo).count());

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
            gymData.put("miembrosActivos", miembrosGym);
            gymData.put("plan", g.getPlan());
            listaGimnasios.add(gymData);
        }

        dashboard.put("totalMiembros", totalMiembros);
        dashboard.put("miembrosActivos", miembrosActivos);
        dashboard.put("gimnasios", listaGimnasios);

        return dashboard;
    }
}
