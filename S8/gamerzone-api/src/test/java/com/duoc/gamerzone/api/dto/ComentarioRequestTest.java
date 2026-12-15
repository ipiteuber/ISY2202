package com.duoc.gamerzone.api.dto;

import com.duoc.gamerzone.api.Datos;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ComentarioRequestTest {

    @Test
    void validaTextoVacioYLargo() {
        assertThat(Datos.validar(new ComentarioRequest("  "))).hasSize(1);
        assertThat(Datos.validar(new ComentarioRequest("a".repeat(501)))).hasSize(1);
        assertThat(Datos.validar(new ComentarioRequest("Buen evento"))).isEmpty();
    }
}
