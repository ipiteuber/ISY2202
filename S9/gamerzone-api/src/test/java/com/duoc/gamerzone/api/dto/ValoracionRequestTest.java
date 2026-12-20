package com.duoc.gamerzone.api.dto;

import com.duoc.gamerzone.api.Datos;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ValoracionRequestTest {

    @Test
    void soloDeUnoACincoEstrellas() {
        assertThat(Datos.validar(new ValoracionRequest(0))).hasSize(1);
        assertThat(Datos.validar(new ValoracionRequest(6))).hasSize(1);
        assertThat(Datos.validar(new ValoracionRequest(null))).hasSize(1);
        assertThat(Datos.validar(new ValoracionRequest(5))).isEmpty();
    }
}
