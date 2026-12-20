package com.duoc.gamerzone.web.api.dto;

import java.util.List;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PerfilDtoTest {

    @Test
    void guardaElPerfil() {
        PerfilDto p = new PerfilDto("gamer1", "Camila", "c@t.cl", "USER", "Cami", "avatar-1.svg", List.of("Valorant"),
                true, false, true);
        assertThat(p.juegos()).containsExactly("Valorant");
        assertThat(p.notificarRecordatorios()).isTrue();
    }
}
