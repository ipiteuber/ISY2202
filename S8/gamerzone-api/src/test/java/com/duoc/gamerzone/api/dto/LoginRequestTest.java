package com.duoc.gamerzone.api.dto;

import com.duoc.gamerzone.api.Datos;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class LoginRequestTest {

    @Test
    void usuarioYClaveObligatorios() {
        assertThat(Datos.validar(new LoginRequest("", ""))).hasSize(2);
        assertThat(Datos.validar(new LoginRequest("gamer1", "Gamer2026"))).isEmpty();
    }
}
