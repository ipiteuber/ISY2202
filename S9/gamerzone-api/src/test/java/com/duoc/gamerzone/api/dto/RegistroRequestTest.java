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

    @Test
    void laCuentaEmpresaExigeElNombreDeLaEmpresa() {
        var empresa = new RegistroRequest("Paula", "hyper", "p@h.cl", "Clave2026", "EMPRESA", "HyperByte SpA");
        assertThat(Datos.validar(empresa)).isEmpty();
        assertThat(empresa.esEmpresa()).isTrue();
        assertThat(Datos.validar(new RegistroRequest("Paula", "hyper", "p@h.cl", "Clave2026", "EMPRESA", " ")))
                .extracting(v -> v.getMessage()).containsExactly("Ingresa el nombre de la empresa");
        var gamer = new RegistroRequest("Ana", "ana_2026", "a@t.cl", "Clave2026", "GAMER", null);
        assertThat(Datos.validar(gamer)).isEmpty();
        assertThat(gamer.esEmpresa()).isFalse();
    }

    @Test
    void noSePuedeElegirOtroTipoDeCuenta() {
        // El registro publico nunca permite crear un ADMIN
        assertThat(Datos.validar(new RegistroRequest("Eva", "eva_2026", "e@t.cl", "Clave2026", "ADMIN", null)))
                .extracting(v -> v.getMessage()).containsExactly("Tipo de cuenta no válido");
    }
}
