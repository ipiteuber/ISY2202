package com.duoc.gamerzone.web.security;

import org.junit.jupiter.api.Test;

import java.io.Serializable;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class TokenApiTest {

    @Test
    void seGuardaEnLaSesionDelUsuario() {
        Instant expira = Instant.now();
        TokenApi t = new TokenApi("jwt", expira);
        assertThat(t).isInstanceOf(Serializable.class);
        assertThat(t.jwt()).isEqualTo("jwt");
        assertThat(t.expiraEn()).isEqualTo(expira);
    }
}
