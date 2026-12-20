package com.duoc.gamerzone.web.api.dto;


import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ComentarioModeracionDtoTest {

    @Test
    void guardaLosDatosParaModerar() {
        ComentarioModeracionDto c = new ComentarioModeracionDto(1L, 2L, "Copa", "gamer1", "x", "PENDIENTE",
                "Contiene un enlace externo", null, null);
        assertThat(c.evento()).isEqualTo("Copa");
        assertThat(c.motivo()).isEqualTo("Contiene un enlace externo");
    }
}
