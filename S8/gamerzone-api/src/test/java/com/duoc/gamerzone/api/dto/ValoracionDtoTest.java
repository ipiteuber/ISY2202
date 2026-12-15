package com.duoc.gamerzone.api.dto;


import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ValoracionDtoTest {

    @Test
    void guardaPromedioYTotal() {
        ValoracionDto v = new ValoracionDto(4.5, 2, 5);
        assertThat(v.promedio()).isEqualTo(4.5);
        assertThat(v.total()).isEqualTo(2);
        assertThat(v.miValoracion()).isEqualTo(5);
    }
}
