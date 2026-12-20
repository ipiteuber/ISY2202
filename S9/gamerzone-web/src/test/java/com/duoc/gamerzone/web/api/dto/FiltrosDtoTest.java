package com.duoc.gamerzone.web.api.dto;

import java.util.List;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class FiltrosDtoTest {

    @Test
    void guardaLasOpciones() {
        FiltrosDto f = new FiltrosDto(List.of("Torneo"), List.of(), List.of("Chile"), List.of(), List.of("ONLINE"));
        assertThat(f.paises()).containsExactly("Chile");
    }
}
