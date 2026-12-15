package com.duoc.gamerzone.api.dto;

import com.duoc.gamerzone.api.model.Banner;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class BannerDtoTest {

    @Test
    void seArmaDesdeElBanner() {
        BannerDto dto = BannerDto.de(new Banner("NovaSeat", "Sillas", "#0ea5e9"));
        assertThat(dto).isEqualTo(new BannerDto("NovaSeat", "Sillas", "#0ea5e9"));
    }
}
