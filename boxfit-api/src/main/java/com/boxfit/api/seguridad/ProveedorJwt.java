package com.boxfit.api.seguridad;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Base64;
import java.util.Date;
import java.util.UUID;

@Component
public class ProveedorJwt {

    private final SecretKey clave;
    private final long expiracionMs;

    public ProveedorJwt(
            @Value("${jwt.secreto}") String secretoBase64,
            @Value("${jwt.expiracion}") long expiracionMs) {
        byte[] bytesClave = Base64.getDecoder().decode(secretoBase64);
        this.clave = Keys.hmacShaKeyFor(bytesClave);
        this.expiracionMs = expiracionMs;
    }

    /**
     * Genera token con la afiliación como subject.
     * Para SUPER_ADMIN sin afiliación, el subject es el usuarioId.
     */
    public String generarToken(UUID afiliacionId, UUID personaId, UUID usuarioId, Rol rol, UUID gimnasioId) {
        Date ahora = new Date();
        Date expiracion = new Date(ahora.getTime() + expiracionMs);

        String subject = afiliacionId != null ? afiliacionId.toString() : usuarioId.toString();

        return Jwts.builder()
                .subject(subject)
                .claim("personaId", personaId.toString())
                .claim("usuarioId", usuarioId.toString())
                .claim("rol", rol.name())
                .claim("gimnasioId", gimnasioId != null ? gimnasioId.toString() : null)
                .issuedAt(ahora)
                .expiration(expiracion)
                .signWith(clave)
                .compact();
    }

    public boolean esTokenValido(String token) {
        try {
            extraerClaims(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public UUID extraerAfiliacionId(String token) {
        String subject = extraerClaims(token).getSubject();
        return UUID.fromString(subject);
    }

    public UUID extraerPersonaId(String token) {
        String personaIdStr = extraerClaims(token).get("personaId", String.class);
        return UUID.fromString(personaIdStr);
    }

    public UUID extraerUsuarioId(String token) {
        String usuarioIdStr = extraerClaims(token).get("usuarioId", String.class);
        return UUID.fromString(usuarioIdStr);
    }

    public Rol extraerRol(String token) {
        String rolStr = extraerClaims(token).get("rol", String.class);
        return Rol.valueOf(rolStr);
    }

    public UUID extraerGimnasioId(String token) {
        String gimnasioIdStr = extraerClaims(token).get("gimnasioId", String.class);
        if (gimnasioIdStr == null || gimnasioIdStr.equals("null")) {
            return null;
        }
        return UUID.fromString(gimnasioIdStr);
    }

    private Claims extraerClaims(String token) {
        return Jwts.parser()
                .verifyWith(clave)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
