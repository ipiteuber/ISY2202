package com.duoc.gamerzone.api.dto;

import com.duoc.gamerzone.api.Datos;
import com.duoc.gamerzone.api.model.Rol;

import java.util.Arrays;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class UsuarioAdminDtoTest {

    @Test
    void noExponeLaContrasena() {
        UsuarioAdminDto dto = UsuarioAdminDto.de(Datos.usuario("gamer1", Rol.USER));
        assertThat(dto.username()).isEqualTo("gamer1");
        assertThat(dto.activo()).isTrue();
        assertThat(Arrays.stream(UsuarioAdminDto.class.getRecordComponents()).map(c -> c.getName()))
                .noneMatch(n -> n.toLowerCase().contains("password"));
    }
}
