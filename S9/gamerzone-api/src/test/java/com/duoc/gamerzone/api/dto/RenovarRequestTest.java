package com.duoc.gamerzone.api.dto;

import com.duoc.gamerzone.api.Datos;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class RenovarRequestTest {

    @Test
    void exigeElRefreshToken() {
        assertThat(Datos.validar(new RenovarRequest("abc"))).isEmpty();
        assertThat(Datos.validar(new RenovarRequest(" "))).hasSize(1);
        assertThat(Datos.validar(new RenovarRequest("x".repeat(101)))).hasSize(1);
    }
}
