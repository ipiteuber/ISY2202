package com.duoc.gamerzone.web.api.dto;


import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class EventoResumenTest {

    @Test
    void claseCssYModalidad() {
        EventoResumen r = new EventoResumen(1L, "LAN", "CS2", "LAN Party", "PRESENCIAL", "Chile", "Concepción", null,
                null, false);
        assertThat(r.claseCategoria()).isEqualTo("lan-party");
        assertThat(r.online()).isFalse();
    }
}
