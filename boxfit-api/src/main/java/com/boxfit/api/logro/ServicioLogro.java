package com.boxfit.api.logro;

import com.boxfit.api.comun.ManejadorGlobalExcepciones.RecursoNoEncontradoException;
import com.boxfit.api.gimnasio.ContextoGimnasio;
import com.boxfit.api.logro.dto.RespuestaLogro;
import com.boxfit.api.logro.dto.SolicitudCrearLogro;
import com.boxfit.api.logro.dto.SolicitudOtorgarLogro;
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
public class ServicioLogro {

    private final RepositorioLogro repositorioLogro;
    private final RepositorioLogroMiembro repositorioLogroMiembro;
    private final RepositorioMiembro repositorioMiembro;

    public ServicioLogro(RepositorioLogro repositorioLogro,
                          RepositorioLogroMiembro repositorioLogroMiembro,
                          RepositorioMiembro repositorioMiembro) {
        this.repositorioLogro = repositorioLogro;
        this.repositorioLogroMiembro = repositorioLogroMiembro;
        this.repositorioMiembro = repositorioMiembro;
    }

    public List<RespuestaLogro> listarLogros() {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();
        return repositorioLogro.findGlobalesYDelGimnasio(gimnasioId).stream()
                .map(l -> RespuestaLogro.desdeEntidad(l, false)).toList();
    }

    public List<RespuestaLogro> listarMisLogros() {
        UUID miembroId = obtenerMiembroIdDesdeAuth();
        List<EntidadLogro> todos = repositorioLogro.findGlobalesYDelGimnasio(
                ContextoGimnasio.obtenerGimnasioId());
        List<UUID> obtenidosIds = repositorioLogroMiembro.findByMiembroId(miembroId).stream()
                .map(EntidadLogroMiembro::getLogroId).toList();

        return todos.stream()
                .map(l -> RespuestaLogro.desdeEntidad(l, obtenidosIds.contains(l.getId()))).toList();
    }

    public RespuestaLogro crearLogro(SolicitudCrearLogro solicitud) {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();

        EntidadLogro logro = new EntidadLogro();
        logro.setGimnasioId(gimnasioId);
        logro.setNombre(solicitud.getNombre());
        logro.setDescripcion(solicitud.getDescripcion());
        logro.setIcono(solicitud.getIcono());
        logro.setTipo(solicitud.getTipo());
        logro.setCondicion(solicitud.getCondicion());

        return RespuestaLogro.desdeEntidad(repositorioLogro.save(logro), false);
    }

    @Transactional
    public void otorgarLogro(UUID logroId, SolicitudOtorgarLogro solicitud) {
        EntidadLogro logro = repositorioLogro.findById(logroId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Logro no encontrado"));

        if (!"MANUAL".equals(logro.getTipo())) {
            throw new RuntimeException("Solo los logros manuales pueden otorgarse manualmente");
        }

        if (repositorioLogroMiembro.existsByMiembroIdAndLogroId(solicitud.getMiembroId(), logroId)) {
            return;
        }

        EntidadLogroMiembro lm = new EntidadLogroMiembro();
        lm.setMiembroId(solicitud.getMiembroId());
        lm.setLogroId(logroId);
        lm.setObtenidoEn(LocalDateTime.now());
        repositorioLogroMiembro.save(lm);

        actualizarNivel(solicitud.getMiembroId());
    }

    @Transactional
    public void verificarLogrosAutomaticos(UUID miembroId, int asistenciasTotales, int racha) {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();
        List<EntidadLogro> automaticos = repositorioLogro.findByTipo("AUTOMATICO");

        for (EntidadLogro logro : automaticos) {
            if (logro.getCondicion() == null) continue;
            if (repositorioLogroMiembro.existsByMiembroIdAndLogroId(miembroId, logro.getId())) continue;

            String tipoCond = (String) logro.getCondicion().get("tipo");
            int valor = ((Number) logro.getCondicion().get("valor")).intValue();
            boolean cumple = false;

            if ("asistencias_total".equals(tipoCond)) {
                cumple = asistenciasTotales >= valor;
            } else if ("racha".equals(tipoCond)) {
                cumple = racha >= valor;
            }

            if (cumple) {
                EntidadLogroMiembro lm = new EntidadLogroMiembro();
                lm.setMiembroId(miembroId);
                lm.setLogroId(logro.getId());
                lm.setObtenidoEn(LocalDateTime.now());
                repositorioLogroMiembro.save(lm);
            }
        }

        actualizarNivel(miembroId);
    }

    private void actualizarNivel(UUID miembroId) {
        long totalLogros = repositorioLogroMiembro.findByMiembroId(miembroId).size();
        int nivel = 1 + (int) (totalLogros / 3);

        repositorioMiembro.findById(miembroId).ifPresent(m -> {
            m.setNivel(nivel);
            repositorioMiembro.save(m);
        });
    }

    private UUID obtenerMiembroIdDesdeAuth() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        UsuarioPrincipal principal = (UsuarioPrincipal) auth.getPrincipal();

        return repositorioMiembro.findAll().stream()
                .filter(m -> m.getUsuarioId() != null && m.getUsuarioId().equals(principal.getId()))
                .findFirst()
                .map(EntidadMiembro::getId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Miembro no encontrado"));
    }
}
