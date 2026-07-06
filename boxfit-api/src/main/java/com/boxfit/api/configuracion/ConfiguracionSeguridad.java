package com.boxfit.api.configuracion;

import com.boxfit.api.seguridad.FiltroAutenticacionJwt;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class ConfiguracionSeguridad {

    private final FiltroAutenticacionJwt filtroAutenticacionJwt;

    public ConfiguracionSeguridad(FiltroAutenticacionJwt filtroAutenticacionJwt) {
        this.filtroAutenticacionJwt = filtroAutenticacionJwt;
    }

    @Bean
    public SecurityFilterChain filtroSeguridad(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .cors(cors -> {})
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/autenticacion/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/planes-saas").permitAll()
                .requestMatchers(HttpMethod.GET, "/uploads/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/miembros/me/**").authenticated()
                .requestMatchers(HttpMethod.GET, "/api/miembros/**").hasAnyRole("DUENO", "ADMIN", "ENTRENADOR")
                .requestMatchers(HttpMethod.POST, "/api/miembros/**").hasAnyRole("DUENO", "ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/miembros/**").hasAnyRole("DUENO", "ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/miembros/**").hasAnyRole("DUENO", "ADMIN")
                .requestMatchers(HttpMethod.GET, "/api/rutinas/del-dia").authenticated()
                .requestMatchers(HttpMethod.GET, "/api/rutinas/**").hasAnyRole("DUENO", "ADMIN", "ENTRENADOR")
                .requestMatchers(HttpMethod.POST, "/api/rutinas/**").hasAnyRole("DUENO", "ADMIN", "ENTRENADOR")
                .requestMatchers(HttpMethod.PUT, "/api/rutinas/**").hasAnyRole("DUENO", "ADMIN", "ENTRENADOR")
                .requestMatchers(HttpMethod.DELETE, "/api/rutinas/**").hasAnyRole("DUENO", "ADMIN")
                .requestMatchers("/api/logros/**").authenticated()
                .requestMatchers("/api/entrenadores/**").hasAnyRole("DUENO", "ADMIN")
                .requestMatchers("/api/usuarios-box/**").hasAnyRole("DUENO", "ADMIN")
                .requestMatchers(HttpMethod.GET, "/api/gimnasios/mi-gimnasio").hasAnyRole("DUENO", "ADMIN", "MIEMBRO")
                .requestMatchers(HttpMethod.PUT, "/api/gimnasios/mi-gimnasio").hasRole("DUENO")
                .requestMatchers(HttpMethod.POST, "/api/gimnasios/mi-gimnasio/**").hasRole("DUENO")
                .requestMatchers("/api/gimnasios/**").hasRole("SUPER_ADMIN")
                .requestMatchers("/api/superadmin/**").hasRole("SUPER_ADMIN")
                .requestMatchers("/api/horarios/**").hasAnyRole("DUENO", "ADMIN", "ENTRENADOR", "MIEMBRO")
                .requestMatchers("/api/reservas/hoy", "/api/reservas/rango", "/api/reservas/por-fecha", "/api/reservas/*/confirmar", "/api/reservas/*/cancelar").hasAnyRole("DUENO", "ADMIN", "ENTRENADOR", "MIEMBRO")
                .requestMatchers("/api/reservas/**").hasRole("MIEMBRO")
                .requestMatchers(HttpMethod.GET, "/api/pagos/mios").hasRole("MIEMBRO")
                .requestMatchers(HttpMethod.GET, "/api/pagos/**").hasAnyRole("DUENO", "ADMIN", "ENTRENADOR")
                .requestMatchers(HttpMethod.POST, "/api/pagos/**").hasAnyRole("DUENO", "ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/pagos/**").hasAnyRole("DUENO", "ADMIN")
                .requestMatchers(HttpMethod.GET, "/api/miembros/*/membresias").hasAnyRole("DUENO", "ADMIN", "ENTRENADOR")
                .requestMatchers(HttpMethod.POST, "/api/miembros/*/membresias").hasAnyRole("DUENO", "ADMIN")
                .requestMatchers("/api/membresias/**").hasAnyRole("DUENO", "ADMIN")
                .requestMatchers(HttpMethod.GET, "/api/planes/**").hasAnyRole("DUENO", "ADMIN", "ENTRENADOR", "MIEMBRO")
                .requestMatchers(HttpMethod.POST, "/api/planes/**").hasAnyRole("DUENO", "ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/planes/**").hasAnyRole("DUENO", "ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/planes/**").hasAnyRole("DUENO", "ADMIN")
                .anyRequest().authenticated()
            )
            .addFilterBefore(filtroAutenticacionJwt, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder encriptadorContrasena() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager manejadorAutenticacion(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}
