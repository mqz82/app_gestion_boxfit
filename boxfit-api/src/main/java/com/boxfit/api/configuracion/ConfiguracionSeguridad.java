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
                .requestMatchers(HttpMethod.GET, "/api/miembros/me/**").authenticated()
                .requestMatchers(HttpMethod.GET, "/api/miembros/**").hasAnyRole("DUENO", "ENTRENADOR")
                .requestMatchers(HttpMethod.POST, "/api/miembros/**").hasRole("DUENO")
                .requestMatchers(HttpMethod.PUT, "/api/miembros/**").hasRole("DUENO")
                .requestMatchers(HttpMethod.DELETE, "/api/miembros/**").hasRole("DUENO")
                .requestMatchers(HttpMethod.GET, "/api/rutinas/del-dia").authenticated()
                .requestMatchers(HttpMethod.GET, "/api/rutinas/**").hasAnyRole("DUENO", "ENTRENADOR")
                .requestMatchers(HttpMethod.POST, "/api/rutinas/**").hasAnyRole("DUENO", "ENTRENADOR")
                .requestMatchers(HttpMethod.PUT, "/api/rutinas/**").hasAnyRole("DUENO", "ENTRENADOR")
                .requestMatchers(HttpMethod.DELETE, "/api/rutinas/**").hasRole("DUENO")
                .requestMatchers("/api/logros/**").authenticated()
                .requestMatchers("/api/entrenadores/**").hasRole("DUENO")
                .requestMatchers("/api/gimnasios/**").hasRole("SUPER_ADMIN")
                .requestMatchers("/api/superadmin/**").hasRole("SUPER_ADMIN")
                .requestMatchers("/api/horarios/**").hasAnyRole("DUENO", "ENTRENADOR", "MIEMBRO")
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
