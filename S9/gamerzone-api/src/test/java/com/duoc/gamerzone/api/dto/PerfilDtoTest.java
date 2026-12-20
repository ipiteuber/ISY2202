package com.duoc.gamerzone.api.dto;

import com.duoc.gamerzone.api.Datos;
import com.duoc.gamerzone.api.model.Rol;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PerfilDtoTest {

    @Test
    void seArmaDesdeElUsuario() {
        PerfilDto p = PerfilDto.de(Datos.usuario("gamer1", Rol.USER));
        assertThat(p.username()).isEqualTo("gamer1");
        assertThat(p.rol()).isEqualTo("USER");
        assertThat(p.avatar()).isEqualTo("avatar-1.svg");
    }
}
