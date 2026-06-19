package com.boxfit.api.autenticacion;

import com.boxfit.api.autenticacion.dto.RespuestaLogin;
import com.boxfit.api.autenticacion.dto.SolicitudLogin;
import com.boxfit.api.seguridad.ProveedorJwt;
import com.boxfit.api.usuario.EntidadUsuario;
import com.boxfit.api.usuario.RepositorioUsuario;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class ServicioAutenticacion {

    private final RepositorioUsuario repositorioUsuario;
    private final ProveedorJwt proveedorJwt;
    private final PasswordEncoder encriptadorContrasena;

    public ServicioAutenticacion(RepositorioUsuario repositorioUsuario,
                                  ProveedorJwt proveedorJwt,
                                  PasswordEncoder encriptadorContrasena) {
        this.repositorioUsuario = repositorioUsuario;
        this.proveedorJwt = proveedorJwt;
        this.encriptadorContrasena = encriptadorContrasena;
    }

    public RespuestaLogin iniciarSesion(SolicitudLogin solicitud) {
        EntidadUsuario usuario = repositorioUsuario.findByCorreo(solicitud.getCorreo())
                .orElseThrow(() -> new BadCredentialsException("Credenciales inválidas"));

        if (!encriptadorContrasena.matches(solicitud.getContrasena(), usuario.getContrasenaHash())) {
            throw new BadCredentialsException("Credenciales inválidas");
        }

        if (!usuario.isActivo()) {
            throw new BadCredentialsException("Usuario desactivado");
        }

        String token = proveedorJwt.generarToken(usuario.getId(), usuario.getRol(), usuario.getGimnasioId());

        return new RespuestaLogin(token, usuario.getRol().name(), usuario.getCorreo());
    }
}
