package com.duoc.gamerzone.web.api.dto;


import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CompartidoDtoTest {

    @Test
    void guardaEventoYUsuario() {
        CompartidoDto c = new CompartidoDto(1L, "Copa", "gamer2", "Vamos", null);
        assertThat(c.usuario()).isEqualTo("gamer2");
        assertThat(c.mensaje()).isEqualTo("Vamos");
    }
}
