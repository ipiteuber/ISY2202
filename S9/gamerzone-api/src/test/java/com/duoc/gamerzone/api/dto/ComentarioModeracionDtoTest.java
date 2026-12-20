package com.duoc.gamerzone.api.dto;

import com.duoc.gamerzone.api.Datos;
import com.duoc.gamerzone.api.model.Comentario;
import com.duoc.gamerzone.api.model.EstadoComentario;
import com.duoc.gamerzone.api.model.Rol;
import com.duoc.gamerzone.api.model.Usuario;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ComentarioModeracionDtoTest {

    @Test
    void muestraEventoAutorYQuienModero() {
        Usuario u = Datos.usuario("gamer1", Rol.USER);
        Comentario c = new Comentario();
        c.setUsuario(u);
        c.setEvento(Datos.conId(Datos.evento(u), 5L));
        c.setTexto("Vendo cuentas");
        c.moderar(EstadoComentario.RECHAZADO, "admin");
        ComentarioModeracionDto dto = ComentarioModeracionDto.de(c);
        assertThat(dto.eventoId()).isEqualTo(5L);
        assertThat(dto.evento()).isEqualTo("Copa de prueba");
        assertThat(dto.autor()).isEqualTo("gamer1");
        assertThat(dto.estado()).isEqualTo("RECHAZADO");
        assertThat(dto.moderadoPor()).isEqualTo("admin");
    }
}
