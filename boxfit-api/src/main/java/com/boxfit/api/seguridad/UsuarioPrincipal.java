package com.boxfit.api.seguridad;

import com.boxfit.api.afiliacion.EntidadAfiliacionGimnasio;
import com.boxfit.api.persona.EntidadPersona;
import com.boxfit.api.usuario.EntidadUsuario;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public class UsuarioPrincipal implements UserDetails {

    private final UUID usuarioId;
    private final UUID personaId;
    private final UUID afiliacionId;
    private final UUID gimnasioId;
    private final String correo;
    private final String contrasenaHash;
    private final Rol rol;
    private final boolean activoGlobal;
    private final boolean activoEnGimnasio;

    /**
     * Constructor para usuarios con afiliación activa en un gimnasio.
     */
    public UsuarioPrincipal(EntidadUsuario usuario,
                            EntidadPersona persona,
                            EntidadAfiliacionGimnasio afiliacion) {
        this.usuarioId = usuario.getId();
        this.personaId = persona.getId();
        this.afiliacionId = afiliacion.getId();
        this.gimnasioId = afiliacion.getGimnasioId();
        this.correo = persona.getCorreo();
        this.contrasenaHash = usuario.getContrasenaHash();
        this.rol = afiliacion.getRol();
        this.activoGlobal = usuario.isActivo();
        this.activoEnGimnasio = afiliacion.isActivo();
    }

    /**
     * Constructor para SUPER_ADMIN u otros usuarios sin afiliación a gimnasio.
     */
    public UsuarioPrincipal(EntidadUsuario usuario, EntidadPersona persona) {
        this.usuarioId = usuario.getId();
        this.personaId = persona.getId();
        this.afiliacionId = null;
        this.gimnasioId = null;
        this.correo = persona.getCorreo();
        this.contrasenaHash = usuario.getContrasenaHash();
        this.rol = Rol.SUPER_ADMIN;
        this.activoGlobal = usuario.isActivo();
        this.activoEnGimnasio = true;
    }

    public UUID getId() {
        return usuarioId;
    }

    public UUID getUsuarioId() {
        return usuarioId;
    }

    public UUID getPersonaId() {
        return personaId;
    }

    public UUID getAfiliacionId() {
        return afiliacionId;
    }

    public Rol getRol() {
        return rol;
    }

    public UUID getGimnasioId() {
        return gimnasioId;
    }

    public String getCorreo() {
        return correo;
    }

    public boolean isActivoEnGimnasio() {
        return activoEnGimnasio;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + rol.name()));
    }

    @Override
    public String getPassword() {
        return contrasenaHash;
    }

    @Override
    public String getUsername() {
        return correo;
    }

    @Override
    public boolean isEnabled() {
        return activoGlobal;
    }
}
