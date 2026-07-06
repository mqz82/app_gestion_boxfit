package com.boxfit.api.miembro;

import com.boxfit.api.comun.ManejadorGlobalExcepciones.RecursoNoEncontradoException;
import com.boxfit.api.credito.RepositorioMovimientoCredito;
import com.boxfit.api.gimnasio.ContextoGimnasio;
import com.boxfit.api.gimnasio.EntidadGimnasio;
import com.boxfit.api.gimnasio.RepositorioGimnasio;
import com.boxfit.api.afiliacion.EntidadAfiliacionGimnasio;
import com.boxfit.api.afiliacion.RepositorioAfiliacionGimnasio;
import com.boxfit.api.licencia.ServicioLicenciaSaaS;
import com.boxfit.api.logro.RepositorioLogroMiembro;
import com.boxfit.api.membresia.EntidadMembresia;
import com.boxfit.api.persona.EntidadPersona;
import com.boxfit.api.persona.RepositorioPersona;
import com.boxfit.api.membresia.IServicioMembresia;
import com.boxfit.api.membresia.dto.RespuestaMembresia;
import com.boxfit.api.membresia.dto.SolicitudCrearMembresia;
import com.boxfit.api.miembro.dto.*;
import com.boxfit.api.notificacion.ServicioNotificacion;
import com.boxfit.api.pago.RepositorioPago;
import com.boxfit.api.plan.EntidadPlan;
import com.boxfit.api.plan.RepositorioPlan;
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

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class ServicioMiembro implements IServicioMiembro {

    private final RepositorioMiembro repositorioMiembro;
    private final RepositorioUsuario repositorioUsuario;
    private final RepositorioPersona repositorioPersona;
    private final RepositorioAfiliacionGimnasio repositorioAfiliacionGimnasio;
    private final PasswordEncoder encriptadorContrasena;
    private final RepositorioLogroMiembro repositorioLogroMiembro;
    private final RepositorioPlan repositorioPlan;
    private final RepositorioGimnasio repositorioGimnasio;
    private final ServicioNotificacion servicioNotificacion;
    private final RepositorioPago repositorioPago;
    private final RepositorioMovimientoCredito repositorioMovimientoCredito;
    final IServicioMembresia servicioMembresia;
    private final ServicioLicenciaSaaS servicioLicenciaSaaS;
    private final String contrasenaPorDefecto;

    public ServicioMiembro(RepositorioMiembro repositorioMiembro,
                           RepositorioUsuario repositorioUsuario,
                           RepositorioPersona repositorioPersona,
                           RepositorioAfiliacionGimnasio repositorioAfiliacionGimnasio,
                           PasswordEncoder encriptadorContrasena,
                           RepositorioLogroMiembro repositorioLogroMiembro,
                           RepositorioPlan repositorioPlan,
                           RepositorioGimnasio repositorioGimnasio,
                           IServicioMembresia servicioMembresia,
                           ServicioNotificacion servicioNotificacion,
                           RepositorioPago repositorioPago,
                           RepositorioMovimientoCredito repositorioMovimientoCredito,
                           ServicioLicenciaSaaS servicioLicenciaSaaS,
                           @Value("${miembro.contrasena-por-defecto:boxfit2026}") String contrasenaPorDefecto) {
        this.repositorioMiembro = repositorioMiembro;
        this.repositorioUsuario = repositorioUsuario;
        this.repositorioPersona = repositorioPersona;
        this.repositorioAfiliacionGimnasio = repositorioAfiliacionGimnasio;
        this.encriptadorContrasena = encriptadorContrasena;
        this.repositorioLogroMiembro = repositorioLogroMiembro;
        this.repositorioPlan = repositorioPlan;
        this.repositorioGimnasio = repositorioGimnasio;
        this.servicioMembresia = servicioMembresia;
        this.servicioNotificacion = servicioNotificacion;
        this.repositorioPago = repositorioPago;
        this.repositorioMovimientoCredito = repositorioMovimientoCredito;
        this.servicioLicenciaSaaS = servicioLicenciaSaaS;
        this.contrasenaPorDefecto = contrasenaPorDefecto;
    }

    public List<RespuestaMiembro> listarMiembros(String busqueda, String filtro) {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();
        List<EntidadMiembro> miembros;

        if ("MOROSOS".equals(filtro)) {
            List<UUID> idsMorosos = repositorioPago.findByGimnasioIdAndEstadoIn(gimnasioId, List.of("PENDIENTE", "VENCIDO", "RECHAZADO"))
                    .stream().map(p -> p.getMiembroId()).distinct().toList();
            miembros = repositorioMiembro.findAllById(idsMorosos);
        } else if ("VENCIMIENTOS_7".equals(filtro)) {
            return listarVencimientos(7);
        } else if ("VENCIMIENTOS_30".equals(filtro)) {
            return listarVencimientos(30);
        } else {
            if (busqueda != null && !busqueda.isBlank()) {
                miembros = repositorioMiembro.buscarPorNombreCorreo(gimnasioId, busqueda);
            } else {
                miembros = repositorioMiembro.findByGimnasioIdAndActivoTrue(gimnasioId);
            }
        }

        return miembros.stream().map(m -> {
            EntidadPersona persona = cargarPersona(m.getPersonaId());
            RespuestaMiembro r = RespuestaMiembro.desdeEntidad(m, persona);
            repositorioPago.findByMiembroIdOrderByFechaDesc(m.getId()).stream().findFirst().ifPresent(p -> {
                r.setUltimoPagoFecha(p.getFecha());
                r.setUltimoPagoEstado(p.getEstado());
            });
            return r;
        }).toList();
    }

    public RespuestaMiembro obtenerMiembro(UUID id) {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();
        EntidadMiembro miembro = repositorioMiembro.findByIdAndGimnasioId(id, gimnasioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Miembro no encontrado"));
        EntidadPersona persona = cargarPersona(miembro.getPersonaId());
        return RespuestaMiembro.desdeEntidad(miembro, persona);
    }

    @Transactional
    public RespuestaMiembro crearMiembro(SolicitudCrearMiembro solicitud) {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();

        EntidadGimnasio gimnasio = repositorioGimnasio.findById(gimnasioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Gimnasio no encontrado"));

        if (!servicioLicenciaSaaS.puedeOperar(gimnasioId)) {
            throw new RuntimeException("Tu licencia ha expirado o el gimnasio esta suspendido. Contacta para renovar tu plan.");
        }

        long miembrosActivos = repositorioMiembro.countByGimnasioIdAndActivoTrue(gimnasioId);
        int limiteMiembros = servicioLicenciaSaaS.limiteMiembros(gimnasioId);
        if (miembrosActivos >= limiteMiembros) {
            throw new RuntimeException("Has alcanzado el limite de miembros de tu plan ("
                    + limiteMiembros + "). Upgradea a Pro o Premium para mas miembros.");
        }

        EntidadMiembro miembro = new EntidadMiembro();
        miembro.setGimnasioId(gimnasioId);
        miembro.setFechaIngreso(solicitud.getFechaIngreso());
        miembro.setActivo(true);

        String correoUsuario = solicitud.getCorreo() != null ? solicitud.getCorreo()
                : solicitud.getNombre().toLowerCase() + "@boxfit.temp";

        if (repositorioPersona.existsByCorreo(correoUsuario)) {
            throw new RuntimeException("Ya existe una persona con el correo " + correoUsuario);
        }

        String contrasena = solicitud.getContrasena() != null && !solicitud.getContrasena().isBlank()
                ? solicitud.getContrasena()
                : contrasenaPorDefecto;

        // Crear persona y afiliación para el nuevo modelo
        EntidadPersona persona = crearOActualizarPersona(
                solicitud.getCorreo(), solicitud.getNombre(), solicitud.getApellido(), solicitud.getApellidoMaterno(),
                solicitud.getTelefono(), solicitud.getFechaNacimiento());

        EntidadAfiliacionGimnasio afiliacion = new EntidadAfiliacionGimnasio();
        afiliacion.setPersonaId(persona.getId());
        afiliacion.setGimnasioId(gimnasioId);
        afiliacion.setRol(Rol.MIEMBRO);
        afiliacion.setActivo(true);
        afiliacion = repositorioAfiliacionGimnasio.save(afiliacion);

        EntidadUsuario usuario = new EntidadUsuario();
        usuario.setPersonaId(persona.getId());
        usuario.setContrasenaHash(encriptadorContrasena.encode(contrasena));
        usuario.setActivo(true);
        usuario = repositorioUsuario.save(usuario);

        miembro.setUsuarioId(usuario.getId());
        miembro.setPersonaId(persona.getId());
        miembro.setAfiliacionId(afiliacion.getId());
        EntidadMiembro guardado = repositorioMiembro.save(miembro);

        EntidadPersona personaCreada = cargarPersona(guardado.getPersonaId());
        RespuestaMiembro respuesta = RespuestaMiembro.desdeEntidad(guardado, personaCreada);
        respuesta.setContrasenaGenerada(contrasena);
        return respuesta;
    }

    public RespuestaMiembro actualizarMiembro(UUID id, SolicitudActualizarMiembro solicitud) {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();
        EntidadMiembro miembro = repositorioMiembro.findByIdAndGimnasioId(id, gimnasioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Miembro no encontrado"));

        miembro.setFechaIngreso(solicitud.getFechaIngreso());

        // Sincronizar datos personales en la entidad persona
        if (miembro.getPersonaId() != null) {
            EntidadPersona persona = repositorioPersona.findById(miembro.getPersonaId()).orElse(null);
            if (persona != null) {
                persona.setNombre(solicitud.getNombre());
                persona.setApellidoPaterno(solicitud.getApellido());
                persona.setApellidoMaterno(solicitud.getApellidoMaterno());
                persona.setTelefono(solicitud.getTelefono());
                persona.setFechaNacimiento(solicitud.getFechaNacimiento());
                repositorioPersona.save(persona);
            }
        }

        EntidadMiembro actualizado = repositorioMiembro.save(miembro);
        EntidadPersona personaActualizada = cargarPersona(actualizado.getPersonaId());
        return RespuestaMiembro.desdeEntidad(actualizado, personaActualizada);
    }

    public void desactivarMiembro(UUID id) {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();
        EntidadMiembro miembro = repositorioMiembro.findByIdAndGimnasioId(id, gimnasioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Miembro no encontrado"));
        miembro.setActivo(false);
        repositorioMiembro.save(miembro);
    }

    @Transactional
    public RespuestaMembresiaMiembro activarMembresia(UUID miembroId, SolicitudActivarMembresia solicitud) {
        SolicitudCrearMembresia sol = new SolicitudCrearMembresia();
        sol.setPlanId(solicitud.getPlanId());
        sol.setFechaInicio(solicitud.getFechaActivacion());
        RespuestaMembresia r = servicioMembresia.crearMembresia(miembroId, sol);

        RespuestaMembresiaMiembro respuesta = new RespuestaMembresiaMiembro();
        respuesta.setPlanId(r.getPlanId());
        respuesta.setPlanNombre(r.getPlanNombre());
        respuesta.setClasesPorMes(r.getClasesIncluidas());
        respuesta.setClasesConsumidas(r.getClasesConsumidas());
        respuesta.setClasesRestantes(r.isIlimitada() ? Integer.MAX_VALUE : r.getClasesRestantes());
        respuesta.setFechaActivacion(r.getFechaInicio());
        respuesta.setFechaExpiracion(r.getFechaFin());
        respuesta.setActiva(r.isActiva());
        return respuesta;
    }

    public RespuestaMembresiaMiembro obtenerMembresia(UUID miembroId) {
        RespuestaMembresia r = servicioMembresia.obtenerMembresiaRespuesta(miembroId);
        if (r == null) return null;

        RespuestaMembresiaMiembro respuesta = new RespuestaMembresiaMiembro();
        respuesta.setPlanId(r.getPlanId());
        respuesta.setPlanNombre(r.getPlanNombre());
        respuesta.setClasesPorMes(r.getClasesIncluidas());
        respuesta.setClasesConsumidas(r.getClasesConsumidas());
        respuesta.setClasesRestantes(r.isIlimitada() ? Integer.MAX_VALUE : r.getClasesRestantes());
        respuesta.setFechaActivacion(r.getFechaInicio());
        respuesta.setFechaExpiracion(r.getFechaFin());
        respuesta.setActiva(r.isActiva());
        return respuesta;
    }

    public RespuestaDashboardMiembro obtenerDashboardMiembro() {
        EntidadMiembro miembro = obtenerMiembroActual();
        EntidadPersona persona = cargarPersona(miembro.getPersonaId());

        RespuestaDashboardMiembro dashboard = new RespuestaDashboardMiembro();
        dashboard.setNombre(persona != null ? persona.getNombreCompleto() : "Miembro");
        dashboard.setRachaActual(miembro.getRachaActual());
        dashboard.setScore(miembro.getScoreRiesgo());
        dashboard.setNivel(miembro.getNivel());

        dashboard.setBadges((int) repositorioLogroMiembro.countByMiembroId(miembro.getId()));

        Optional<EntidadMembresia> optMembresia = servicioMembresia.obtenerMembresiaVigente(miembro.getId());
        if (optMembresia.isPresent()) {
            EntidadMembresia membresia = optMembresia.get();
            dashboard.setFechaExpiracion(membresia.getFechaFin());
            dashboard.setMembresiaActiva(membresia.isActiva());
            dashboard.setDiasParaVencimiento(ChronoUnit.DAYS.between(LocalDate.now(), membresia.getFechaFin()));

            repositorioPlan.findByIdAndGimnasioId(membresia.getPlanId(), miembro.getGimnasioId())
                    .ifPresent(plan -> {
                        dashboard.setPlanNombre(plan.getNombre());
                        dashboard.setClasesPorMes(plan.getClasesPorMes());
                        dashboard.setClasesConsumidas(membresia.getClasesConsumidas());
                        dashboard.setClasesRestantes(plan.isEsIlimitado()
                                ? Integer.MAX_VALUE
                                : Math.max(0, plan.getClasesPorMes() - membresia.getClasesConsumidas()));
                    });
        }

        repositorioPago.findByMiembroIdOrderByFechaDesc(miembro.getId()).stream().findFirst()
                .ifPresent(p -> dashboard.setEstadoUltimoPago(p.getEstado()));

        dashboard.setCreditos(repositorioMovimientoCredito.sumarCreditosPorMiembro(miembro.getId()));

        return dashboard;
    }

    @Override
    public EntidadMiembro obtenerMiembroActual() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        UsuarioPrincipal principal = (UsuarioPrincipal) auth.getPrincipal();
        return repositorioMiembro.findByUsuarioIdAndGimnasioId(principal.getId(), principal.getGimnasioId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Miembro no encontrado"));
    }

    @Override
    public Optional<EntidadMembresia> obtenerMembresiaVigenteMiembroActual() {
        EntidadMiembro miembro = obtenerMiembroActual();
        return servicioMembresia.obtenerMembresiaVigente(miembro.getId());
    }

    public void solicitarPlan(UUID planId) {
        EntidadMiembro miembro = obtenerMiembroActual();
        EntidadPlan plan = repositorioPlan.findByIdAndGimnasioId(planId, miembro.getGimnasioId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Plan no encontrado"));

        List<EntidadAfiliacionGimnasio> duenos = repositorioAfiliacionGimnasio
                .findByGimnasioIdAndRolIn(miembro.getGimnasioId(), List.of(Rol.DUENO));
        if (duenos.isEmpty()) {
            throw new RecursoNoEncontradoException("Dueño del gimnasio no encontrado");
        }

        EntidadAfiliacionGimnasio dueno = duenos.get(0);
        EntidadPersona personaDueno = repositorioPersona.findById(dueno.getPersonaId()).orElse(null);
        if (personaDueno == null || personaDueno.getCorreo() == null) {
            throw new RecursoNoEncontradoException("Dueño del gimnasio no encontrado");
        }

        String asunto = "Solicitud de nuevo plan";
        EntidadPersona persona = cargarPersona(miembro.getPersonaId());
        String nombreCompleto = persona != null ? persona.getNombreCompleto() : "Miembro";
        String mensaje = String.format("El miembro %s ha solicitado el plan '%s'.",
                nombreCompleto, plan.getNombre());

        servicioNotificacion.enviarEmail(personaDueno.getCorreo(), asunto, mensaje);
    }

    public List<RespuestaMiembro> listarVencimientos(int rango) {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();
        LocalDate hoy = LocalDate.now();
        LocalDate fechaLimite = hoy.plusDays(rango);

        List<EntidadMiembro> miembros = repositorioMiembro.findByGimnasioIdAndActivoTrue(gimnasioId);
        return miembros.stream()
                .filter(m -> {
                    Optional<EntidadMembresia> membresia = servicioMembresia.obtenerMembresiaVigente(m.getId());
                    return membresia.isPresent() &&
                            !membresia.get().getFechaFin().isAfter(fechaLimite) &&
                            membresia.get().getFechaFin().isAfter(hoy.minusDays(1));
                })
                .map(m -> RespuestaMiembro.desdeEntidad(m, cargarPersona(m.getPersonaId())))
                .toList();
    }

    private EntidadPersona cargarPersona(UUID personaId) {
        if (personaId == null) return null;
        return repositorioPersona.findById(personaId).orElse(null);
    }

    private EntidadPersona crearOActualizarPersona(String correo, String nombre, String apellido,
                                                    String apellidoMaterno, String telefono,
                                                    LocalDate fechaNacimiento) {
        if (correo == null || correo.isBlank()) {
            EntidadPersona persona = new EntidadPersona();
            persona.setNombre(nombre);
            persona.setApellidoPaterno(apellido != null ? apellido : "Por completar");
            persona.setApellidoMaterno(apellidoMaterno);
            persona.setCorreo((nombre != null ? nombre.toLowerCase() : "usuario") + "@boxfit.temp");
            persona.setTelefono(telefono);
            persona.setFechaNacimiento(fechaNacimiento);
            return repositorioPersona.save(persona);
        }

        EntidadPersona persona = repositorioPersona.findByCorreo(correo).orElse(new EntidadPersona());
        persona.setCorreo(correo);
        persona.setNombre(nombre);
        persona.setApellidoPaterno(apellido != null ? apellido : "Por completar");
        persona.setApellidoMaterno(apellidoMaterno);
        persona.setTelefono(telefono);
        persona.setFechaNacimiento(fechaNacimiento);
        return repositorioPersona.save(persona);
    }
}
