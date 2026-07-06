package com.boxfit.api.reserva;

import com.boxfit.api.clase.RepositorioClase;
import com.boxfit.api.gimnasio.ContextoGimnasio;
import com.boxfit.api.gimnasio.RepositorioGimnasio;
import com.boxfit.api.horario.RepositorioHorario;
import com.boxfit.api.lista_espera.RepositorioListaEspera;
import com.boxfit.api.lista_espera.ServicioListaEspera;
import com.boxfit.api.miembro.EntidadMiembro;
import com.boxfit.api.miembro.RepositorioMiembro;
import com.boxfit.api.membresia.IServicioMembresia;
import com.boxfit.api.afiliacion.EntidadAfiliacionGimnasio;
import com.boxfit.api.persona.EntidadPersona;
import com.boxfit.api.seguridad.Rol;
import com.boxfit.api.seguridad.UsuarioPrincipal;
import com.boxfit.api.usuario.EntidadUsuario;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ServicioReservaTest {

    private static final UUID GIMNASIO_ID = UUID.randomUUID();
    private static final UUID USUARIO_ID = UUID.randomUUID();

    @Mock
    private RepositorioReserva repositorioReserva;
    @Mock
    private RepositorioMiembro repositorioMiembro;
    @Mock
    private RepositorioHorario repositorioHorario;
    @Mock
    private RepositorioClase repositorioClase;
    @Mock
    private IServicioMembresia servicioMembresia;
    @Mock
    private RepositorioGimnasio repositorioGimnasio;
    @Mock
    private RepositorioListaEspera repositorioListaEspera;
    @Mock
    private ServicioListaEspera servicioListaEspera;

    @InjectMocks
    private ServicioReserva servicioReserva;

    @BeforeEach
    void setUp() {
        ContextoGimnasio.establecerGimnasioId(GIMNASIO_ID);

        EntidadUsuario usuario = new EntidadUsuario();
        usuario.setId(USUARIO_ID);

        EntidadPersona persona = new EntidadPersona();
        persona.setId(UUID.randomUUID());
        persona.setNombre("Ana");
        persona.setApellidoPaterno("Test");
        persona.setCorreo("ana@test.com");

        EntidadAfiliacionGimnasio afiliacion = new EntidadAfiliacionGimnasio();
        afiliacion.setId(UUID.randomUUID());
        afiliacion.setPersonaId(persona.getId());
        afiliacion.setGimnasioId(GIMNASIO_ID);
        afiliacion.setRol(Rol.MIEMBRO);
        afiliacion.setActivo(true);

        UsuarioPrincipal principal = new UsuarioPrincipal(usuario, persona, afiliacion);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities()));
    }

    @AfterEach
    void tearDown() {
        ContextoGimnasio.limpiar();
        SecurityContextHolder.clearContext();
    }

    @Test
    void obtenerMiembroActual_usaQueryPorUsuarioIdYGimnasioId() {
        EntidadMiembro miembro = new EntidadMiembro();
        miembro.setId(UUID.randomUUID());
        miembro.setUsuarioId(USUARIO_ID);
        miembro.setGimnasioId(GIMNASIO_ID);

        when(repositorioMiembro.findByUsuarioIdAndGimnasioId(USUARIO_ID, GIMNASIO_ID))
                .thenReturn(Optional.of(miembro));
        when(repositorioClase.findByGimnasioIdAndFechaBetween(any(), any(), any())).thenReturn(List.of());
        when(repositorioReserva.findByGimnasioIdAndMiembroIdAndClaseIdIn(any(), any(), any())).thenReturn(List.of());

        servicioReserva.listarMisReservas();

        verify(repositorioMiembro).findByUsuarioIdAndGimnasioId(USUARIO_ID, GIMNASIO_ID);
        verify(repositorioMiembro, never()).findAll();
    }

    @Test
    void cancelarReservaAdmin_reservaYaCancelada_lanzaSinComprobarCompletada() {
        UUID reservaId = UUID.randomUUID();
        EntidadReserva reserva = new EntidadReserva();
        reserva.setId(reservaId);
        reserva.setGimnasioId(GIMNASIO_ID);
        reserva.setEstado(EstadoReserva.CANCELADA_TEMPRANO);
        reserva.setMiembroId(UUID.randomUUID());

        when(repositorioReserva.findById(reservaId)).thenReturn(Optional.of(reserva));

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> servicioReserva.cancelarReservaAdmin(reservaId));

        assertEquals("La reserva ya fue cancelada", ex.getMessage());
    }
}
