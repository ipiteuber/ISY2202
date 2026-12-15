package com.duoc.gamerzone.api.model;

import com.duoc.gamerzone.api.Datos;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class ValoracionTest {

    @Test
    void cambiarEstrellasActualizaLaFecha() throws Exception {
        Usuario u = Datos.usuario("gamer1", Rol.USER);
        Valoracion v = new Valoracion();
        v.setUsuario(u);
        v.setEvento(Datos.evento(u));
        LocalDateTime antes = v.getActualizadoEn();
        Thread.sleep(5);
        v.setEstrellas(4);
        assertThat(v.getEstrellas()).isEqualTo(4);
        assertThat(v.getActualizadoEn()).isAfter(antes);
        assertThat(v.getUsuario()).isSameAs(u);
        assertThat(v.getEvento()).isNotNull();
        assertThat(v.getId()).isNull();
    }
}
