package com.boxfit.api.autenticacion;

import com.boxfit.api.afiliacion.EntidadAfiliacionGimnasio;
import com.boxfit.api.afiliacion.RepositorioAfiliacionGimnasio;
import com.boxfit.api.autenticacion.dto.RespuestaLogin;
import com.boxfit.api.autenticacion.dto.SolicitudLogin;
import com.boxfit.api.autenticacion.dto.SolicitudRegistroGimnasio;
import com.boxfit.api.autenticacion.dto.SolicitudSeleccionarAfiliacion;
import com.boxfit.api.gimnasio.EntidadGimnasio;
import com.boxfit.api.gimnasio.RepositorioGimnasio;
import com.boxfit.api.licencia.ServicioLicenciaSaaS;
import com.boxfit.api.persona.EntidadPersona;
import com.boxfit.api.persona.RepositorioPersona;
import com.boxfit.api.planessaas.EntidadPlanSaaS;
import com.boxfit.api.planessaas.RepositorioPlanSaaS;
import com.boxfit.api.seguridad.ProveedorJwt;
import com.boxfit.api.seguridad.Rol;
import com.boxfit.api.usuario.EntidadUsuario;
import com.boxfit.api.usuario.RepositorioUsuario;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
public class ServicioAutenticacion {

    private final RepositorioUsuario repositorioUsuario;
    private final RepositorioPersona repositorioPersona;
    private final RepositorioAfiliacionGimnasio repositorioAfiliacionGimnasio;
    private final RepositorioGimnasio repositorioGimnasio;
    private final RepositorioPlanSaaS repositorioPlanSaaS;
    private final ProveedorJwt proveedorJwt;
    private final PasswordEncoder encriptadorContrasena;
    private final ServicioLicenciaSaaS servicioLicenciaSaaS;

    public ServicioAutenticacion(RepositorioUsuario repositorioUsuario,
                                  RepositorioPersona repositorioPersona,
                                  RepositorioAfiliacionGimnasio repositorioAfiliacionGimnasio,
                                  RepositorioGimnasio repositorioGimnasio,
                                  RepositorioPlanSaaS repositorioPlanSaaS,
                                  ProveedorJwt proveedorJwt,
                                  PasswordEncoder encriptadorContrasena,
                                  ServicioLicenciaSaaS servicioLicenciaSaaS) {
        this.repositorioUsuario = repositorioUsuario;
        this.repositorioPersona = repositorioPersona;
        this.repositorioAfiliacionGimnasio = repositorioAfiliacionGimnasio;
        this.repositorioGimnasio = repositorioGimnasio;
        this.repositorioPlanSaaS = repositorioPlanSaaS;
        this.proveedorJwt = proveedorJwt;
        this.encriptadorContrasena = encriptadorContrasena;
        this.servicioLicenciaSaaS = servicioLicenciaSaaS;
    }

    public RespuestaLogin iniciarSesion(SolicitudLogin solicitud) {
        EntidadPersona persona = repositorioPersona.findByCorreo(solicitud.getCorreo())
                .orElseThrow(() -> new BadCredentialsException("Credenciales invalidas"));

        EntidadUsuario usuario = repositorioUsuario.findByPersonaId(persona.getId())
                .orElseThrow(() -> new BadCredentialsException("Credenciales invalidas"));

        if (!encriptadorContrasena.matches(solicitud.getContrasena(), usuario.getContrasenaHash())) {
            throw new BadCredentialsException("Credenciales invalidas");
        }

        if (!usuario.isActivo()) {
            throw new BadCredentialsException("Usuario desactivado");
        }

        if (usuario.isEsSuperAdmin()) {
            String token = proveedorJwt.generarToken(
                    null, persona.getId(), usuario.getId(), Rol.SUPER_ADMIN, null);
            return new RespuestaLogin(token, Rol.SUPER_ADMIN.name(), persona.getNombreCompleto());
        }

        List<EntidadAfiliacionGimnasio> afiliacionesActivas = repositorioAfiliacionGimnasio
                .findByPersonaIdAndActivoTrue(persona.getId());

        // Usuario sin afiliaciones activas
        if (afiliacionesActivas.isEmpty()) {
            throw new BadCredentialsException("Usuario sin gimnasio asignado");
        }

        // Una sola afiliación: emitir token directamente
        if (afiliacionesActivas.size() == 1) {
            EntidadAfiliacionGimnasio afiliacion = afiliacionesActivas.get(0);
            if (!servicioLicenciaSaaS.puedeOperar(afiliacion.getGimnasioId())) {
                throw new BadCredentialsException("Gimnasio suspendido o licencia vencida. Contacta a soporte.");
            }
            String token = proveedorJwt.generarToken(
                    afiliacion.getId(), persona.getId(), usuario.getId(),
                    afiliacion.getRol(), afiliacion.getGimnasioId());
            return new RespuestaLogin(token, afiliacion.getRol().name(), persona.getNombreCompleto());
        }

        // Múltiples afiliaciones: devolver lista para selección
        List<RespuestaLogin.AfiliacionResumen> resumen = afiliacionesActivas.stream()
                .map(a -> {
                    EntidadGimnasio g = repositorioGimnasio.findById(a.getGimnasioId()).orElse(null);
                    String nombreGimnasio = g != null ? g.getNombre() : "Gimnasio";
                    return new RespuestaLogin.AfiliacionResumen(
                            a.getId().toString(), a.getGimnasioId().toString(), nombreGimnasio, a.getRol().name());
                })
                .toList();

        return new RespuestaLogin(null, null, persona.getNombreCompleto(), resumen);
    }

