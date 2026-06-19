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

    public String generarToken(UUID usuarioId, Rol rol, UUID gimnasioId) {
        Date ahora = new Date();
        Date expiracion = new Date(ahora.getTime() + expiracionMs);

        return Jwts.builder()
                .subject(usuarioId.toString())
                .claim("rol", rol.name())
                .claim("gimnasioId", String.valueOf(gimnasioId))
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

    public UUID extraerUsuarioId(String token) {
        String subject = extraerClaims(token).getSubject();
        return UUID.fromString(subject);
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
