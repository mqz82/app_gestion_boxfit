package com.boxfit.api.contacto;

import com.boxfit.api.afiliacion.EntidadAfiliacionGimnasio;
import com.boxfit.api.afiliacion.RepositorioAfiliacionGimnasio;
import com.boxfit.api.comun.ManejadorGlobalExcepciones.RecursoNoEncontradoException;
import com.boxfit.api.gimnasio.ContextoGimnasio;
import com.boxfit.api.miembro.EntidadMiembro;
import com.boxfit.api.miembro.ServicioMiembro;
import com.boxfit.api.notificacion.ServicioNotificacion;
import com.boxfit.api.persona.EntidadPersona;
import com.boxfit.api.persona.RepositorioPersona;
import com.boxfit.api.seguridad.Rol;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ServicioContacto {

    private final RepositorioContactoMensaje repositorio;
    private final ServicioMiembro servicioMiembro;
    private final RepositorioAfiliacionGimnasio repositorioAfiliacionGimnasio;
    private final RepositorioPersona repositorioPersona;
    private final ServicioNotificacion servicioNotificacion;

    public ServicioContacto(RepositorioContactoMensaje repositorio,
                            ServicioMiembro servicioMiembro,
                            RepositorioAfiliacionGimnasio repositorioAfiliacionGimnasio,
                            RepositorioPersona repositorioPersona,
                            ServicioNotificacion servicioNotificacion) {
        this.repositorio = repositorio;
        this.servicioMiembro = servicioMiembro;
        this.repositorioAfiliacionGimnasio = repositorioAfiliacionGimnasio;
        this.repositorioPersona = repositorioPersona;
        this.servicioNotificacion = servicioNotificacion;
    }

    @Transactional
    public void enviarMensaje(String asunto, String mensaje) {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();
        EntidadMiembro miembro = servicioMiembro.obtenerMiembroActual();

        EntidadContactoMensaje entidad = new EntidadContactoMensaje();
        entidad.setGimnasioId(gimnasioId);
        entidad.setMiembroId(miembro.getId());
        entidad.setAsunto(asunto);
        entidad.setMensaje(mensaje);
        repositorio.save(entidad);

        EntidadPersona persona = repositorioPersona.findById(miembro.getPersonaId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Persona no encontrada"));
        String nombreCompleto = persona.getNombreCompleto();
        String correoMiembro = persona.getCorreo();

        List<EntidadAfiliacionGimnasio> duenos = repositorioAfiliacionGimnasio
                .findByGimnasioIdAndRolIn(gimnasioId, List.of(Rol.DUENO));
        for (EntidadAfiliacionGimnasio dueno : duenos) {
            EntidadPersona personaDueno = repositorioPersona.findById(dueno.getPersonaId()).orElse(null);
            if (personaDueno == null || personaDueno.getCorreo() == null) continue;
            servicioNotificacion.enviarEmail(
                    personaDueno.getCorreo(),
                    "Nuevo mensaje de contacto: " + asunto,
                    "Miembro: " + nombreCompleto +
                    "\nCorreo: " + (correoMiembro != null ? correoMiembro : "-") +
                    "\n\nMensaje:\n" + mensaje
            );
        }
    }

    public List<EntidadContactoMensaje> listarMensajes() {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();
        return repositorio.findByGimnasioIdOrderByCreadoEnDesc(gimnasioId);
    }

    @Transactional
    public void marcarLeido(UUID id) {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();
        EntidadContactoMensaje mensaje = repositorio.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Mensaje no encontrado"));
        if (!mensaje.getGimnasioId().equals(gimnasioId)) {
            throw new RecursoNoEncontradoException("Mensaje no encontrado");
        }
        mensaje.setLeido(true);
        repositorio.save(mensaje);
    }
}
