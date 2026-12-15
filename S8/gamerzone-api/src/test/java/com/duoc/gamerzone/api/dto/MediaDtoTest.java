package com.duoc.gamerzone.api.dto;

import com.duoc.gamerzone.api.model.TipoMedia;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class MediaDtoTest {

    @Test
    void convierteElTipoATexto() {
        assertThat(new MediaDto(1L, TipoMedia.VIDEO).tipo()).isEqualTo("VIDEO");
    }
}
