package com.duoc.gamerzone.api.model;

import com.duoc.gamerzone.api.Datos;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class RefreshTokenTest {

    @Test
    void guardaSoloElHashYSeRevoca() {
        Usuario u = Datos.usuario("gamer1", Rol.USER);
        Instant expira = Instant.now().plusSeconds(60);
        RefreshToken t = new RefreshToken(u, "abc123", "familia-1", expira);
        assertThat(t.getUsuario()).isSameAs(u);
        assertThat(t.getTokenHash()).isEqualTo("abc123");
        assertThat(t.getFamilia()).isEqualTo("familia-1");
        assertThat(t.getExpiraEn()).isEqualTo(expira);
        assertThat(t.getCreadoEn()).isBeforeOrEqualTo(Instant.now());
        assertThat(t.getId()).isNull();
        assertThat(t.isRevocado()).isFalse();
        t.revocar();
        assertThat(t.isRevocado()).isTrue();
    }

    @Test
    void venceAlLlegarLaFecha() {
        Instant expira = Instant.parse("2026-12-14T10:00:00Z");
        RefreshToken t = new RefreshToken(Datos.usuario("gamer1", Rol.USER), "h", "f", expira);
        assertThat(t.vencido(expira.minusSeconds(1))).isFalse();
        assertThat(t.vencido(expira)).isTrue();
    }
}
