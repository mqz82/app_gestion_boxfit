package com.boxfit.api.seguridad;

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

    public FiltroAutenticacionJwt(ProveedorJwt proveedorJwt, RepositorioUsuario repositorioUsuario) {
        this.proveedorJwt = proveedorJwt;
        this.repositorioUsuario = repositorioUsuario;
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

        UUID usuarioId = proveedorJwt.extraerUsuarioId(token);

        EntidadUsuario usuario = repositorioUsuario.findById(usuarioId).orElse(null);
        if (usuario == null || !usuario.isActivo()) {
            filterChain.doFilter(request, response);
            return;
        }

        UsuarioPrincipal usuarioPrincipal = new UsuarioPrincipal(usuario);
        UsernamePasswordAuthenticationToken autenticacion =
                new UsernamePasswordAuthenticationToken(usuarioPrincipal, null, usuarioPrincipal.getAuthorities());
        autenticacion.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

        SecurityContextHolder.getContext().setAuthentication(autenticacion);
        filterChain.doFilter(request, response);
    }
}
