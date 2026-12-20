package com.duoc.gamerzone.api.model;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class TipoMediaTest {

    @Test
    void fotoYVideo() {
        assertThat(TipoMedia.valueOf("VIDEO")).isEqualTo(TipoMedia.VIDEO);
        assertThat(TipoMedia.values()).containsExactly(TipoMedia.FOTO, TipoMedia.VIDEO);
    }
}
