package com.duoc.gamerzone.web.api.dto;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class BannerDtoTest {

    @Test
    void guardaMarcaSloganColorYEmpresa() {
        BannerDto b = new BannerDto("HyperByte", "Periféricos", "#7c3aed", "HyperByte SpA");
        assertThat(b.marca()).isEqualTo("HyperByte");
        assertThat(b.color()).isEqualTo("#7c3aed");
        assertThat(b.empresa()).isEqualTo("HyperByte SpA");
    }
}
