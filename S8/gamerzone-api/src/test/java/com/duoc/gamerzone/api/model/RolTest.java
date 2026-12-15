package com.duoc.gamerzone.api.model;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class RolTest {

    @Test
    void existenUserYAdmin() {
        assertThat(Rol.values()).containsExactly(Rol.USER, Rol.ADMIN);
    }
}
