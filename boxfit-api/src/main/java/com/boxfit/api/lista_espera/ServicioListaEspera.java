package com.boxfit.api.lista_espera;

import com.boxfit.api.clase.EntidadClase;
import com.boxfit.api.clase.RepositorioClase;
import com.boxfit.api.comun.ManejadorGlobalExcepciones;
import com.boxfit.api.gimnasio.ContextoGimnasio;
import com.boxfit.api.lista_espera.dto.SolicitudInscripcion;
import com.boxfit.api.miembro.EntidadMiembro;
import com.boxfit.api.miembro.IServicioMiembro;
import com.boxfit.api.notificacion.ServicioNotificacion;
import com.boxfit.api.reserva.EstadoReserva;
import com.boxfit.api.reserva.IServicioReserva;
import com.boxfit.api.reserva.RepositorioReserva;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class ServicioListaEspera {

    private final RepositorioListaEspera repositorioListaEspera;
    private final RepositorioClase repositorioClase;
    private final RepositorioReserva repositorioReserva;
    private final IServicioMiembro servicioMiembro;
    private final IServicioReserva servicioReserva;
    private final ServicioNotificacion servicioNotificacion;


    public ServicioListaEspera(RepositorioListaEspera repositorioListaEspera, RepositorioClase repositorioClase, RepositorioReserva repositorioReserva, IServicioMiembro servicioMiembro, @Lazy IServicioReserva servicioReserva, ServicioNotificacion servicioNotificacion) {
        this.repositorioListaEspera = repositorioListaEspera;
        this.repositorioClase = repositorioClase;
        this.repositorioReserva = repositorioReserva;
        this.servicioMiembro = servicioMiembro;
        this.servicioReserva = servicioReserva;
        this.servicioNotificacion = servicioNotificacion;
    }

    @Transactional
    public void inscribirDirecto(UUID gimnasioId, UUID claseId, UUID miembroId) {
        EntidadClase clase = repositorioClase.findById(claseId)
                .orElseThrow(() -> new ManejadorGlobalExcepciones.RecursoNoEncontradoException("Clase no encontrada"));

        boolean yaEnLista = repositorioListaEspera.findByClaseIdAndMiembroIdAndEstado(claseId, miembroId, "ACTIVA").isPresent();
        if (yaEnLista) {
            throw new RuntimeException("Ya estás en la lista de espera para esta clase.");
        }

        int enListaActual = repositorioListaEspera.countByClaseIdAndEstado(claseId, "ACTIVA");
        if (enListaActual >= clase.getCapacidadListaEspera()) {
            throw new RuntimeException("La lista de espera está llena.");
        }

        EntidadListaEspera inscripcion = new EntidadListaEspera();
        inscripcion.setGimnasioId(gimnasioId);
        inscripcion.setClaseId(claseId);
        inscripcion.setMiembroId(miembroId);
        inscripcion.setFechaInscripcion(LocalDateTime.now());
        inscripcion.setEstado("ACTIVA");

        repositorioListaEspera.save(inscripcion);
    }

    @Transactional
    public void inscribir(SolicitudInscripcion solicitud) {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();
        EntidadMiembro miembro = servicioMiembro.obtenerMiembroActual();

        EntidadClase clase = repositorioClase.findById(solicitud.getClaseId())
                .orElseThrow(() -> new ManejadorGlobalExcepciones.RecursoNoEncontradoException("Clase no encontrada"));

        // Validar que el miembro no tenga ya una reserva o esté en la lista
        boolean tieneReserva = repositorioReserva.findByGimnasioIdAndMiembroIdAndClaseIdAndEstadoIn(gimnasioId, miembro.getId(), clase.getId(), List.of(EstadoReserva.ACTIVA, EstadoReserva.CONFIRMADA)).isPresent();
        if (tieneReserva) {
            throw new RuntimeException("Ya tienes una reserva para esta clase.");
        }
        boolean estaEnLista = repositorioListaEspera.findByClaseIdAndMiembroIdAndEstado(clase.getId(), miembro.getId(), "ACTIVA").isPresent();
        if (estaEnLista) {
            throw new RuntimeException("Ya estás en la lista de espera para esta clase.");
        }
        
        // Validar que la clase esté llena
        int reservasActuales = servicioReserva.contarReservasActivas(clase.getId());
        if (reservasActuales < clase.getCupo()) {
            throw new RuntimeException("La clase no está llena. Puedes reservar directamente.");
        }

        // Validar que la lista de espera no esté llena
        int enListaActual = repositorioListaEspera.countByClaseIdAndEstado(clase.getId(), "ACTIVA");
        if (enListaActual >= clase.getCapacidadListaEspera()) {
            throw new RuntimeException("La lista de espera está llena.");
        }
        
        EntidadListaEspera inscripcion = new EntidadListaEspera();
        inscripcion.setGimnasioId(gimnasioId);
        inscripcion.setClaseId(clase.getId());
        inscripcion.setMiembroId(miembro.getId());
        inscripcion.setFechaInscripcion(LocalDateTime.now());
        inscripcion.setEstado("ACTIVA");
        
        repositorioListaEspera.save(inscripcion);
    }
    
    @Transactional
    public void procesarCupoLiberado(UUID claseId) {
        // Este método se llama cuando se libera un cupo.
        // Verificamos si la clase ahora tiene cupo.
        EntidadClase clase = repositorioClase.findById(claseId).orElse(null);
        if (clase == null) return;
        
        int reservasActuales = servicioReserva.contarReservasActivas(claseId);
        if (reservasActuales >= clase.getCupo()) {
            return; // Todavía no hay cupo, alguien se adelantó.
        }
        
        // Hay cupo, buscamos al primero en la lista de espera.
        List<EntidadListaEspera> enEspera = repositorioListaEspera.findByClaseIdAndEstadoOrderByFechaInscripcionAsc(claseId, "ACTIVA");
        if (enEspera.isEmpty()) {
            return; // No hay nadie esperando.
        }
        
        EntidadListaEspera afortunado = enEspera.get(0);
        
        // Creamos la reserva para el miembro afortunado.
        // OJO: esta creación de reserva es interna y debe saltarse algunas validaciones.
        // Por simplicidad ahora, llamamos a un método de reserva "forzado".
        try {
            servicioReserva.crearReservaDesdeListaEspera(afortunado.getMiembroId(), claseId);
            
            // Si la reserva fue exitosa, actualizamos el estado en la lista de espera.
            afortunado.setEstado("CONVERTIDA");
            repositorioListaEspera.save(afortunado);
            
            servicioNotificacion.enviarAlertaMiembro(
                    afortunado.getMiembroId(),
                    "Cupo liberado - BoxFit",
                    "Se ha liberado un cupo para una clase en la que estabas en lista de espera. Tu reserva ha sido activada exitosamente.");
            
        } catch (Exception e) {
            // Si la creación de la reserva falla (ej: miembro ya no tiene membresía),
            // lo sacamos de la lista e intentamos con el siguiente.
            afortunado.setEstado("EXPIRADA");
            repositorioListaEspera.save(afortunado);
            procesarCupoLiberado(claseId); // Llamada recursiva para el siguiente en la lista.
        }
    }

    @Transactional
    public void salir(UUID claseId) {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();
        EntidadMiembro miembro = servicioMiembro.obtenerMiembroActual();

        EntidadListaEspera inscripcion = repositorioListaEspera.findByClaseIdAndMiembroIdAndEstado(claseId, miembro.getId(), "ACTIVA")
                .orElseThrow(() -> new ManejadorGlobalExcepciones.RecursoNoEncontradoException("No estás en la lista de espera de esta clase."));
        
        inscripcion.setEstado("CANCELADA");
        repositorioListaEspera.save(inscripcion);
    }
}
