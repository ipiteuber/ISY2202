package com.duoc.gamerzone.web.model;

import com.duoc.gamerzone.web.Validar;
import com.duoc.gamerzone.web.api.dto.PerfilDto;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class PerfilTest {

    @Test
    void seArmaDesdeLaApi() {
        Perfil p = Perfil.de(new PerfilDto("gamer1", "Camila", "c@t.cl", "USER", "Cami", "avatar-2.svg",
                List.of("Valorant"), false, true, true));
        assertThat(p.getNombre()).isEqualTo("Camila");
        assertThat(p.getEmail()).isEqualTo("c@t.cl");
        assertThat(p.getNombreJugador()).isEqualTo("Cami");
        assertThat(p.getAvatar()).isEqualTo("avatar-2.svg");
        assertThat(p.getJuegos()).containsExactly("Valorant");
        assertThat(p.isNotificarEmail()).isFalse();
        assertThat(p.isNotificarNuevosEventos()).isTrue();
        assertThat(p.isNotificarRecordatorios()).isTrue();
        p.setJuegos(null);
        assertThat(p.getJuegos()).isEmpty();
    }

    @Test
    void nombreDeJugadorObligatorio() {
        Perfil p = new Perfil();
        assertThat(Validar.objeto(p)).hasSize(1);
        p.setNombreJugador("x".repeat(26));
        assertThat(Validar.objeto(p)).hasSize(1);
    }
}
