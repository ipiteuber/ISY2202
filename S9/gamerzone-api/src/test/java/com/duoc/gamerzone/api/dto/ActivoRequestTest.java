package com.duoc.gamerzone.api.dto;

import com.duoc.gamerzone.api.Datos;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ActivoRequestTest {

    @Test
    void exigeIndicarSiQuedaActiva() {
        assertThat(Datos.validar(new ActivoRequest(null))).hasSize(1);
        assertThat(Datos.validar(new ActivoRequest(false))).isEmpty();
    }
}
