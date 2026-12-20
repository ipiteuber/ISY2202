package com.duoc.gamerzone.api.dto;

import com.duoc.gamerzone.api.Datos;

import java.util.List;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PerfilUpdateTest {

    @Test
    void nombreDeJugadorObligatorioYCorto() {
        assertThat(Datos.validar(new PerfilUpdate("", null, List.of(), true, true, false))).hasSize(1);
        assertThat(Datos.validar(new PerfilUpdate("x".repeat(26), null, null, null, null, null))).hasSize(1);
        assertThat(Datos.validar(new PerfilUpdate("Cami", "avatar-2.svg", List.of(), true, true, false))).isEmpty();
    }
}
