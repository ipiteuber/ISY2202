package com.duoc.gamerzone.web.api.dto;


import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class UsuarioAdminDtoTest {

    @Test
    void indicaSiEsAdministrador() {
        assertThat(new UsuarioAdminDto(1L, "admin", "A", "a@t.cl", "ADMIN", true, null).admin()).isTrue();
        assertThat(new UsuarioAdminDto(2L, "gamer1", "G", "g@t.cl", "USER", false, null).admin()).isFalse();
    }
}
