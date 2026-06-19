package com.boxfit.api.encuesta;

import com.boxfit.api.comun.ManejadorGlobalExcepciones.RecursoNoEncontradoException;
import com.boxfit.api.encuesta.dto.*;
import com.boxfit.api.gimnasio.ContextoGimnasio;
import com.boxfit.api.miembro.EntidadMiembro;
import com.boxfit.api.miembro.RepositorioMiembro;
import com.boxfit.api.seguridad.UsuarioPrincipal;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class ServicioEncuesta {

    private final RepositorioEncuesta repositorioEncuesta;
    private final RepositorioEncuestaMiembro repositorioEncuestaMiembro;
    private final RepositorioEncuestaRespuesta repositorioEncuestaRespuesta;
    private final RepositorioMiembro repositorioMiembro;

    public ServicioEncuesta(RepositorioEncuesta repositorioEncuesta,
                             RepositorioEncuestaMiembro repositorioEncuestaMiembro,
                             RepositorioEncuestaRespuesta repositorioEncuestaRespuesta,
                             RepositorioMiembro repositorioMiembro) {
        this.repositorioEncuesta = repositorioEncuesta;
        this.repositorioEncuestaMiembro = repositorioEncuestaMiembro;
        this.repositorioEncuestaRespuesta = repositorioEncuestaRespuesta;
        this.repositorioMiembro = repositorioMiembro;
    }

    public List<RespuestaEncuesta> listarEncuestas() {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();
        return repositorioEncuesta.findByGimnasioId(gimnasioId).stream()
                .map(RespuestaEncuesta::desdeEntidad).toList();
    }

    public RespuestaEncuesta obtenerEncuesta(UUID id) {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();
        EntidadEncuesta encuesta = repositorioEncuesta.findByIdAndGimnasioId(id, gimnasioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Encuesta no encontrada"));
        return RespuestaEncuesta.desdeEntidad(encuesta);
    }

    public RespuestaEncuesta crearEncuesta(SolicitudCrearEncuesta solicitud) {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();

        EntidadEncuesta encuesta = new EntidadEncuesta();
        encuesta.setGimnasioId(gimnasioId);
        encuesta.setTitulo(solicitud.getTitulo());
        encuesta.setPreguntas(solicitud.getPreguntas().stream().map(dto -> {
            EntidadEncuesta.PreguntaEntidad p = new EntidadEncuesta.PreguntaEntidad();
            p.setTexto(dto.getTexto());
            p.setTipo(dto.getTipo());
            return p;
        }).toList());

        return RespuestaEncuesta.desdeEntidad(repositorioEncuesta.save(encuesta));
    }

    @Transactional
    public void enviarEncuesta(UUID encuestaId, SolicitudEnviarEncuesta solicitud) {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();
        repositorioEncuesta.findByIdAndGimnasioId(encuestaId, gimnasioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Encuesta no encontrada"));

        LocalDateTime ahora = LocalDateTime.now();
        for (UUID miembroId : solicitud.getMiembrosIds()) {
            boolean yaEnviada = repositorioEncuestaMiembro
                    .findByEncuestaIdAndMiembroId(encuestaId, miembroId).isPresent();
            if (yaEnviada) continue;

            EntidadEncuestaMiembro em = new EntidadEncuestaMiembro();
            em.setEncuestaId(encuestaId);
            em.setMiembroId(miembroId);
            em.setEnviadaEn(ahora);
            em.setRespondida(false);
            repositorioEncuestaMiembro.save(em);
        }
    }

    public List<RespuestaEncuestaPendiente> listarEncuestasPendientes() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        UsuarioPrincipal principal = (UsuarioPrincipal) auth.getPrincipal();

        UUID miembroId = repositorioMiembro.findAll().stream()
                .filter(m -> m.getUsuarioId() != null && m.getUsuarioId().equals(principal.getId()))
                .findFirst()
                .map(EntidadMiembro::getId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Miembro no encontrado"));

        List<EntidadEncuestaMiembro> pendientes = repositorioEncuestaMiembro
                .findByMiembroIdAndRespondidaFalse(miembroId);

        return pendientes.stream().map(p -> {
            EntidadEncuesta encuesta = repositorioEncuesta.findById(p.getEncuestaId()).orElse(null);
            return new RespuestaEncuestaPendiente(
                    p.getEncuestaId(),
                    encuesta != null ? encuesta.getTitulo() : "Encuesta",
                    encuesta != null ? encuesta.getPreguntas().size() : 0
            );
        }).toList();
    }

    @Transactional
    public void responderEncuesta(UUID encuestaId, SolicitudResponderEncuesta solicitud) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        UsuarioPrincipal principal = (UsuarioPrincipal) auth.getPrincipal();

        EntidadMiembro miembro = repositorioMiembro.findAll().stream()
                .filter(m -> m.getUsuarioId() != null && m.getUsuarioId().equals(principal.getId()))
                .findFirst()
                .orElseThrow(() -> new RecursoNoEncontradoException("Miembro no encontrado"));

        EntidadEncuestaRespuesta respuesta = new EntidadEncuestaRespuesta();
        respuesta.setEncuestaId(encuestaId);
        respuesta.setMiembroId(miembro.getId());
        respuesta.setRespuestas(solicitud.getRespuestas().stream().map(r -> {
            EntidadEncuestaRespuesta.RespuestaItem item = new EntidadEncuestaRespuesta.RespuestaItem();
            item.setPreguntaIdx(r.getPreguntaIdx());
            item.setValor(r.getValor());
            return item;
        }).toList());
        respuesta.setRespondidaEn(LocalDateTime.now());
        repositorioEncuestaRespuesta.save(respuesta);

        repositorioEncuestaMiembro.findByEncuestaIdAndMiembroId(encuestaId, miembro.getId())
                .ifPresent(em -> {
                    em.setRespondida(true);
                    repositorioEncuestaMiembro.save(em);
                });
    }
}
