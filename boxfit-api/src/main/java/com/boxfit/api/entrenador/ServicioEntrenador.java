package com.boxfit.api.entrenador;

import com.boxfit.api.comun.ManejadorGlobalExcepciones.RecursoNoEncontradoException;
import com.boxfit.api.entrenador.dto.RespuestaEntrenador;
import com.boxfit.api.entrenador.dto.SolicitudActualizarEntrenador;
import com.boxfit.api.entrenador.dto.SolicitudCrearEntrenador;
import com.boxfit.api.gimnasio.ContextoGimnasio;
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
    private final PasswordEncoder encriptadorContrasena;

    public ServicioEntrenador(RepositorioEntrenador repositorioEntrenador,
                               RepositorioUsuario repositorioUsuario,
                               PasswordEncoder encriptadorContrasena) {
        this.repositorioEntrenador = repositorioEntrenador;
        this.repositorioUsuario = repositorioUsuario;
        this.encriptadorContrasena = encriptadorContrasena;
    }

    public List<RespuestaEntrenador> listarEntrenadores() {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();
        return repositorioEntrenador.findByGimnasioIdAndActivoTrue(gimnasioId).stream()
                .map(RespuestaEntrenador::desdeEntidad)
                .toList();
    }

    public RespuestaEntrenador obtenerEntrenador(UUID id) {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();
        EntidadEntrenador entrenador = repositorioEntrenador.findByIdAndGimnasioId(id, gimnasioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Entrenador no encontrado"));
        return RespuestaEntrenador.desdeEntidad(entrenador);
    }

    @Transactional
    public RespuestaEntrenador crearEntrenador(SolicitudCrearEntrenador solicitud) {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();

        EntidadUsuario usuario = new EntidadUsuario();
        usuario.setGimnasioId(gimnasioId);
        usuario.setCorreo(solicitud.getCorreo());
        usuario.setContrasenaHash(encriptadorContrasena.encode(solicitud.getContrasena()));
        usuario.setRol(Rol.ENTRENADOR);
        usuario.setActivo(true);
        usuario = repositorioUsuario.save(usuario);

        EntidadEntrenador entrenador = new EntidadEntrenador();
        entrenador.setGimnasioId(gimnasioId);
        entrenador.setUsuarioId(usuario.getId());
        entrenador.setNombre(solicitud.getNombre());
        entrenador.setApellido(solicitud.getApellido());
        entrenador.setCorreo(solicitud.getCorreo());
        entrenador.setActivo(true);

        EntidadEntrenador guardado = repositorioEntrenador.save(entrenador);
        return RespuestaEntrenador.desdeEntidad(guardado);
    }

    public RespuestaEntrenador actualizarEntrenador(UUID id, SolicitudActualizarEntrenador solicitud) {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();
        EntidadEntrenador entrenador = repositorioEntrenador.findByIdAndGimnasioId(id, gimnasioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Entrenador no encontrado"));

        entrenador.setNombre(solicitud.getNombre());
        entrenador.setApellido(solicitud.getApellido());
        entrenador.setCorreo(solicitud.getCorreo());

        EntidadEntrenador actualizado = repositorioEntrenador.save(entrenador);
        return RespuestaEntrenador.desdeEntidad(actualizado);
    }

    public void desactivarEntrenador(UUID id) {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();
        EntidadEntrenador entrenador = repositorioEntrenador.findByIdAndGimnasioId(id, gimnasioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Entrenador no encontrado"));
        entrenador.setActivo(false);
        repositorioEntrenador.save(entrenador);
    }
}
