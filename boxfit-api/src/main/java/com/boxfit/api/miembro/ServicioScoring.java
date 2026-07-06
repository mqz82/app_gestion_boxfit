/*
package com.boxfit.api.miembro;

import com.boxfit.api.asistencia.RepositorioAsistencia;
import com.boxfit.api.gimnasio.ContextoGimnasio;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
public class ServicioScoring {

    private final RepositorioMiembro repositorioMiembro;
    // private final RepositorioAsistencia repositorioAsistencia;

    public ServicioScoring(RepositorioMiembro repositorioMiembro) { //, RepositorioAsistencia repositorioAsistencia) {
        this.repositorioMiembro = repositorioMiembro;
        // this.repositorioAsistencia = repositorioAsistencia;
    }

    public int calcularScore(UUID miembroId) {
        return 0;
        /*
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();
        LocalDate hoy = LocalDate.now();
        LocalDate hace30Dias = hoy.minusDays(30);

        EntidadMiembro miembro = repositorioMiembro.findByIdAndGimnasioId(miembroId, gimnasioId)
                .orElseThrow(() -> new RuntimeException("Miembro no encontrado"));

        int diasAsistidos30d = 0; //repositorioAsistencia.contarAsistenciasDesde(gimnasioId, miembroId, hace30Dias);

        int factorAsistencia = Math.min(40, (int) ((diasAsistidos30d / 26.0) * 40));

        long diasDesdeUltima;
        if (miembro.getUltimaAsistencia() != null) {
            diasDesdeUltima = ChronoUnit.DAYS.between(miembro.getUltimaAsistencia(), hoy);
        } else {
            diasDesdeUltima = 30;
        }
        int factorInactividad = Math.max(0, 40 - ((int) diasDesdeUltima * 2));

        long mesesActivo;
        if (miembro.getFechaIngreso() != null) {
            mesesActivo = ChronoUnit.MONTHS.between(miembro.getFechaIngreso(), hoy);
        } else {
            mesesActivo = 0;
        }
        int factorAntiguedad = Math.min(20, (int) mesesActivo * 2);

        return factorAsistencia + factorInactividad + factorAntiguedad;
        * /
    }

    public void recalcularScoreMiembro(UUID miembroId) {
        /*
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();
        EntidadMiembro miembro = repositorioMiembro.findByIdAndGimnasioId(miembroId, gimnasioId)
                .orElseThrow(() -> new RuntimeException("Miembro no encontrado"));

        int score = calcularScore(miembroId);
        miembro.setScoreRiesgo(score);
        // miembro.setDiasAsistidos30d(repositorioAsistencia.contarAsistenciasDesde(gimnasioId, miembroId, LocalDate.now().minusDays(30)));

        LocalDate hoy = LocalDate.now();
        // var ultimasAsistencias = repositorioAsistencia.findByGimnasioIdAndFecha(gimnasioId, hoy);
        // if (!ultimasAsistencias.isEmpty()) {
        //     miembro.setUltimaAsistencia(hoy);
        // }

        repositorioMiembro.save(miembro);
        * /
    }

    public void recalcularScores() {
        /*
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();
        List<EntidadMiembro> miembros = repositorioMiembro.findByGimnasioIdAndActivoTrue(gimnasioId);

        for (EntidadMiembro miembro : miembros) {
            recalcularScoreMiembro(miembro.getId());
        }
        * /
    }
}
*/
