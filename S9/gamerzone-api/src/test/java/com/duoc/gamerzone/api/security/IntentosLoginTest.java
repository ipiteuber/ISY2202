package com.duoc.gamerzone.api.security;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;

import static org.assertj.core.api.Assertions.assertThat;

class IntentosLoginTest {

    private final IntentosLogin intentos = new IntentosLogin();

    @Test
    void bloqueaAlQuintoFallo() {
        for (int i = 0; i < IntentosLogin.MAX_FALLOS - 1; i++) {
            intentos.registrarFallo("gamer1");
        }
        assertThat(intentos.estaBloqueado("gamer1")).isFalse();
        intentos.registrarFallo("gamer1");
        assertThat(intentos.estaBloqueado("gamer1")).isTrue();
    }

    @Test
    void noDistingueMayusculasNiEspacios() {
        for (int i = 0; i < IntentosLogin.MAX_FALLOS; i++) {
            intentos.registrarFallo(" GAMER1 ");
        }
        assertThat(intentos.estaBloqueado("gamer1")).isTrue();
    }

    @Test
    void unLoginCorrectoLimpiaLosFallos() {
        for (int i = 0; i < IntentosLogin.MAX_FALLOS; i++) {
            intentos.registrarFallo("gamer1");
        }
        intentos.limpiar("gamer1");
        assertThat(intentos.estaBloqueado("gamer1")).isFalse();
    }

    @Test
    void usuarioNuloNoRompeElConteo() {
        intentos.registrarFallo(null);
        assertThat(intentos.estaBloqueado(null)).isFalse();
    }

    @Test
    void conMuchosUsuariosSeLimpianLosAntiguosSinPerderLosRecientes() {
        for (int i = 0; i < 1005; i++) {
            intentos.registrarFallo("usuario" + i);
        }
        for (int i = 0; i < IntentosLogin.MAX_FALLOS; i++) {
            intentos.registrarFallo("objetivo");
        }
        assertThat(intentos.estaBloqueado("objetivo")).isTrue();
        assertThat(intentos.estaBloqueado("usuario1")).isFalse();
    }

    // Reloj que la prueba puede adelantar
    private static final class RelojMovil extends Clock {
        private Instant ahora = Instant.parse("2026-12-01T12:00:00Z");

        void avanzar(Duration tiempo) {
            ahora = ahora.plus(tiempo);
        }

        @Override
        public Instant instant() {
            return ahora;
        }

        @Override
        public ZoneId getZone() {
            return ZoneId.of("UTC");
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }
    }

    private static void fallar(IntentosLogin intentos, int veces) {
        for (int i = 0; i < veces; i++) {
            intentos.registrarFallo("gamer1");
        }
    }

    @Test
    void elBloqueoTerminaALosDosMinutosYElConteoParteDeCero() {
        RelojMovil reloj = new RelojMovil();
        IntentosLogin conReloj = new IntentosLogin(reloj);
        fallar(conReloj, IntentosLogin.MAX_FALLOS);
        reloj.avanzar(IntentosLogin.BLOQUEO.minusSeconds(1));
        assertThat(conReloj.estaBloqueado("gamer1")).isTrue();

        reloj.avanzar(Duration.ofSeconds(1));
        assertThat(conReloj.estaBloqueado("gamer1")).isFalse();
        conReloj.registrarFallo("gamer1");
        assertThat(conReloj.estaBloqueado("gamer1")).isFalse();
        fallar(conReloj, IntentosLogin.MAX_FALLOS - 1);
        assertThat(conReloj.estaBloqueado("gamer1")).isTrue();
    }

    @Test
    void losFallosAntiguosNoSeAcumulan() {
        RelojMovil reloj = new RelojMovil();
        IntentosLogin conReloj = new IntentosLogin(reloj);
        fallar(conReloj, IntentosLogin.MAX_FALLOS - 1);
        reloj.avanzar(Duration.ofMinutes(16));
        fallar(conReloj, IntentosLogin.MAX_FALLOS - 1);
        assertThat(conReloj.estaBloqueado("gamer1")).isFalse();
    }
}
