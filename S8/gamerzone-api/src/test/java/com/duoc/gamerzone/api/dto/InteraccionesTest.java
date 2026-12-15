package com.duoc.gamerzone.api.dto;


import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class InteraccionesTest {

    @Test
    void vaciasNoTieneDatos() {
        Interacciones i = Interacciones.vacias();
        assertThat(i.media()).isEmpty();
        assertThat(i.comentarios()).isEmpty();
        assertThat(i.promedio()).isZero();
        assertThat(i.miValoracion()).isNull();
    }
}
