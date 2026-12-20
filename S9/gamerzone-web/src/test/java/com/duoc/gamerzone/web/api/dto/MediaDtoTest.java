package com.duoc.gamerzone.web.api.dto;


import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class MediaDtoTest {

    @Test
    void distingueVideosDeFotos() {
        assertThat(new MediaDto(1L, "VIDEO").video()).isTrue();
        assertThat(new MediaDto(2L, "FOTO").video()).isFalse();
    }
}