    @Transactional
    public RespuestaLogin registrarGimnasio(SolicitudRegistroGimnasio solicitud) {
        if (repositorioPersona.existsByCorreo(solicitud.getEmail())) {
            throw new RuntimeException("Ya existe un usuario con el correo " + solicitud.getEmail());
        }

        if (solicitud.getContrasena() == null || solicitud.getContrasena().length() < 6) {
            throw new RuntimeException("La contrasena debe tener al menos 6 caracteres");
        }

        EntidadPlanSaaS plan = repositorioPlanSaaS.findById(solicitud.getPlanSaaSId())
                .orElseThrow(() -> new RuntimeException("Plan SaaS no encontrado"));

        EntidadGimnasio gimnasio = new EntidadGimnasio();
        gimnasio.setNombre(solicitud.getNombreGimnasio());
        gimnasio.setEmailContacto(solicitud.getEmail());
        gimnasio.setTelefono(solicitud.getTelefono());
        gimnasio.setPlanSaaS(plan);
        gimnasio.setPlan(plan.getCodigo());
        gimnasio.setFechaTrialExpiracion(LocalDate.now().plusDays(14));
        gimnasio.setLimiteMiembros(plan.getLimiteMiembros());
        if (solicitud.getColorPrimario() != null) gimnasio.setColorPrimario(solicitud.getColorPrimario());
        if (solicitud.getColorSecundario() != null) gimnasio.setColorSecundario(solicitud.getColorSecundario());
        gimnasio = repositorioGimnasio.save(gimnasio);

        EntidadPersona persona = new EntidadPersona();
        persona.setCorreo(solicitud.getEmail());
        persona.setNombre(solicitud.getNombre() != null && !solicitud.getNombre().isBlank()
                ? solicitud.getNombre() : SPLIT_PART(solicitud.getEmail(), '@', 0));
        persona.setApellidoPaterno(solicitud.getApellidoPaterno() != null && !solicitud.getApellidoPaterno().isBlank()
                ? solicitud.getApellidoPaterno() : "Por completar");
        persona.setApellidoMaterno(solicitud.getApellidoMaterno());
        persona.setTelefono(solicitud.getTelefono());
        persona = repositorioPersona.save(persona);

        EntidadUsuario usuario = new EntidadUsuario();
        usuario.setPersonaId(persona.getId());
        usuario.setContrasenaHash(encriptadorContrasena.encode(solicitud.getContrasena()));
        usuario.setActivo(true);
        usuario = repositorioUsuario.save(usuario);

        EntidadAfiliacionGimnasio afiliacion = new EntidadAfiliacionGimnasio();
        afiliacion.setPersonaId(persona.getId());
        afiliacion.setGimnasioId(gimnasio.getId());
        afiliacion.setRol(Rol.DUENO);
        afiliacion.setActivo(true);
        afiliacion = repositorioAfiliacionGimnasio.save(afiliacion);

        String token = proveedorJwt.generarToken(
                afiliacion.getId(), persona.getId(), usuario.getId(), Rol.DUENO, gimnasio.getId());
        return new RespuestaLogin(token, Rol.DUENO.name(), persona.getNombreCompleto());
    }

    public RespuestaLogin seleccionarAfiliacion(SolicitudSeleccionarAfiliacion solicitud) {
        UUID afiliacionId = UUID.fromString(solicitud.getAfiliacionId());
        EntidadAfiliacionGimnasio afiliacion = repositorioAfiliacionGimnasio.findById(afiliacionId)
                .orElseThrow(() -> new BadCredentialsException("Afiliación no encontrada"));

        EntidadPersona persona = repositorioPersona.findById(afiliacion.getPersonaId())
                .orElseThrow(() -> new BadCredentialsException("Persona no encontrada"));

        EntidadUsuario usuario = repositorioUsuario.findByPersonaId(persona.getId())
                .orElseThrow(() -> new BadCredentialsException("Usuario no encontrado"));

        if (!usuario.isActivo() || !afiliacion.isActivo()) {
            throw new BadCredentialsException("Cuenta o afiliación inactiva");
        }

        if (!servicioLicenciaSaaS.puedeOperar(afiliacion.getGimnasioId())) {
            throw new BadCredentialsException("Gimnasio suspendido o licencia vencida. Contacta a soporte.");
        }

        String token = proveedorJwt.generarToken(
                afiliacion.getId(), persona.getId(), usuario.getId(),
                afiliacion.getRol(), afiliacion.getGimnasioId());
        return new RespuestaLogin(token, afiliacion.getRol().name(), persona.getNombreCompleto());
    }

    private static String SPLIT_PART(String text, char delimiter, int part) {
        if (text == null || text.isEmpty()) return "";
        int at = text.indexOf(delimiter);
        if (part == 0) {
            return at > 0 ? text.substring(0, at) : text;
        }
        return at >= 0 && at < text.length() - 1 ? text.substring(at + 1) : "";
    }
}
