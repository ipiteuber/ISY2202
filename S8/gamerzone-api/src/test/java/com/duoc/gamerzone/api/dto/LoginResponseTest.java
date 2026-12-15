package com.duoc.gamerzone.api.dto;

import java.time.Instant;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class LoginResponseTest {

    @Test
    void entregaElTokenBearer() {
        Instant expira = Instant.now();
        LoginResponse r = new LoginResponse("jwt", "Bearer", "gamer1", "USER", expira);
        assertThat(r.tipo()).isEqualTo("Bearer");
        assertThat(r.expiraEn()).isEqualTo(expira);
    }
}
