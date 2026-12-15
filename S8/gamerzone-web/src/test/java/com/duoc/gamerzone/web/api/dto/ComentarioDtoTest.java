package com.duoc.gamerzone.web.api.dto;


import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ComentarioDtoTest {

    @Test
    void indicaSiEstaEnRevisionORechazado() {
        assertThat(new ComentarioDto(1L, "a", "t", null, "PENDIENTE", "m").pendiente()).isTrue();
        assertThat(new ComentarioDto(1L, "a", "t", null, "RECHAZADO", null).rechazado()).isTrue();
        ComentarioDto publicado = new ComentarioDto(1L, "a", "t", null, "PUBLICADO", null);
        assertThat(publicado.pendiente()).isFalse();
        assertThat(publicado.rechazado()).isFalse();
    }
}
