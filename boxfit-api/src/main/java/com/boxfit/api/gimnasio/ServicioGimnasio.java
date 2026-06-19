package com.boxfit.api.gimnasio;

import com.boxfit.api.comun.ManejadorGlobalExcepciones.RecursoNoEncontradoException;
import com.boxfit.api.gimnasio.dto.RespuestaGimnasio;
import com.boxfit.api.gimnasio.dto.RespuestaSeleccionGimnasio;
import com.boxfit.api.gimnasio.dto.SolicitudCrearGimnasio;
import com.boxfit.api.seguridad.ProveedorJwt;
import com.boxfit.api.seguridad.Rol;
import com.boxfit.api.seguridad.UsuarioPrincipal;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class ServicioGimnasio {

    private final RepositorioGimnasio repositorioGimnasio;
    private final ProveedorJwt proveedorJwt;

    public ServicioGimnasio(RepositorioGimnasio repositorioGimnasio, ProveedorJwt proveedorJwt) {
        this.repositorioGimnasio = repositorioGimnasio;
        this.proveedorJwt = proveedorJwt;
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
        gimnasio.setPlan(solicitud.getPlan() != null ? solicitud.getPlan() : "FREE");
        return RespuestaGimnasio.desdeEntidad(repositorioGimnasio.save(gimnasio));
    }

    public RespuestaGimnasio actualizarGimnasio(UUID id, SolicitudCrearGimnasio solicitud) {
        EntidadGimnasio gimnasio = repositorioGimnasio.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Gimnasio no encontrado"));
        gimnasio.setNombre(solicitud.getNombre());
        gimnasio.setEmailContacto(solicitud.getEmailContacto());
        gimnasio.setTelefono(solicitud.getTelefono());
        if (solicitud.getPlan() != null) gimnasio.setPlan(solicitud.getPlan());
        return RespuestaGimnasio.desdeEntidad(repositorioGimnasio.save(gimnasio));
    }

    public RespuestaSeleccionGimnasio seleccionarGimnasio(UUID gimnasioId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        UsuarioPrincipal principal = (UsuarioPrincipal) auth.getPrincipal();

        EntidadGimnasio gimnasio = repositorioGimnasio.findById(gimnasioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Gimnasio no encontrado"));

        String token = proveedorJwt.generarToken(principal.getId(), Rol.DUENO, gimnasioId);
        return new RespuestaSeleccionGimnasio(token);
    }
}
