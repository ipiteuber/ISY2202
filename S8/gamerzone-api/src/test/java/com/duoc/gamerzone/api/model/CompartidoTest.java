package com.duoc.gamerzone.api.model;

import com.duoc.gamerzone.api.Datos;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CompartidoTest {

    @Test
    void guardaMensajeYFecha() {
        Usuario u = Datos.usuario("gamer1", Rol.USER);
        Compartido c = new Compartido();
        c.setUsuario(u);
        c.setEvento(Datos.evento(u));
        c.setMensaje("Vamos todos");
        assertThat(c.getMensaje()).isEqualTo("Vamos todos");
        assertThat(c.getUsuario()).isSameAs(u);
        assertThat(c.getEvento()).isNotNull();
        assertThat(c.getCompartidoEn()).isNotNull();
        assertThat(c.getId()).isNull();
    }
}
