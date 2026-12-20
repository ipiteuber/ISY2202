package com.duoc.gamerzone.api.model;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PalabraBloqueadaTest {

    @Test
    void guardaTerminoYCategoria() {
        PalabraBloqueada p = new PalabraBloqueada("idiota", CategoriaPalabra.OFENSIVO);
        assertThat(p.getTermino()).isEqualTo("idiota");
        assertThat(p.getCategoria()).isEqualTo(CategoriaPalabra.OFENSIVO);
        assertThat(p.getId()).isNull();
        assertThat(new PalabraBloqueada()).isNotNull();
    }
}
