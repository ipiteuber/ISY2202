package com.duoc.gamerzone.api.dto;

import com.duoc.gamerzone.api.Datos;
import com.duoc.gamerzone.api.model.Compartido;
import com.duoc.gamerzone.api.model.Rol;
import com.duoc.gamerzone.api.model.Usuario;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CompartidoDtoTest {

    @Test
    void seArmaDesdeElCompartido() {
        Usuario u = Datos.usuario("gamer2", Rol.USER);
        Compartido c = new Compartido();
        c.setUsuario(u);
        c.setEvento(Datos.conId(Datos.evento(u), 3L));
        c.setMensaje("Vamos");
        CompartidoDto dto = CompartidoDto.de(c);
        assertThat(dto.eventoId()).isEqualTo(3L);
        assertThat(dto.evento()).isEqualTo("Copa de prueba");
        assertThat(dto.usuario()).isEqualTo("gamer2");
        assertThat(dto.mensaje()).isEqualTo("Vamos");
    }
}
