package com.boxfit.api.asistencia;

import com.boxfit.api.asistencia.dto.RespuestaAsistenciaHoy;
import com.boxfit.api.asistencia.dto.SolicitudRegistrarAsistencia;
import com.boxfit.api.gimnasio.ContextoGimnasio;
import com.boxfit.api.miembro.EntidadMiembro;
import com.boxfit.api.miembro.RepositorioMiembro;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class ServicioAsistencia {

    private final RepositorioAsistencia repositorioAsistencia;
    private final RepositorioMiembro repositorioMiembro;

    public ServicioAsistencia(RepositorioAsistencia repositorioAsistencia, RepositorioMiembro repositorioMiembro) {
        this.repositorioAsistencia = repositorioAsistencia;
        this.repositorioMiembro = repositorioMiembro;
    }

    @Transactional
    public void registrarAsistencia(SolicitudRegistrarAsistencia solicitud) {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();
        LocalDate hoy = LocalDate.now();

        for (UUID miembroId : solicitud.getMiembrosIds()) {
            boolean existe = repositorioAsistencia.findByGimnasioIdAndMiembroIdAndFecha(gimnasioId, miembroId, hoy).isPresent();
            if (existe) continue;

            EntidadAsistencia asistencia = new EntidadAsistencia();
            asistencia.setGimnasioId(gimnasioId);
            asistencia.setMiembroId(miembroId);
            asistencia.setFecha(hoy);
            repositorioAsistencia.save(asistencia);
        }
    }

    public List<RespuestaAsistenciaHoy> listarAsistenciaHoy() {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();
        LocalDate hoy = LocalDate.now();

        List<EntidadAsistencia> asistencias = repositorioAsistencia.findByGimnasioIdAndFecha(gimnasioId, hoy);
        List<RespuestaAsistenciaHoy> respuesta = new ArrayList<>();

        for (EntidadAsistencia a : asistencias) {
            repositorioMiembro.findById(a.getMiembroId()).ifPresent(miembro -> {
                respuesta.add(new RespuestaAsistenciaHoy(miembro.getId(), miembro.getNombre(), miembro.getApellido()));
            });
        }

        return respuesta;
    }
}
