package com.duoc.gamerzone.web.api.dto;

import java.util.List;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class EventoDetalleTest {

    private EventoDetalle detalle(String categoria, String modalidad) {
        return new EventoDetalle(1L, "Copa", "d", "V", categoria, modalidad, "Chile", "Santiago", null, null, null,
                "o", "r", "i", null, false, false, false, null, List.of(), List.of(), 0, "gamer1", null);
    }

    @Test
    void claseCssSinTildesNiEspacios() {
        assertThat(detalle("Convención Gamer", "ONLINE").claseCategoria()).isEqualTo("convencion-gamer");
        assertThat(detalle("Torneo", "ONLINE").online()).isTrue();
        assertThat(detalle("Torneo", "PRESENCIAL").online()).isFalse();
    }
}
