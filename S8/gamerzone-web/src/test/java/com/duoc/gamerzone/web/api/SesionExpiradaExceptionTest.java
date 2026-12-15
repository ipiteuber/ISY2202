package com.duoc.gamerzone.web.api;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class SesionExpiradaExceptionTest {

    @Test
    void esUnaExcepcionNoChequeada() {
        assertThat(new SesionExpiradaException()).isInstanceOf(RuntimeException.class);
    }
}
