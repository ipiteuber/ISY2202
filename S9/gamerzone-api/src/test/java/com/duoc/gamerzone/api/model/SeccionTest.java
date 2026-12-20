package com.duoc.gamerzone.api.model;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class SeccionTest {

    @Test
    void lasSeccionesDondeSePuedePublicitar() {
        assertThat(Seccion.values()).containsExactly(Seccion.INICIO, Seccion.BUSQUEDA, Seccion.EVENTO, Seccion.COMUNIDAD);
        assertThat(Seccion.valueOf("EVENTO")).isEqualTo(Seccion.EVENTO);
    }
}
