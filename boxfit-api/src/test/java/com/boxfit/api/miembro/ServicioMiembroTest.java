package com.boxfit.api.miembro;

import com.boxfit.api.comun.ManejadorGlobalExcepciones.RecursoNoEncontradoException;
import com.boxfit.api.gimnasio.ContextoGimnasio;
import com.boxfit.api.gimnasio.RepositorioGimnasio;
import com.boxfit.api.logro.RepositorioLogroMiembro;
import com.boxfit.api.membresia.IServicioMembresia;
import com.boxfit.api.plan.RepositorioPlan;
import com.boxfit.api.afiliacion.EntidadAfiliacionGimnasio;
import com.boxfit.api.persona.EntidadPersona;
import com.boxfit.api.seguridad.Rol;
import com.boxfit.api.seguridad.UsuarioPrincipal;
import com.boxfit.api.usuario.EntidadUsuario;
import com.boxfit.api.usuario.RepositorioUsuario;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ServicioMiembroTest {

    private static final UUID GIMNASIO_ID = UUID.randomUUID();
    private static final UUID USUARIO_ID = UUID.randomUUID();

    @Mock
    private RepositorioMiembro repositorioMiembro;
    @Mock
    private RepositorioUsuario repositorioUsuario;
    @Mock
    private PasswordEncoder encriptadorContrasena;
    @Mock
    private RepositorioLogroMiembro repositorioLogroMiembro;
    @Mock
    private RepositorioPlan repositorioPlan;
    @Mock
    private RepositorioGimnasio repositorioGimnasio;
    @Mock
    private IServicioMembresia servicioMembresia;

    @InjectMocks
    private ServicioMiembro servicioMiembro;

    @BeforeEach
    void setUp() {
        ContextoGimnasio.establecerGimnasioId(GIMNASIO_ID);

        EntidadUsuario usuario = new EntidadUsuario();
        usuario.setId(USUARIO_ID);

        EntidadPersona persona = new EntidadPersona();
        persona.setId(UUID.randomUUID());
        persona.setNombre("Juan");
        persona.setApellidoPaterno("Test");
        persona.setCorreo("juan@test.com");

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

        EntidadMiembro resultado = servicioMiembro.obtenerMiembroActual();

        assertEquals(USUARIO_ID, resultado.getUsuarioId());
        verify(repositorioMiembro).findByUsuarioIdAndGimnasioId(USUARIO_ID, GIMNASIO_ID);
        verify(repositorioMiembro, never()).findAll();
    }

    @Test
    void obtenerMiembroActual_noExiste_lanzaRecursoNoEncontrado() {
        when(repositorioMiembro.findByUsuarioIdAndGimnasioId(USUARIO_ID, GIMNASIO_ID))
                .thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class, () -> servicioMiembro.obtenerMiembroActual());
    }
}
