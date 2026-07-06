package com.boxfit.api.lista_espera;

import com.boxfit.api.clase.EntidadClase;
import com.boxfit.api.clase.RepositorioClase;
import com.boxfit.api.comun.ManejadorGlobalExcepciones;
import com.boxfit.api.gimnasio.ContextoGimnasio;
import com.boxfit.api.lista_espera.dto.SolicitudInscripcion;
import com.boxfit.api.miembro.EntidadMiembro;
import com.boxfit.api.miembro.IServicioMiembro;
import com.boxfit.api.reserva.EntidadReserva;
import com.boxfit.api.reserva.IServicioReserva;
import com.boxfit.api.reserva.RepositorioReserva;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ServicioListaEsperaTest {

    private static final UUID GIMNASIO_ID = UUID.randomUUID();
    private static final UUID MIEMBRO_ID = UUID.randomUUID();
    private static final UUID CLASE_ID = UUID.randomUUID();
    private static final int CUPO_CLASE = 1;
    private static final int CAPACIDAD_LISTA_ESPERA = 5;

    @Mock private RepositorioListaEspera repositorioListaEspera;
    @Mock private RepositorioClase repositorioClase;
    @Mock private RepositorioReserva repositorioReserva;
    @Mock private IServicioMiembro servicioMiembro;
    @Mock private IServicioReserva servicioReserva;
    @Mock private com.boxfit.api.notificacion.ServicioNotificacion servicioNotificacion;

    @InjectMocks
    private ServicioListaEspera servicioListaEspera;

    private EntidadMiembro miembro;
    private EntidadClase clase;
    private SolicitudInscripcion solicitud;

    @BeforeEach
    void setUp() {
        ContextoGimnasio.establecerGimnasioId(GIMNASIO_ID);

        miembro = new EntidadMiembro();
        miembro.setId(MIEMBRO_ID);

        clase = new EntidadClase();
        clase.setId(CLASE_ID);
        clase.setCupo(CUPO_CLASE);
        clase.setCapacidadListaEspera(CAPACIDAD_LISTA_ESPERA);
        
        solicitud = new SolicitudInscripcion();
        solicitud.setClaseId(CLASE_ID);
        
        lenient().when(servicioMiembro.obtenerMiembroActual()).thenReturn(miembro);
        lenient().when(repositorioClase.findById(CLASE_ID)).thenReturn(Optional.of(clase));
    }
    
    @AfterEach
    void tearDown() {
        ContextoGimnasio.limpiar();
    }

    @Test
    void inscribir_exitoso_claseLlena() {
        // Given
        when(repositorioReserva.findByGimnasioIdAndMiembroIdAndClaseIdAndEstadoIn(any(), any(), any(), any())).thenReturn(Optional.empty());
        when(repositorioListaEspera.findByClaseIdAndMiembroIdAndEstado(any(), any(), any())).thenReturn(Optional.empty());
        when(servicioReserva.contarReservasActivas(CLASE_ID)).thenReturn(CUPO_CLASE); // Clase llena
        when(repositorioListaEspera.countByClaseIdAndEstado(CLASE_ID, "ACTIVA")).thenReturn(0); // Lista de espera con lugar

        // When
        servicioListaEspera.inscribir(solicitud);

        // Then
        verify(repositorioListaEspera).save(argThat(inscripcion ->
                inscripcion.getClaseId().equals(CLASE_ID) &&
                inscripcion.getMiembroId().equals(MIEMBRO_ID) &&
                inscripcion.getEstado().equals("ACTIVA")
        ));
    }

    @Test
    void inscribir_falla_claseNoLlena() {
        // Given
        when(servicioReserva.contarReservasActivas(CLASE_ID)).thenReturn(0); // Clase no llena

        // When & Then
        Exception e = assertThrows(RuntimeException.class, () -> servicioListaEspera.inscribir(solicitud));
        assertEquals("La clase no está llena. Puedes reservar directamente.", e.getMessage());
    }
    
    @Test
    void inscribir_falla_yaTieneReserva() {
        // Given
        when(repositorioReserva.findByGimnasioIdAndMiembroIdAndClaseIdAndEstadoIn(any(), any(), any(), any())).thenReturn(Optional.of(new EntidadReserva()));

        // When & Then
        Exception e = assertThrows(RuntimeException.class, () -> servicioListaEspera.inscribir(solicitud));
        assertEquals("Ya tienes una reserva para esta clase.", e.getMessage());
    }

    @Test
    void inscribir_falla_yaEstaEnLista() {
        // Given
        when(repositorioReserva.findByGimnasioIdAndMiembroIdAndClaseIdAndEstadoIn(any(), any(), any(), any())).thenReturn(Optional.empty());
        when(repositorioListaEspera.findByClaseIdAndMiembroIdAndEstado(any(), any(), any())).thenReturn(Optional.of(new EntidadListaEspera()));

        // When & Then
        Exception e = assertThrows(RuntimeException.class, () -> servicioListaEspera.inscribir(solicitud));
        assertEquals("Ya estás en la lista de espera para esta clase.", e.getMessage());
    }

    @Test
    void inscribir_falla_listaLlena() {
        // Given
        when(repositorioReserva.findByGimnasioIdAndMiembroIdAndClaseIdAndEstadoIn(any(), any(), any(), any())).thenReturn(Optional.empty());
        when(repositorioListaEspera.findByClaseIdAndMiembroIdAndEstado(any(), any(), any())).thenReturn(Optional.empty());
        when(servicioReserva.contarReservasActivas(CLASE_ID)).thenReturn(CUPO_CLASE);
        when(repositorioListaEspera.countByClaseIdAndEstado(CLASE_ID, "ACTIVA")).thenReturn(CAPACIDAD_LISTA_ESPERA); // Lista llena

        // When & Then
        Exception e = assertThrows(RuntimeException.class, () -> servicioListaEspera.inscribir(solicitud));
        assertEquals("La lista de espera está llena.", e.getMessage());
    }

    @Test
    void procesarCupoLiberado_exitoso_asignaReserva() {
        // Given
        when(servicioReserva.contarReservasActivas(CLASE_ID)).thenReturn(CUPO_CLASE - 1); // Hay cupo
        EntidadListaEspera afortunado = new EntidadListaEspera();
        afortunado.setMiembroId(MIEMBRO_ID);
        when(repositorioListaEspera.findByClaseIdAndEstadoOrderByFechaInscripcionAsc(CLASE_ID, "ACTIVA")).thenReturn(List.of(afortunado));

        // When
        servicioListaEspera.procesarCupoLiberado(CLASE_ID);

        // Then
        verify(servicioReserva).crearReservaDesdeListaEspera(MIEMBRO_ID, CLASE_ID);
        verify(repositorioListaEspera).save(argThat(inscripcion -> inscripcion.getEstado().equals("CONVERTIDA")));
    }
    
    @Test
    void procesarCupoLiberado_noHaceNada_siNoHayCupo() {
        // Given
        when(servicioReserva.contarReservasActivas(CLASE_ID)).thenReturn(CUPO_CLASE); // Sigue lleno

        // When
        servicioListaEspera.procesarCupoLiberado(CLASE_ID);

        // Then
        verify(servicioReserva, never()).crearReservaDesdeListaEspera(any(), any());
    }
    
    @Test
    void procesarCupoLiberado_noHaceNada_siListaVacia() {
        // Given
        when(servicioReserva.contarReservasActivas(CLASE_ID)).thenReturn(CUPO_CLASE - 1); // Hay cupo
        when(repositorioListaEspera.findByClaseIdAndEstadoOrderByFechaInscripcionAsc(CLASE_ID, "ACTIVA")).thenReturn(Collections.emptyList()); // Nadie esperando

        // When
        servicioListaEspera.procesarCupoLiberado(CLASE_ID);
        
        // Then
        verify(servicioReserva, never()).crearReservaDesdeListaEspera(any(), any());
    }
}
