package com.boxfit.api.seguridad;

import com.boxfit.api.afiliacion.EntidadAfiliacionGimnasio;
import com.boxfit.api.afiliacion.RepositorioAfiliacionGimnasio;
import com.boxfit.api.licencia.ServicioLicenciaSaaS;
import com.boxfit.api.persona.EntidadPersona;
import com.boxfit.api.persona.RepositorioPersona;
import com.boxfit.api.usuario.EntidadUsuario;
import com.boxfit.api.usuario.RepositorioUsuario;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

@Component
public class FiltroAutenticacionJwt extends OncePerRequestFilter {

    private final ProveedorJwt proveedorJwt;
    private final RepositorioUsuario repositorioUsuario;
    private final RepositorioPersona repositorioPersona;
    private final RepositorioAfiliacionGimnasio repositorioAfiliacionGimnasio;
    private final ServicioLicenciaSaaS servicioLicenciaSaaS;

    public FiltroAutenticacionJwt(ProveedorJwt proveedorJwt,
                                  RepositorioUsuario repositorioUsuario,
                                  RepositorioPersona repositorioPersona,
                                  RepositorioAfiliacionGimnasio repositorioAfiliacionGimnasio,
                                  ServicioLicenciaSaaS servicioLicenciaSaaS) {
        this.proveedorJwt = proveedorJwt;
        this.repositorioUsuario = repositorioUsuario;
        this.repositorioPersona = repositorioPersona;
        this.repositorioAfiliacionGimnasio = repositorioAfiliacionGimnasio;
        this.servicioLicenciaSaaS = servicioLicenciaSaaS;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String headerAuth = request.getHeader("Authorization");

        if (headerAuth == null || !headerAuth.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = headerAuth.substring(7);

        if (!proveedorJwt.esTokenValido(token)) {
            filterChain.doFilter(request, response);
            return;
        }

        UUID usuarioId;
        UUID personaId;
        UUID afiliacionId;
        Rol rolJwt;
        UUID gimnasioIdJwt;
        try {
            usuarioId = proveedorJwt.extraerUsuarioId(token);
            personaId = proveedorJwt.extraerPersonaId(token);
            afiliacionId = proveedorJwt.extraerAfiliacionId(token);
            rolJwt = proveedorJwt.extraerRol(token);
            gimnasioIdJwt = proveedorJwt.extraerGimnasioId(token);
        } catch (Exception e) {
            filterChain.doFilter(request, response);
            return;
        }

        EntidadUsuario usuario = repositorioUsuario.findById(usuarioId).orElse(null);
        if (usuario == null || !usuario.isActivo()) {
            filterChain.doFilter(request, response);
            return;
        }

        EntidadPersona persona = repositorioPersona.findById(personaId).orElse(null);
        if (persona == null) {
            filterChain.doFilter(request, response);
            return;
        }

        UsuarioPrincipal usuarioPrincipal;

        if (rolJwt == Rol.SUPER_ADMIN && gimnasioIdJwt == null) {
            usuarioPrincipal = new UsuarioPrincipal(usuario, persona);
        } else {
            EntidadAfiliacionGimnasio afiliacion = repositorioAfiliacionGimnasio.findById(afiliacionId).orElse(null);
            if (afiliacion == null || !afiliacion.isActivo()) {
                filterChain.doFilter(request, response);
                return;
            }

            if (!servicioLicenciaSaaS.puedeOperar(afiliacion.getGimnasioId())) {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                response.getWriter().write("Gimnasio suspendido o licencia vencida");
                return;
            }

            usuarioPrincipal = new UsuarioPrincipal(usuario, persona, afiliacion);
        }

        UsernamePasswordAuthenticationToken autenticacion =
                new UsernamePasswordAuthenticationToken(usuarioPrincipal, null, usuarioPrincipal.getAuthorities());
        autenticacion.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

        SecurityContextHolder.getContext().setAuthentication(autenticacion);
        filterChain.doFilter(request, response);
    }
}
