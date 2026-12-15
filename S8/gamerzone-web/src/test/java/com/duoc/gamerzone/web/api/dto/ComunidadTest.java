package com.duoc.gamerzone.web.api.dto;

import java.util.List;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ComunidadTest {

    @Test
    void guardaLosDatosDeLaComunidad() {
        Comunidad c = new Comunidad(List.of(), List.of(), 4.5, 2, null, 1);
        assertThat(c.promedio()).isEqualTo(4.5);
        assertThat(c.miValoracion()).isNull();
        assertThat(c.vecesCompartido()).isEqualTo(1);
    }
}
