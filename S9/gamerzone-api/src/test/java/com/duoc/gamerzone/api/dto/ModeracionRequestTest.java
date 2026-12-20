package com.duoc.gamerzone.api.dto;

import com.duoc.gamerzone.api.Datos;
import com.duoc.gamerzone.api.model.EstadoComentario;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ModeracionRequestTest {

    @Test
    void estadoObligatorio() {
        assertThat(Datos.validar(new ModeracionRequest(null))).hasSize(1);
        assertThat(Datos.validar(new ModeracionRequest(EstadoComentario.PUBLICADO))).isEmpty();
    }
}
