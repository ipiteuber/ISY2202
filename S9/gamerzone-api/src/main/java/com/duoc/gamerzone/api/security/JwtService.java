package com.duoc.gamerzone.api.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.Optional;

// Genera y valida los tokens JWT
@Service
public final class JwtService {

    private final SecretKey clave;
    private final long minutosValidez;

    public JwtService(@Value("${jwt.secret}") String secreto,
                      @Value("${jwt.expiracion-minutos}") long minutosValidez) {
        if (secreto.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException("jwt.secret debe tener al menos 32 caracteres");
        }
        this.clave = Keys.hmacShaKeyFor(secreto.getBytes(StandardCharsets.UTF_8));
        this.minutosValidez = minutosValidez;
    }

    public String generarToken(String username, String rol, Instant expira) {
        return Jwts.builder()
                .subject(username)
                .claim("rol", rol)
                .issuer("gamerzone-api")
                .issuedAt(new Date())
                .expiration(Date.from(expira))
                .signWith(clave)
                .compact();
    }

    public Instant calcularExpiracion() {
        return Instant.now().plus(minutosValidez, ChronoUnit.MINUTES);
    }

    // Devuelve vacio si el token no es valido o ya expiro
    public Optional<Claims> validar(String token) {
        try {
            return Optional.of(Jwts.parser()
                    .verifyWith(clave)
                    .requireIssuer("gamerzone-api")
                    .build()
                    .parseSignedClaims(token)
                    .getPayload());
        } catch (JwtException | IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}
