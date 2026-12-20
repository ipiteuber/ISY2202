package com.duoc.gamerzone.web.security;

import com.duoc.gamerzone.web.api.dto.LoginResponse;
import org.junit.jupiter.api.Test;

import java.io.Serializable;
import java.time.Instant;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

class TokenApiTest {

    private final Instant ahora = Instant.parse("2026-12-14T12:00:00Z");

    private LoginResponse renovado(String jwt, String refresh) {
        return new LoginResponse(jwt, "Bearer", "gamer1", "USER", ahora.plusSeconds(900), refresh, ahora.plusSeconds(86_400));
    }

    @Test
    void seGuardaEnLaSesionYNoRenuevaSiSigueVigente() {
        TokenApi t = TokenApi.de(renovado("jwt", "r1"));
        assertThat(t).isInstanceOf(Serializable.class);
        assertThat(t.vigente(ahora, r -> { throw new AssertionError("no debia renovar"); })).isEqualTo("jwt");
        assertThat(t.refresh()).isEqualTo("r1");
        assertThat(t.expiraEn()).isEqualTo(ahora.plusSeconds(900));
    }

    @Test
    void renuevaCuandoFaltanMenosDe30Segundos() {
        TokenApi t = new TokenApi("viejo", ahora.plusSeconds(20), "r1");
        assertThat(t.vigente(ahora, r -> renovado("nuevo", r + "-rotado"))).isEqualTo("nuevo");
        assertThat(t.refresh()).isEqualTo("r1-rotado");
    }

    @Test
    void peticionesEnParaleloRenuevanUnaSolaVez() throws InterruptedException {
        // Si dos peticiones usaran el mismo refresh token la API cerraria todas las sesiones
        TokenApi t = new TokenApi("viejo", ahora.minusSeconds(1), "r1");
        AtomicInteger renovaciones = new AtomicInteger();
        ExecutorService pool = Executors.newFixedThreadPool(8);
        for (int i = 0; i < 20; i++) {
            pool.submit(() -> t.vigente(ahora, r -> {
                renovaciones.incrementAndGet();
                return renovado("nuevo", "r2");
            }));
        }
        pool.shutdown();
        assertThat(pool.awaitTermination(5, TimeUnit.SECONDS)).isTrue();
        assertThat(renovaciones).hasValue(1);
    }
}
