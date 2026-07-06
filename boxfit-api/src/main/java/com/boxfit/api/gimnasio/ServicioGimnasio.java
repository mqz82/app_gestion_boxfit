package com.boxfit.api.gimnasio;

import com.boxfit.api.comun.ManejadorGlobalExcepciones.RecursoNoEncontradoException;
import com.boxfit.api.gimnasio.dto.RespuestaGimnasio;
import com.boxfit.api.gimnasio.dto.RespuestaSeleccionGimnasio;
import com.boxfit.api.gimnasio.dto.SolicitudCrearGimnasio;
import com.boxfit.api.afiliacion.EntidadAfiliacionGimnasio;
import com.boxfit.api.afiliacion.RepositorioAfiliacionGimnasio;
import com.boxfit.api.persona.EntidadPersona;
import com.boxfit.api.persona.RepositorioPersona;
import com.boxfit.api.planessaas.EntidadPlanSaaS;
import com.boxfit.api.planessaas.RepositorioPlanSaaS;
import com.boxfit.api.seguridad.ProveedorJwt;
import com.boxfit.api.seguridad.Rol;
import com.boxfit.api.seguridad.UsuarioPrincipal;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
public class ServicioGimnasio {

    private final RepositorioGimnasio repositorioGimnasio;
    private final RepositorioPlanSaaS repositorioPlanSaaS;
    private final RepositorioPersona repositorioPersona;
    private final RepositorioAfiliacionGimnasio repositorioAfiliacionGimnasio;
    private final ProveedorJwt proveedorJwt;
    private final String uploadDir;

    public ServicioGimnasio(RepositorioGimnasio repositorioGimnasio,
                            RepositorioPlanSaaS repositorioPlanSaaS,
                            RepositorioPersona repositorioPersona,
                            RepositorioAfiliacionGimnasio repositorioAfiliacionGimnasio,
                            ProveedorJwt proveedorJwt,
                            @Value("${boxfit.upload.dir:uploads/logos}") String uploadDir) {
        this.repositorioGimnasio = repositorioGimnasio;
        this.repositorioPlanSaaS = repositorioPlanSaaS;
        this.repositorioPersona = repositorioPersona;
        this.repositorioAfiliacionGimnasio = repositorioAfiliacionGimnasio;
        this.proveedorJwt = proveedorJwt;
        this.uploadDir = uploadDir;
    }

    @PostConstruct
    public void init() {
        try {
            Files.createDirectories(Paths.get(uploadDir));
        } catch (IOException e) {
            throw new RuntimeException("No se pudo crear el directorio de uploads", e);
        }
    }

    public List<RespuestaGimnasio> listarGimnasios() {
        return repositorioGimnasio.findByActivoTrue().stream()
                .map(RespuestaGimnasio::desdeEntidad).toList();
    }

    public RespuestaGimnasio crearGimnasio(SolicitudCrearGimnasio solicitud) {
        EntidadGimnasio gimnasio = new EntidadGimnasio();
        gimnasio.setNombre(solicitud.getNombre());
        gimnasio.setEmailContacto(solicitud.getEmailContacto());
        gimnasio.setTelefono(solicitud.getTelefono());
        aplicarPlanSaaS(gimnasio, solicitud.getPlanSaaSId());
        if (solicitud.getColorPrimario() != null) gimnasio.setColorPrimario(solicitud.getColorPrimario());
        if (solicitud.getColorSecundario() != null) gimnasio.setColorSecundario(solicitud.getColorSecundario());
        if (solicitud.getHorasCancelacionSinPenalizacion() != null) gimnasio.setHorasCancelacionSinPenalizacion(solicitud.getHorasCancelacionSinPenalizacion());
        if (solicitud.getUmbralStrikes() != null) gimnasio.setUmbralStrikes(solicitud.getUmbralStrikes());
        if (solicitud.getDireccion() != null) gimnasio.setDireccion(solicitud.getDireccion());
        gimnasio.setFechaTrialExpiracion(LocalDate.now().plusDays(14));
        return RespuestaGimnasio.desdeEntidad(repositorioGimnasio.save(gimnasio));
    }

    public RespuestaGimnasio actualizarGimnasio(UUID id, SolicitudCrearGimnasio solicitud) {
        EntidadGimnasio gimnasio = repositorioGimnasio.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Gimnasio no encontrado"));
        gimnasio.setNombre(solicitud.getNombre());
        gimnasio.setEmailContacto(solicitud.getEmailContacto());
        gimnasio.setTelefono(solicitud.getTelefono());
        if (solicitud.getPlanSaaSId() != null) {
            aplicarPlanSaaS(gimnasio, solicitud.getPlanSaaSId());
        }
        if (solicitud.getSuspendido() != null) {
            gimnasio.setSuspendido(solicitud.getSuspendido());
        }
        if (solicitud.getColorPrimario() != null) gimnasio.setColorPrimario(solicitud.getColorPrimario());
        if (solicitud.getColorSecundario() != null) gimnasio.setColorSecundario(solicitud.getColorSecundario());
        if (solicitud.getHorasCancelacionSinPenalizacion() != null) gimnasio.setHorasCancelacionSinPenalizacion(solicitud.getHorasCancelacionSinPenalizacion());
        if (solicitud.getUmbralStrikes() != null) gimnasio.setUmbralStrikes(solicitud.getUmbralStrikes());
        if (solicitud.getDireccion() != null) gimnasio.setDireccion(solicitud.getDireccion());
        return RespuestaGimnasio.desdeEntidad(repositorioGimnasio.save(gimnasio));
    }

