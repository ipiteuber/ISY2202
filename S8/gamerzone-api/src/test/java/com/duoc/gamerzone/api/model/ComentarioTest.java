package com.duoc.gamerzone.api.model;

import com.duoc.gamerzone.api.Datos;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ComentarioTest {

    @Test
    void nuevoComentarioQuedaPublicadoPorDefecto() {
        Usuario autor = Datos.usuario("gamer1", Rol.USER);
        Comentario c = new Comentario();
        c.setUsuario(autor);
        c.setEvento(Datos.evento(autor));
        c.setTexto("Buen evento");
        assertThat(c.getEstado()).isEqualTo(EstadoComentario.PUBLICADO);
        assertThat(c.getTexto()).isEqualTo("Buen evento");
        assertThat(c.getUsuario()).isSameAs(autor);
        assertThat(c.getEvento().getNombre()).isEqualTo("Copa de prueba");
        assertThat(c.getCreadoEn()).isNotNull();
        assertThat(c.getId()).isNull();
    }

    @Test
    void moderarRegistraQuienYCuando() {
        Comentario c = new Comentario();
        c.setEstado(EstadoComentario.PENDIENTE);
        c.setMotivo("Puede contener lenguaje ofensivo");
        c.moderar(EstadoComentario.RECHAZADO, "admin");
        assertThat(c.getEstado()).isEqualTo(EstadoComentario.RECHAZADO);
        assertThat(c.getModeradoPor()).isEqualTo("admin");
        assertThat(c.getModeradoEn()).isNotNull();
        assertThat(c.getMotivo()).isEqualTo("Puede contener lenguaje ofensivo");
    }
}
