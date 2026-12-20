package com.duoc.gamerzone.api.model;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ModalidadTest {

    @Test
    void soloPresencialYOnline() {
        assertThat(Modalidad.valueOf("ONLINE")).isEqualTo(Modalidad.ONLINE);
        assertThat(Modalidad.values()).hasSize(2);
        assertThatThrownBy(() -> Modalidad.valueOf("HIBRIDO")).isInstanceOf(IllegalArgumentException.class);
    }
}