    public RespuestaGimnasio obtenerMiGimnasio() {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();
        EntidadGimnasio gimnasio = repositorioGimnasio.findById(gimnasioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Gimnasio no encontrado"));
        return RespuestaGimnasio.desdeEntidad(gimnasio);
    }

    public RespuestaGimnasio actualizarMiGimnasio(SolicitudCrearGimnasio solicitud) {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();
        EntidadGimnasio gimnasio = repositorioGimnasio.findById(gimnasioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Gimnasio no encontrado"));
        gimnasio.setNombre(solicitud.getNombre());
        gimnasio.setEmailContacto(solicitud.getEmailContacto());
        gimnasio.setTelefono(solicitud.getTelefono());
        if (solicitud.getColorPrimario() != null) gimnasio.setColorPrimario(solicitud.getColorPrimario());
        if (solicitud.getColorSecundario() != null) gimnasio.setColorSecundario(solicitud.getColorSecundario());
        if (solicitud.getHorasCancelacionSinPenalizacion() != null) gimnasio.setHorasCancelacionSinPenalizacion(solicitud.getHorasCancelacionSinPenalizacion());
        if (solicitud.getUmbralStrikes() != null) gimnasio.setUmbralStrikes(solicitud.getUmbralStrikes());
        if (solicitud.getDireccion() != null) gimnasio.setDireccion(solicitud.getDireccion());
        return RespuestaGimnasio.desdeEntidad(repositorioGimnasio.save(gimnasio));
    }

    public RespuestaGimnasio subirLogo(MultipartFile archivo) {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();
        EntidadGimnasio gimnasio = repositorioGimnasio.findById(gimnasioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Gimnasio no encontrado"));

        if (archivo.isEmpty()) {
            throw new RuntimeException("El archivo esta vacio");
        }

        String contentType = archivo.getContentType();
        if (contentType == null || (!contentType.equals("image/png") && !contentType.equals("image/jpeg") && !contentType.equals("image/svg+xml"))) {
            throw new RuntimeException("Solo se permiten archivos PNG, JPG o SVG");
        }

        if (archivo.getSize() > 2 * 1024 * 1024) {
            throw new RuntimeException("El archivo no puede superar los 2MB");
        }

        String extension = switch (contentType) {
            case "image/png" -> ".png";
            case "image/svg+xml" -> ".svg";
            default -> ".jpg";
        };

        String nombreArchivo = "logo-" + gimnasioId + extension;
        try {
            Path ruta = Paths.get(uploadDir, nombreArchivo);
            Files.write(ruta, archivo.getBytes());
            gimnasio.setLogoUrl("/uploads/logos/" + nombreArchivo);
            return RespuestaGimnasio.desdeEntidad(repositorioGimnasio.save(gimnasio));
        } catch (IOException e) {
            throw new RuntimeException("Error al guardar el logo", e);
        }
    }

    public RespuestaSeleccionGimnasio seleccionarGimnasio(UUID gimnasioId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        UsuarioPrincipal principal = (UsuarioPrincipal) auth.getPrincipal();

        EntidadGimnasio gimnasio = repositorioGimnasio.findById(gimnasioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Gimnasio no encontrado"));

        EntidadPersona persona = repositorioPersona.findById(principal.getPersonaId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Persona no encontrada"));

        EntidadAfiliacionGimnasio afiliacion = repositorioAfiliacionGimnasio
                .findByPersonaIdAndGimnasioId(persona.getId(), gimnasioId)
                .orElseGet(() -> {
                    EntidadAfiliacionGimnasio nueva = new EntidadAfiliacionGimnasio();
                    nueva.setPersonaId(persona.getId());
                    nueva.setGimnasioId(gimnasioId);
                    nueva.setRol(Rol.DUENO);
                    nueva.setActivo(true);
                    return repositorioAfiliacionGimnasio.save(nueva);
                });

        String token = proveedorJwt.generarToken(
                afiliacion.getId(), persona.getId(), principal.getUsuarioId(), Rol.DUENO, gimnasioId);
        return new RespuestaSeleccionGimnasio(token);
    }

    public RespuestaGimnasio cambiarPlan(UUID id, UUID planSaaSId) {
        EntidadGimnasio gimnasio = repositorioGimnasio.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Gimnasio no encontrado"));
        aplicarPlanSaaS(gimnasio, planSaaSId);
        return RespuestaGimnasio.desdeEntidad(repositorioGimnasio.save(gimnasio));
    }

    public RespuestaGimnasio cambiarEstadoSuspendido(UUID id, boolean suspendido) {
        EntidadGimnasio gimnasio = repositorioGimnasio.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Gimnasio no encontrado"));
        gimnasio.setSuspendido(suspendido);
        return RespuestaGimnasio.desdeEntidad(repositorioGimnasio.save(gimnasio));
    }

    public RespuestaGimnasio actualizarFechaTrial(UUID id, LocalDate fechaTrialExpiracion) {
        EntidadGimnasio gimnasio = repositorioGimnasio.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Gimnasio no encontrado"));
        gimnasio.setFechaTrialExpiracion(fechaTrialExpiracion);
        return RespuestaGimnasio.desdeEntidad(repositorioGimnasio.save(gimnasio));
    }

    private void aplicarPlanSaaS(EntidadGimnasio gimnasio, UUID planSaaSId) {
        EntidadPlanSaaS plan = repositorioPlanSaaS.findById(planSaaSId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Plan SaaS no encontrado"));
        gimnasio.setPlanSaaS(plan);
        gimnasio.setPlan(plan.getCodigo());
        gimnasio.setLimiteMiembros(plan.getLimiteMiembros());
    }
}
