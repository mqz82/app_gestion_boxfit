package com.boxfit.api.gimnasio;

import com.boxfit.api.seguridad.UsuarioPrincipal;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.annotation.Order;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@Order(2)
public class FiltroGimnasio extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        Authentication autenticacion = SecurityContextHolder.getContext().getAuthentication();

        if (autenticacion != null && autenticacion.getPrincipal() instanceof UsuarioPrincipal principal) {
            if (!"SUPER_ADMIN".equals(principal.getRol().name())) {
                ContextoGimnasio.establecerGimnasioId(principal.getGimnasioId());
            }
        }

        try {
            filterChain.doFilter(request, response);
        } finally {
            ContextoGimnasio.limpiar();
        }
    }
}
