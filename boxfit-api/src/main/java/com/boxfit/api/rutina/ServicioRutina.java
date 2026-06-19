package com.boxfit.api.rutina;

import com.boxfit.api.comun.ManejadorGlobalExcepciones.RecursoNoEncontradoException;
import com.boxfit.api.gimnasio.ContextoGimnasio;
import com.boxfit.api.rutina.dto.RespuestaRutina;
import com.boxfit.api.rutina.dto.SolicitudActualizarRutina;
import com.boxfit.api.rutina.dto.SolicitudCrearRutina;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class ServicioRutina {

    private final RepositorioRutina repositorioRutina;

    public ServicioRutina(RepositorioRutina repositorioRutina) {
        this.repositorioRutina = repositorioRutina;
    }

    public List<RespuestaRutina> listarRutinas() {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();
        return repositorioRutina.findByGimnasioId(gimnasioId).stream()
                .map(RespuestaRutina::desdeEntidad)
                .toList();
    }

    public RespuestaRutina obtenerRutina(UUID id) {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();
        EntidadRutina rutina = repositorioRutina.findByIdAndGimnasioId(id, gimnasioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Rutina no encontrada"));
        return RespuestaRutina.desdeEntidad(rutina);
    }

    public RespuestaRutina crearRutina(SolicitudCrearRutina solicitud) {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();

        EntidadRutina rutina = new EntidadRutina();
        rutina.setGimnasioId(gimnasioId);
        rutina.setNombre(solicitud.getNombre());
        rutina.setDescripcion(solicitud.getDescripcion());
        rutina.setTipoWod(solicitud.getTipoWod());
        rutina.setEjercicios(solicitud.getEjercicios().stream().map(dto -> {
            EntidadRutina.EjercicioEntidad ejercicio = new EntidadRutina.EjercicioEntidad();
            ejercicio.setNombre(dto.getNombre());
            ejercicio.setRepeticiones(dto.getRepeticiones());
            ejercicio.setPeso(dto.getPeso());
            ejercicio.setNotas(dto.getNotas());
            return ejercicio;
        }).toList());
        rutina.setUrlVideo(solicitud.getUrlVideo());
        rutina.setFechaProgramada(solicitud.getFechaProgramada());
        rutina.setEntrenadorId(solicitud.getEntrenadorId());

        EntidadRutina guardada = repositorioRutina.save(rutina);
        return RespuestaRutina.desdeEntidad(guardada);
    }

    public RespuestaRutina actualizarRutina(UUID id, SolicitudActualizarRutina solicitud) {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();
        EntidadRutina rutina = repositorioRutina.findByIdAndGimnasioId(id, gimnasioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Rutina no encontrada"));

        rutina.setNombre(solicitud.getNombre());
        rutina.setDescripcion(solicitud.getDescripcion());
        rutina.setTipoWod(solicitud.getTipoWod());
        rutina.setEjercicios(solicitud.getEjercicios().stream().map(dto -> {
            EntidadRutina.EjercicioEntidad ejercicio = new EntidadRutina.EjercicioEntidad();
            ejercicio.setNombre(dto.getNombre());
            ejercicio.setRepeticiones(dto.getRepeticiones());
            ejercicio.setPeso(dto.getPeso());
            ejercicio.setNotas(dto.getNotas());
            return ejercicio;
        }).toList());
        rutina.setUrlVideo(solicitud.getUrlVideo());
        rutina.setFechaProgramada(solicitud.getFechaProgramada());
        rutina.setEntrenadorId(solicitud.getEntrenadorId());

        EntidadRutina actualizada = repositorioRutina.save(rutina);
        return RespuestaRutina.desdeEntidad(actualizada);
    }

    public void eliminarRutina(UUID id) {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();
        EntidadRutina rutina = repositorioRutina.findByIdAndGimnasioId(id, gimnasioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Rutina no encontrada"));
        repositorioRutina.delete(rutina);
    }
}
