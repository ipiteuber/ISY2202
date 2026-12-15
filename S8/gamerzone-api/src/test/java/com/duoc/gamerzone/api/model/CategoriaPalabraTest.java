package com.duoc.gamerzone.api.model;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CategoriaPalabraTest {

    @Test
    void tieneLasDosCategorias() {
        assertThat(CategoriaPalabra.values()).containsExactly(CategoriaPalabra.OFENSIVO, CategoriaPalabra.ILEGAL);
        assertThat(CategoriaPalabra.valueOf("ILEGAL")).isEqualTo(CategoriaPalabra.ILEGAL);
    }
}
