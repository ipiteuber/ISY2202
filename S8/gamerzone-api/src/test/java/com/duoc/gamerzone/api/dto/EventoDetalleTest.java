package com.duoc.gamerzone.api.dto;

import com.duoc.gamerzone.api.Datos;
import com.duoc.gamerzone.api.model.Rol;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class EventoDetalleTest {

    @Test
    void incluyeAutorYDatosDeComunidad() {
        var e = Datos.evento(Datos.usuario("gamer1", Rol.USER));
        EventoDetalle d = EventoDetalle.de(e, Interacciones.vacias());
        assertThat(d.autor()).isEqualTo("gamer1");
        assertThat(d.modalidad()).isEqualTo("PRESENCIAL");
        assertThat(d.fotos()).containsExactly("copa-lol-1.svg");
        assertThat(d.comunidad().comentarios()).isEmpty();
    }
}
