package com.boxfit.api.entrenador;

import com.boxfit.api.comun.ManejadorGlobalExcepciones.RecursoNoEncontradoException;
import com.boxfit.api.entrenador.dto.RespuestaEntrenador;
import com.boxfit.api.entrenador.dto.SolicitudActualizarEntrenador;
import com.boxfit.api.entrenador.dto.SolicitudCrearEntrenador;
import com.boxfit.api.afiliacion.EntidadAfiliacionGimnasio;
import com.boxfit.api.afiliacion.RepositorioAfiliacionGimnasio;
import com.boxfit.api.gimnasio.ContextoGimnasio;
import com.boxfit.api.persona.EntidadPersona;
import com.boxfit.api.persona.RepositorioPersona;
import com.boxfit.api.seguridad.Rol;
import com.boxfit.api.usuario.EntidadUsuario;
import com.boxfit.api.usuario.RepositorioUsuario;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ServicioEntrenador {

    private final RepositorioEntrenador repositorioEntrenador;
    private final RepositorioUsuario repositorioUsuario;
    private final RepositorioPersona repositorioPersona;
    private final RepositorioAfiliacionGimnasio repositorioAfiliacionGimnasio;
    private final PasswordEncoder encriptadorContrasena;

    public ServicioEntrenador(RepositorioEntrenador repositorioEntrenador,
                               RepositorioUsuario repositorioUsuario,
                               RepositorioPersona repositorioPersona,
                               RepositorioAfiliacionGimnasio repositorioAfiliacionGimnasio,
                               PasswordEncoder encriptadorContrasena) {
        this.repositorioEntrenador = repositorioEntrenador;
        this.repositorioUsuario = repositorioUsuario;
        this.repositorioPersona = repositorioPersona;
        this.repositorioAfiliacionGimnasio = repositorioAfiliacionGimnasio;
        this.encriptadorContrasena = encriptadorContrasena;
    }

    public List<RespuestaEntrenador> listarEntrenadores() {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();
        return repositorioEntrenador.findByGimnasioIdAndActivoTrue(gimnasioId).stream()
                .map(e -> RespuestaEntrenador.desdeEntidad(e, cargarPersona(e.getPersonaId())))
                .toList();
    }

    public RespuestaEntrenador obtenerEntrenador(UUID id) {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();
        EntidadEntrenador entrenador = repositorioEntrenador.findByIdAndGimnasioId(id, gimnasioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Entrenador no encontrado"));
        return RespuestaEntrenador.desdeEntidad(entrenador, cargarPersona(entrenador.getPersonaId()));
    }

    @Transactional
    public RespuestaEntrenador crearEntrenador(SolicitudCrearEntrenador solicitud) {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();

        if (repositorioPersona.existsByCorreo(solicitud.getCorreo())) {
            throw new RuntimeException("Ya existe una persona con el correo " + solicitud.getCorreo());
        }

        EntidadPersona persona = new EntidadPersona();
        persona.setCorreo(solicitud.getCorreo());
        persona.setNombre(solicitud.getNombre());
        persona.setApellidoPaterno(solicitud.getApellido());
        persona.setApellidoMaterno(solicitud.getApellidoMaterno());
        persona = repositorioPersona.save(persona);

        EntidadAfiliacionGimnasio afiliacion = new EntidadAfiliacionGimnasio();
        afiliacion.setPersonaId(persona.getId());
        afiliacion.setGimnasioId(gimnasioId);
        afiliacion.setRol(Rol.ENTRENADOR);
        afiliacion.setActivo(true);
        afiliacion = repositorioAfiliacionGimnasio.save(afiliacion);

        EntidadUsuario usuario = new EntidadUsuario();
        usuario.setPersonaId(persona.getId());
        usuario.setContrasenaHash(encriptadorContrasena.encode(solicitud.getContrasena()));
        usuario.setActivo(true);
        usuario = repositorioUsuario.save(usuario);

        EntidadEntrenador entrenador = new EntidadEntrenador();
        entrenador.setGimnasioId(gimnasioId);
        entrenador.setUsuarioId(usuario.getId());
        entrenador.setPersonaId(persona.getId());
        entrenador.setAfiliacionId(afiliacion.getId());
        entrenador.setActivo(true);

        EntidadEntrenador guardado = repositorioEntrenador.save(entrenador);
        return RespuestaEntrenador.desdeEntidad(guardado, persona);
    }

    public RespuestaEntrenador actualizarEntrenador(UUID id, SolicitudActualizarEntrenador solicitud) {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();
        EntidadEntrenador entrenador = repositorioEntrenador.findByIdAndGimnasioId(id, gimnasioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Entrenador no encontrado"));

        if (entrenador.getPersonaId() != null) {
            EntidadPersona persona = repositorioPersona.findById(entrenador.getPersonaId()).orElse(null);
            if (persona != null) {
                persona.setNombre(solicitud.getNombre());
                persona.setApellidoPaterno(solicitud.getApellido());
                persona.setApellidoMaterno(solicitud.getApellidoMaterno());
                repositorioPersona.save(persona);
            }
        }

        EntidadEntrenador actualizado = repositorioEntrenador.save(entrenador);
        EntidadPersona personaActualizada = cargarPersona(actualizado.getPersonaId());
        return RespuestaEntrenador.desdeEntidad(actualizado, personaActualizada);
    }

    public void desactivarEntrenador(UUID id) {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();
        EntidadEntrenador entrenador = repositorioEntrenador.findByIdAndGimnasioId(id, gimnasioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Entrenador no encontrado"));
        entrenador.setActivo(false);
        repositorioEntrenador.save(entrenador);
    }

    private EntidadPersona cargarPersona(UUID personaId) {
        if (personaId == null) return null;
        return repositorioPersona.findById(personaId).orElse(null);
    }
}
