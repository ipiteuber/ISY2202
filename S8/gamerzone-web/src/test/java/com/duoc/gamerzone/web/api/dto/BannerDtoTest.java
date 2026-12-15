package com.duoc.gamerzone.web.api.dto;


import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class BannerDtoTest {

    @Test
    void guardaMarcaSloganYColor() {
        BannerDto b = new BannerDto("HyperByte", "Periféricos", "#7c3aed");
        assertThat(b.marca()).isEqualTo("HyperByte");
        assertThat(b.color()).isEqualTo("#7c3aed");
    }
}
