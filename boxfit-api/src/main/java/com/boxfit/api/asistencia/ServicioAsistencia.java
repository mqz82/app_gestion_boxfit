package com.boxfit.api.asistencia;

import com.boxfit.api.asistencia.dto.RespuestaAsistenciaHoy;
import com.boxfit.api.asistencia.dto.SolicitudRegistrarAsistencia;
import com.boxfit.api.gimnasio.ContextoGimnasio;
import com.boxfit.api.logro.ServicioLogro;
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
    private final ServicioLogro servicioLogro;

    public ServicioAsistencia(RepositorioAsistencia repositorioAsistencia, RepositorioMiembro repositorioMiembro, ServicioLogro servicioLogro) {
        this.repositorioAsistencia = repositorioAsistencia;
        this.repositorioMiembro = repositorioMiembro;
        this.servicioLogro = servicioLogro;
    }

    @Transactional
    public void registrarAsistencia(SolicitudRegistrarAsistencia solicitud) {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();
        LocalDate hoy = LocalDate.now();

        for (UUID miembroId : solicitud.getMiembrosIds()) {
            boolean existe = repositorioAsistencia.findByGimnasioIdAndMiembroIdAndFecha(gimnasioId, miembroId, hoy).isPresent();
            if (existe) continue;

            EntidadMiembro m = repositorioMiembro.findById(miembroId).orElse(null);
            if (m != null && m.getFechaExpiracionMembresia() != null
                    && m.getFechaExpiracionMembresia().isBefore(hoy)) {
                throw new RuntimeException("El miembro " + m.getNombre() + " tiene la membresia vencida");
            }

            EntidadAsistencia asistencia = new EntidadAsistencia();
            asistencia.setGimnasioId(gimnasioId);
            asistencia.setMiembroId(miembroId);
            asistencia.setFecha(hoy);
            repositorioAsistencia.save(asistencia);

            repositorioMiembro.findById(miembroId).ifPresent(miembro -> {
                int asistenciasTotales = repositorioAsistencia.contarAsistenciasDesde(gimnasioId, miembroId, LocalDate.of(2000, 1, 1));

                int racha = 1;
                LocalDate fecha = hoy.minusDays(1);
                while (repositorioAsistencia.findByGimnasioIdAndFecha(gimnasioId, fecha).stream()
                        .anyMatch(a -> a.getMiembroId().equals(miembroId))) {
                    racha++;
                    fecha = fecha.minusDays(1);
                }

                miembro.setRachaActual(racha);
                miembro.setUltimaAsistencia(hoy);
                repositorioMiembro.save(miembro);

                servicioLogro.verificarLogrosAutomaticos(miembroId, asistenciasTotales, racha);
            });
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
