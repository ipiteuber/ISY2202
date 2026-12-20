package com.duoc.gamerzone.api.dto;

import java.util.List;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class FiltrosDtoTest {

    @Test
    void guardaLasOpciones() {
        FiltrosDto f = new FiltrosDto(List.of("Torneo"), List.of("Valorant"), List.of("Chile"), List.of("Santiago"),
                List.of("ONLINE"));
        assertThat(f.categorias()).containsExactly("Torneo");
        assertThat(f.modalidades()).containsExactly("ONLINE");
    }
}
