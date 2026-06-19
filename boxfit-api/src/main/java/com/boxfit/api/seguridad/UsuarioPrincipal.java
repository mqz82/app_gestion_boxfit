package com.boxfit.api.seguridad;

import com.boxfit.api.usuario.EntidadUsuario;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public class UsuarioPrincipal implements UserDetails {

    private final UUID id;
    private final String correo;
    private final String contrasenaHash;
    private final Rol rol;
    private final UUID gimnasioId;
    private final boolean activo;

    public UsuarioPrincipal(EntidadUsuario usuario) {
        this.id = usuario.getId();
        this.correo = usuario.getCorreo();
        this.contrasenaHash = usuario.getContrasenaHash();
        this.rol = usuario.getRol();
        this.gimnasioId = usuario.getGimnasioId();
        this.activo = usuario.isActivo();
    }

    public UUID getId() {
        return id;
    }

    public Rol getRol() {
        return rol;
    }

    public UUID getGimnasioId() {
        return gimnasioId;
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
        return activo;
    }
}
