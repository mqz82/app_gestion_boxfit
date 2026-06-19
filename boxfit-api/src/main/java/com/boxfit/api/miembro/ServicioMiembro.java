package com.boxfit.api.miembro;

import com.boxfit.api.comun.ManejadorGlobalExcepciones.RecursoNoEncontradoException;
import com.boxfit.api.gimnasio.ContextoGimnasio;
import com.boxfit.api.logro.RepositorioLogroMiembro;
import com.boxfit.api.miembro.dto.RespuestaDashboardMiembro;
import com.boxfit.api.miembro.dto.RespuestaMiembro;
import com.boxfit.api.miembro.dto.SolicitudActualizarMiembro;
import com.boxfit.api.miembro.dto.SolicitudCrearMiembro;
import com.boxfit.api.seguridad.Rol;
import com.boxfit.api.seguridad.UsuarioPrincipal;
import com.boxfit.api.usuario.EntidadUsuario;
import com.boxfit.api.usuario.RepositorioUsuario;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ServicioMiembro {

    private final RepositorioMiembro repositorioMiembro;
    private final RepositorioUsuario repositorioUsuario;
    private final PasswordEncoder encriptadorContrasena;
    private final RepositorioLogroMiembro repositorioLogroMiembro;
    private final String contrasenaPorDefecto;

    public ServicioMiembro(RepositorioMiembro repositorioMiembro,
                            RepositorioUsuario repositorioUsuario,
                            PasswordEncoder encriptadorContrasena,
                            RepositorioLogroMiembro repositorioLogroMiembro,
                            @Value("${miembro.contrasena-por-defecto:boxfit2026}") String contrasenaPorDefecto) {
        this.repositorioMiembro = repositorioMiembro;
        this.repositorioUsuario = repositorioUsuario;
        this.encriptadorContrasena = encriptadorContrasena;
        this.repositorioLogroMiembro = repositorioLogroMiembro;
        this.contrasenaPorDefecto = contrasenaPorDefecto;
    }

    public List<RespuestaMiembro> listarMiembros(String busqueda) {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();
        List<EntidadMiembro> miembros;

        if (busqueda != null && !busqueda.isBlank()) {
            miembros = repositorioMiembro
                    .findByGimnasioIdAndNombreContainingIgnoreCaseOrApellidoContainingIgnoreCase(
                            gimnasioId, busqueda, busqueda);
        } else {
            miembros = repositorioMiembro.findByGimnasioIdAndActivoTrue(gimnasioId);
        }

        return miembros.stream().map(RespuestaMiembro::desdeEntidad).toList();
    }

    public RespuestaMiembro obtenerMiembro(UUID id) {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();
        EntidadMiembro miembro = repositorioMiembro.findByIdAndGimnasioId(id, gimnasioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Miembro no encontrado"));
        return RespuestaMiembro.desdeEntidad(miembro);
    }

    @Transactional
    public RespuestaMiembro crearMiembro(SolicitudCrearMiembro solicitud) {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();

        EntidadMiembro miembro = new EntidadMiembro();
        miembro.setGimnasioId(gimnasioId);
        miembro.setNombre(solicitud.getNombre());
        miembro.setApellido(solicitud.getApellido());
        miembro.setCorreo(solicitud.getCorreo());
        miembro.setTelefono(solicitud.getTelefono());
        miembro.setFechaIngreso(solicitud.getFechaIngreso());
        miembro.setFechaNacimiento(solicitud.getFechaNacimiento());
        miembro.setFechaExpiracionMembresia(solicitud.getFechaExpiracionMembresia());
        miembro.setPlanMembresia(solicitud.getPlanMembresia() != null ? solicitud.getPlanMembresia() : "MENSUAL");
        miembro.setActivo(true);

        EntidadMiembro guardado = repositorioMiembro.save(miembro);

        String correoUsuario = solicitud.getCorreo() != null ? solicitud.getCorreo() : guardado.getNombre().toLowerCase() + "@boxfit.temp";

        if (repositorioUsuario.existsByCorreo(correoUsuario)) {
            throw new RuntimeException("Ya existe un usuario con el correo " + correoUsuario);
        }

        String contrasena = solicitud.getContrasena() != null && !solicitud.getContrasena().isBlank()
                ? solicitud.getContrasena()
                : contrasenaPorDefecto;
        EntidadUsuario usuario = new EntidadUsuario();
        usuario.setGimnasioId(gimnasioId);
        usuario.setCorreo(correoUsuario);
        usuario.setContrasenaHash(encriptadorContrasena.encode(contrasena));
        usuario.setRol(Rol.MIEMBRO);
        usuario.setActivo(true);
        usuario = repositorioUsuario.save(usuario);
        guardado.setUsuarioId(usuario.getId());
        guardado = repositorioMiembro.save(guardado);

        RespuestaMiembro respuesta = RespuestaMiembro.desdeEntidad(guardado);
        respuesta.setContrasenaGenerada(contrasena);
        return respuesta;
    }

    public RespuestaMiembro actualizarMiembro(UUID id, SolicitudActualizarMiembro solicitud) {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();
        EntidadMiembro miembro = repositorioMiembro.findByIdAndGimnasioId(id, gimnasioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Miembro no encontrado"));

        miembro.setNombre(solicitud.getNombre());
        miembro.setApellido(solicitud.getApellido());
        miembro.setCorreo(solicitud.getCorreo());
        miembro.setTelefono(solicitud.getTelefono());
        miembro.setFechaIngreso(solicitud.getFechaIngreso());
        miembro.setFechaNacimiento(solicitud.getFechaNacimiento());
        miembro.setFechaExpiracionMembresia(solicitud.getFechaExpiracionMembresia());
        if (solicitud.getPlanMembresia() != null) miembro.setPlanMembresia(solicitud.getPlanMembresia());

        EntidadMiembro actualizado = repositorioMiembro.save(miembro);
        return RespuestaMiembro.desdeEntidad(actualizado);
    }

    public void desactivarMiembro(UUID id) {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();
        EntidadMiembro miembro = repositorioMiembro.findByIdAndGimnasioId(id, gimnasioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Miembro no encontrado"));
        miembro.setActivo(false);
        repositorioMiembro.save(miembro);
    }

    public RespuestaDashboardMiembro obtenerDashboardMiembro() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        UsuarioPrincipal principal = (UsuarioPrincipal) auth.getPrincipal();

        EntidadMiembro miembro = repositorioMiembro.findAll().stream()
                .filter(m -> m.getUsuarioId() != null && m.getUsuarioId().equals(principal.getId()))
                .findFirst()
                .orElseThrow(() -> new RecursoNoEncontradoException("Miembro no encontrado"));

        RespuestaDashboardMiembro dashboard = new RespuestaDashboardMiembro();
        dashboard.setNombre(miembro.getNombre());
        dashboard.setRachaActual(miembro.getRachaActual());
        dashboard.setScore(miembro.getScoreRiesgo());
        dashboard.setNivel(miembro.getNivel());
        dashboard.setBadges((int) repositorioLogroMiembro.findByMiembroId(miembro.getId()).size());

        return dashboard;
    }
}
