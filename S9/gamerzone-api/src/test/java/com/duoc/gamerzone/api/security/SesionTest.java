package com.duoc.gamerzone.api.security;

import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class SesionTest {

    @Test
    void reconoceAlAdministrador() {
        var admin = new UsernamePasswordAuthenticationToken("admin", null, List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));
        var user = new UsernamePasswordAuthenticationToken("gamer1", null, List.of(new SimpleGrantedAuthority("ROLE_USER")));
        assertThat(Sesion.esAdmin(admin)).isTrue();
        assertThat(Sesion.esAdmin(user)).isFalse();
    }
}
