package com.boxfit.api.horario;

import com.boxfit.api.comun.ManejadorGlobalExcepciones.RecursoNoEncontradoException;
import com.boxfit.api.gimnasio.ContextoGimnasio;
import com.boxfit.api.horario.dto.RespuestaHorario;
import com.boxfit.api.horario.dto.SolicitudCrearHorario;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class ServicioHorario {

    private final RepositorioHorario repositorioHorario;

    public ServicioHorario(RepositorioHorario repositorioHorario) {
        this.repositorioHorario = repositorioHorario;
    }

    public List<RespuestaHorario> listarHorarios() {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();
        return repositorioHorario.findByGimnasioId(gimnasioId).stream()
                .map(RespuestaHorario::desdeEntidad).toList();
    }

    public RespuestaHorario crearHorario(SolicitudCrearHorario solicitud) {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();
        EntidadHorario h = new EntidadHorario();
        h.setGimnasioId(gimnasioId);
        h.setDiaSemana(solicitud.getDiaSemana());
        h.setHora(solicitud.getHora());
        h.setNombreClase(solicitud.getNombreClase());
        return RespuestaHorario.desdeEntidad(repositorioHorario.save(h));
    }

    public RespuestaHorario actualizarHorario(UUID id, SolicitudCrearHorario solicitud) {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();
        EntidadHorario h = repositorioHorario.findByIdAndGimnasioId(id, gimnasioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Horario no encontrado"));
        h.setDiaSemana(solicitud.getDiaSemana());
        h.setHora(solicitud.getHora());
        h.setNombreClase(solicitud.getNombreClase());
        return RespuestaHorario.desdeEntidad(repositorioHorario.save(h));
    }

    public void eliminarHorario(UUID id) {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();
        EntidadHorario h = repositorioHorario.findByIdAndGimnasioId(id, gimnasioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Horario no encontrado"));
        repositorioHorario.delete(h);
    }
}
