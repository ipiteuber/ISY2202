package com.duoc.gamerzone.api.model;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class EstadoComentarioTest {

    @Test
    void tieneLosTresEstados() {
        assertThat(EstadoComentario.values())
                .containsExactly(EstadoComentario.PUBLICADO, EstadoComentario.PENDIENTE, EstadoComentario.RECHAZADO);
    }
}
