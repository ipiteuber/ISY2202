package com.duoc.gamerzone.api.dto;

import com.duoc.gamerzone.api.Datos;
import com.duoc.gamerzone.api.model.Comentario;
import com.duoc.gamerzone.api.model.EstadoComentario;
import com.duoc.gamerzone.api.model.Rol;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ComentarioDtoTest {

    @Test
    void incluyeEstadoYMotivoDeModeracion() {
        Comentario c = new Comentario();
        c.setUsuario(Datos.usuario("gamer2", Rol.USER));
        c.setTexto("Texto");
        c.setEstado(EstadoComentario.PENDIENTE);
        c.setMotivo("Contiene un enlace externo");
        ComentarioDto dto = ComentarioDto.de(c);
        assertThat(dto.autor()).isEqualTo("gamer2");
        assertThat(dto.texto()).isEqualTo("Texto");
        assertThat(dto.estado()).isEqualTo("PENDIENTE");
        assertThat(dto.motivo()).isEqualTo("Contiene un enlace externo");
        assertThat(dto.fecha()).isNotNull();
    }
}
