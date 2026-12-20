package com.duoc.gamerzone.api.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtServiceTest {

    private static final String SECRETO = "clave-de-pruebas-unitarias-con-mas-de-32-caracteres";
    private final JwtService jwt = new JwtService(SECRETO, 60);

    @Test
    void generaYValidaElToken() {
        String token = jwt.generarToken("gamer1", "USER", jwt.calcularExpiracion());
        var claims = jwt.validar(token).orElseThrow();
        assertThat(claims.getSubject()).isEqualTo("gamer1");
        assertThat(claims.get("rol", String.class)).isEqualTo("USER");
        assertThat(claims.getIssuer()).isEqualTo("gamerzone-api");
    }

    @Test
    void laExpiracionEsEnUnaHora() {
        Instant esperado = Instant.now().plus(60, ChronoUnit.MINUTES);
        assertThat(jwt.calcularExpiracion()).isBetween(esperado.minusSeconds(5), esperado.plusSeconds(5));
    }

    @Test
    void rechazaTokenAlteradoVencidoOAjeno() {
        String token = jwt.generarToken("gamer1", "USER", jwt.calcularExpiracion());
        assertThat(jwt.validar(token.substring(0, token.length() - 2) + "xx")).isEmpty();
        assertThat(jwt.validar(jwt.generarToken("gamer1", "USER", Instant.now().minusSeconds(60)))).isEmpty();
        assertThat(jwt.validar("no-es-un-token")).isEmpty();

        String otroEmisor = Jwts.builder().subject("gamer1").issuer("otro-sistema")
                .expiration(Date.from(Instant.now().plusSeconds(60)))
                .signWith(Keys.hmacShaKeyFor(SECRETO.getBytes(StandardCharsets.UTF_8))).compact();
        assertThat(jwt.validar(otroEmisor)).isEmpty();
    }

    @Test
    void noAceptaUnSecretoCorto() {
        assertThatThrownBy(() -> new JwtService("corta", 60)).isInstanceOf(IllegalStateException.class);
    }
}
