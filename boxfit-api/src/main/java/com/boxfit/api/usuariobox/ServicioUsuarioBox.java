package com.boxfit.api.usuariobox;

import com.boxfit.api.afiliacion.EntidadAfiliacionGimnasio;
import com.boxfit.api.afiliacion.RepositorioAfiliacionGimnasio;
import com.boxfit.api.comun.ManejadorGlobalExcepciones.AccesoDenegadoException;
import com.boxfit.api.comun.ManejadorGlobalExcepciones.RecursoNoEncontradoException;
import com.boxfit.api.entrenador.EntidadEntrenador;
import com.boxfit.api.entrenador.RepositorioEntrenador;
import com.boxfit.api.gimnasio.ContextoGimnasio;
import com.boxfit.api.persona.EntidadPersona;
import com.boxfit.api.persona.RepositorioPersona;
import com.boxfit.api.seguridad.Rol;
import com.boxfit.api.seguridad.UsuarioPrincipal;
import com.boxfit.api.usuario.EntidadUsuario;
import com.boxfit.api.usuario.RepositorioUsuario;
import com.boxfit.api.usuariobox.dto.RespuestaUsuarioBox;
import com.boxfit.api.usuariobox.dto.SolicitudCambiarEstado;
import com.boxfit.api.usuariobox.dto.SolicitudCrearUsuarioBox;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class ServicioUsuarioBox {

    private final RepositorioUsuario repositorioUsuario;
    private final RepositorioEntrenador repositorioEntrenador;
    private final RepositorioPersona repositorioPersona;
    private final RepositorioAfiliacionGimnasio repositorioAfiliacionGimnasio;
    private final PasswordEncoder passwordEncoder;

    public ServicioUsuarioBox(RepositorioUsuario repositorioUsuario,
                              RepositorioEntrenador repositorioEntrenador,
                              RepositorioPersona repositorioPersona,
                              RepositorioAfiliacionGimnasio repositorioAfiliacionGimnasio,
                              PasswordEncoder passwordEncoder) {
        this.repositorioUsuario = repositorioUsuario;
        this.repositorioEntrenador = repositorioEntrenador;
        this.repositorioPersona = repositorioPersona;
        this.repositorioAfiliacionGimnasio = repositorioAfiliacionGimnasio;
        this.passwordEncoder = passwordEncoder;
    }

    public List<RespuestaUsuarioBox> listar() {
        UUID gimnasioId = obtenerGimnasioIdActual();
        List<EntidadAfiliacionGimnasio> afiliaciones = repositorioAfiliacionGimnasio.findByGimnasioIdAndRolIn(
                gimnasioId, List.of(Rol.DUENO, Rol.ADMIN, Rol.ENTRENADOR));
        return afiliaciones.stream()
                .map(a -> {
                    EntidadPersona persona = repositorioPersona.findById(a.getPersonaId()).orElse(null);
                    EntidadUsuario usuario = repositorioUsuario.findByPersonaId(a.getPersonaId()).orElse(null);
                    return RespuestaUsuarioBox.desdeAfiliacion(a, persona, usuario);
                })
                .toList();
    }

    @Transactional
    public RespuestaUsuarioBox crear(SolicitudCrearUsuarioBox solicitud) {
        UsuarioPrincipal actual = obtenerUsuarioActual();
        UUID gimnasioId = obtenerGimnasioIdActual();

        validarPermisoCrearRol(solicitud.getRol(), actual.getRol());
        validarDatosEntrenador(solicitud);

        if (repositorioPersona.existsByCorreo(solicitud.getCorreo())) {
            throw new AccesoDenegadoException("Ya existe una persona con el correo " + solicitud.getCorreo());
        }

        String contrasena = solicitud.getContrasena() != null && !solicitud.getContrasena().isBlank()
                ? solicitud.getContrasena()
                : "boxfit2026";

        EntidadPersona persona = new EntidadPersona();
        persona.setCorreo(solicitud.getCorreo());
        persona.setNombre(solicitud.getNombre() != null ? solicitud.getNombre() : SPLIT_PART(solicitud.getCorreo(), '@', 0));
        persona.setApellidoPaterno(solicitud.getApellido() != null ? solicitud.getApellido() : "Por completar");
        persona.setApellidoMaterno(solicitud.getApellidoMaterno());
        persona = repositorioPersona.save(persona);

        EntidadUsuario usuario = new EntidadUsuario();
        usuario.setPersonaId(persona.getId());
        usuario.setContrasenaHash(passwordEncoder.encode(contrasena));
        usuario.setActivo(true);
        usuario = repositorioUsuario.save(usuario);

        EntidadAfiliacionGimnasio afiliacion = new EntidadAfiliacionGimnasio();
        afiliacion.setPersonaId(persona.getId());
        afiliacion.setGimnasioId(gimnasioId);
        afiliacion.setRol(solicitud.getRol());
        afiliacion.setActivo(true);
        afiliacion = repositorioAfiliacionGimnasio.save(afiliacion);

        if (solicitud.getRol() == Rol.ENTRENADOR) {
            crearEntrenadorAsociado(usuario, persona, afiliacion, solicitud.getNombre(), solicitud.getApellido(), solicitud.getApellidoMaterno(), gimnasioId);
        }

        return RespuestaUsuarioBox.desdeAfiliacion(afiliacion, persona, usuario);
    }

    @Transactional
    public RespuestaUsuarioBox cambiarEstado(UUID id, SolicitudCambiarEstado solicitud) {
        UsuarioPrincipal actual = obtenerUsuarioActual();
        UUID gimnasioId = obtenerGimnasioIdActual();

        EntidadAfiliacionGimnasio afiliacion = repositorioAfiliacionGimnasio.findByIdAndGimnasioId(id, gimnasioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Afiliación no encontrada"));

        validarPermisoCambiarEstado(afiliacion, actual);

        if (!solicitud.isActivo() && afiliacion.getRol() == Rol.DUENO) {
            long duenosActivos = repositorioAfiliacionGimnasio.findByGimnasioIdAndRolIn(gimnasioId, List.of(Rol.DUENO))
                    .stream().filter(EntidadAfiliacionGimnasio::isActivo).count();
            if (duenosActivos <= 1) {
                throw new AccesoDenegadoException("No se puede desactivar el último DUENO activo del box");
            }
        }

        afiliacion.setActivo(solicitud.isActivo());
        afiliacion = repositorioAfiliacionGimnasio.save(afiliacion);

        sincronizarEstadoEntrenador(afiliacion);

        EntidadPersona persona = repositorioPersona.findById(afiliacion.getPersonaId()).orElse(null);
        EntidadUsuario usuario = repositorioUsuario.findByPersonaId(afiliacion.getPersonaId()).orElse(null);
        return RespuestaUsuarioBox.desdeAfiliacion(afiliacion, persona, usuario);
    }

    private void validarPermisoCrearRol(Rol rolNuevo, Rol rolActual) {
        if (rolNuevo == Rol.SUPER_ADMIN || rolNuevo == Rol.MIEMBRO) {
            throw new AccesoDenegadoException("Rol no permitido en esta operación");
        }
        if (rolActual == Rol.ADMIN && rolNuevo != Rol.ENTRENADOR) {
            throw new AccesoDenegadoException("ADMIN solo puede crear ENTRENADOR");
        }
    }

    private void validarDatosEntrenador(SolicitudCrearUsuarioBox solicitud) {
        if (solicitud.getRol() == Rol.ENTRENADOR) {
            if (solicitud.getNombre() == null || solicitud.getNombre().isBlank() ||
                solicitud.getApellido() == null || solicitud.getApellido().isBlank()) {
                throw new AccesoDenegadoException("El nombre y apellido son obligatorios para ENTRENADOR");
            }
        }
    }

    private void validarPermisoCambiarEstado(EntidadAfiliacionGimnasio objetivo, UsuarioPrincipal actual) {
        if (actual.getRol() == Rol.ADMIN) {
            if (objetivo.getRol() == Rol.DUENO || objetivo.getRol() == Rol.ADMIN) {
                throw new AccesoDenegadoException("ADMIN no puede modificar DUENO ni ADMIN");
            }
        }
    }

    private void crearEntrenadorAsociado(EntidadUsuario usuario, EntidadPersona persona,
                                         EntidadAfiliacionGimnasio afiliacion,
                                         String nombre, String apellido, String apellidoMaterno, UUID gimnasioId) {
        EntidadEntrenador entrenador = new EntidadEntrenador();
        entrenador.setGimnasioId(gimnasioId);
        entrenador.setUsuarioId(usuario.getId());
        entrenador.setPersonaId(persona.getId());
        entrenador.setAfiliacionId(afiliacion.getId());
        entrenador.setActivo(true);
        repositorioEntrenador.save(entrenador);
    }

    private static String concatenarApellidos(String paterno, String materno) {
        if (materno != null && !materno.isBlank()) {
            return (paterno != null ? paterno : "") + " " + materno;
        }
        return paterno;
    }

    private void sincronizarEstadoEntrenador(EntidadAfiliacionGimnasio afiliacion) {
        if (afiliacion.getRol() == Rol.ENTRENADOR) {
            Optional<EntidadEntrenador> entrenador = repositorioEntrenador.findByUsuarioId(
                    repositorioUsuario.findByPersonaId(afiliacion.getPersonaId()).map(EntidadUsuario::getId).orElse(null));
            entrenador.ifPresent(e -> {
                e.setActivo(afiliacion.isActivo());
                repositorioEntrenador.save(e);
            });
        }
    }

    private static String SPLIT_PART(String text, char delimiter, int part) {
        if (text == null || text.isEmpty()) return "";
        int at = text.indexOf(delimiter);
        if (part == 0) {
            return at > 0 ? text.substring(0, at) : text;
        }
        return at >= 0 && at < text.length() - 1 ? text.substring(at + 1) : "";
    }

    private UsuarioPrincipal obtenerUsuarioActual() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal instanceof UsuarioPrincipal) {
            return (UsuarioPrincipal) principal;
        }
        throw new AccesoDenegadoException("Usuario no autenticado");
    }

    private UUID obtenerGimnasioIdActual() {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();
        if (gimnasioId == null) {
            throw new AccesoDenegadoException("No se pudo determinar el gimnasio actual");
        }
        return gimnasioId;
    }
}
