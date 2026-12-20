package com.duoc.gamerzone.api.dto;

import java.time.Instant;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class LoginResponseTest {

    @Test
    void entregaElTokenBearerYElRefreshToken() {
        Instant expira = Instant.now();
        LoginResponse r = new LoginResponse("jwt", "Bearer", "gamer1", "USER", expira, "refresh", expira.plusSeconds(60));
        assertThat(r.tipo()).isEqualTo("Bearer");
        assertThat(r.expiraEn()).isEqualTo(expira);
        assertThat(r.refreshToken()).isEqualTo("refresh");
        assertThat(r.refreshExpiraEn()).isAfter(expira);
    }
}
