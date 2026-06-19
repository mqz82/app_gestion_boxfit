package com.boxfit.api.miembro;

import com.boxfit.api.comun.ManejadorGlobalExcepciones.RecursoNoEncontradoException;
import com.boxfit.api.gimnasio.ContextoGimnasio;
import com.boxfit.api.miembro.dto.RespuestaMiembro;
import com.boxfit.api.miembro.dto.SolicitudActualizarMiembro;
import com.boxfit.api.miembro.dto.SolicitudCrearMiembro;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class ServicioMiembro {

    private final RepositorioMiembro repositorioMiembro;

    public ServicioMiembro(RepositorioMiembro repositorioMiembro) {
        this.repositorioMiembro = repositorioMiembro;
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
        miembro.setActivo(true);

        EntidadMiembro guardado = repositorioMiembro.save(miembro);
        return RespuestaMiembro.desdeEntidad(guardado);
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
}
