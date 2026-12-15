package com.duoc.gamerzone.api.dto;

import com.duoc.gamerzone.api.Datos;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class RegistroRequestTest {

    @Test
    void validaUsuarioCorreoYClave() {
        assertThat(Datos.validar(new RegistroRequest("Ana", "ana_2026", "ana@test.cl", "Clave2026"))).isEmpty();
        assertThat(Datos.validar(new RegistroRequest("Ana", "a!", "ana@test.cl", "Clave2026"))).hasSize(1);
        assertThat(Datos.validar(new RegistroRequest("Ana", "ana_2026", "no-es-correo", "Clave2026"))).hasSize(1);
        assertThat(Datos.validar(new RegistroRequest("Ana", "ana_2026", "ana@test.cl", "solotexto"))).hasSize(1);
    }
}
