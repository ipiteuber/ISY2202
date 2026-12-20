package com.duoc.gamerzone.web.api.dto;

import java.time.Instant;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class LoginResponseTest {

    @Test
    void guardaTokenRolYRefreshToken() {
        LoginResponse r = new LoginResponse("jwt", "Bearer", "admin", "ADMIN", Instant.now(), "refresh", Instant.now());
        assertThat(r.rol()).isEqualTo("ADMIN");
        assertThat(r.token()).isEqualTo("jwt");
        assertThat(r.refreshToken()).isEqualTo("refresh");
    }
}
