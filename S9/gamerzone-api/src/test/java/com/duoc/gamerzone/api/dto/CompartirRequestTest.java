package com.duoc.gamerzone.api.dto;

import com.duoc.gamerzone.api.Datos;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CompartirRequestTest {

    @Test
    void mensajeOpcionalHasta140() {
        assertThat(Datos.validar(new CompartirRequest(null))).isEmpty();
        assertThat(Datos.validar(new CompartirRequest("x".repeat(141)))).hasSize(1);
    }
}
