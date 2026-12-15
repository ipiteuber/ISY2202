package com.duoc.gamerzone.api.controller;

import com.duoc.gamerzone.api.model.Banner;
import com.duoc.gamerzone.api.repository.BannerRepository;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class BannerControllerTest {

    @Test
    void soloDevuelveBannersActivos() {
        BannerRepository repo = mock(BannerRepository.class);
        when(repo.findByActivoTrue()).thenReturn(List.of(new Banner("PixelFuel", "Bebida", "#22c55e")));
        assertThat(new BannerController(repo).activos()).extracting("marca").containsExactly("PixelFuel");
    }
}
