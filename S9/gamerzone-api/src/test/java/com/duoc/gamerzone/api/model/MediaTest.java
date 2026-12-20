package com.duoc.gamerzone.api.model;

import com.duoc.gamerzone.api.Datos;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class MediaTest {

    @Test
    void guardaArchivoYQuienLoSubio() {
        Usuario u = Datos.usuario("gamer1", Rol.USER);
        Media m = new Media();
        m.setEvento(Datos.evento(u));
        m.setTipo(TipoMedia.FOTO);
        m.setContentType("image/png");
        m.setDatos(new byte[]{1, 2, 3});
        m.setTamano(3);
        m.setSubidoPor(u);
        assertThat(m.getTipo()).isEqualTo(TipoMedia.FOTO);
        assertThat(m.getContentType()).isEqualTo("image/png");
        assertThat(m.getDatos()).containsExactly(1, 2, 3);
        assertThat(m.getTamano()).isEqualTo(3);
        assertThat(m.getSubidoPor()).isSameAs(u);
        assertThat(m.getEvento()).isNotNull();
        assertThat(m.getSubidoEn()).isNotNull();
        assertThat(m.getId()).isNull();
    }

    @Test
    void elArchivoNoSeModificaPorFuera() {
        byte[] original = {1, 2, 3};
        Media m = new Media();
        m.setDatos(original);
        original[0] = 9;
        m.getDatos()[1] = 9;
        assertThat(m.getDatos()).containsExactly(1, 2, 3);
    }
}
