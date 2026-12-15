package com.duoc.gamerzone.api.dto;

import com.duoc.gamerzone.api.Datos;
import com.duoc.gamerzone.api.model.Rol;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class RolRequestTest {

    @Test
    void rolObligatorio() {
        assertThat(Datos.validar(new RolRequest(null))).hasSize(1);
        assertThat(Datos.validar(new RolRequest(Rol.ADMIN))).isEmpty();
    }
}
