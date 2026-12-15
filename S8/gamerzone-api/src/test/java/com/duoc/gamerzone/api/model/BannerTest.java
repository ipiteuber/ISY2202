package com.duoc.gamerzone.api.model;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class BannerTest {

    @Test
    void creaBannerActivoConSusDatos() {
        Banner b = new Banner("HyperByte", "Periféricos", "#7c3aed");
        assertThat(b.getMarca()).isEqualTo("HyperByte");
        assertThat(b.getSlogan()).isEqualTo("Periféricos");
        assertThat(b.getColor()).isEqualTo("#7c3aed");
        assertThat(b.isActivo()).isTrue();
        assertThat(b.getId()).isNull();
    }

    @Test
    void constructorVacioParaJpa() {
        assertThat(new Banner()).isNotNull();
    }
}
