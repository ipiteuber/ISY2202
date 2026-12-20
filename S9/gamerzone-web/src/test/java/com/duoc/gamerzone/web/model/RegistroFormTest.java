package com.duoc.gamerzone.web.model;

import com.duoc.gamerzone.web.Validar;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class RegistroFormTest {

    private RegistroForm form(String username, String email, String clave) {
        RegistroForm f = new RegistroForm();
        f.setNombre("Ana");
        f.setUsername(username);
        f.setEmail(email);
        f.setPassword(clave);
        f.setConfirmarPassword(clave);
        return f;
    }

    @Test
    void validaUsuarioCorreoYClaveSegura() {
        RegistroForm ok = form("ana_2026", "ana@test.cl", "Clave2026");
        assertThat(Validar.objeto(ok)).isEmpty();
        assertThat(ok.getConfirmarPassword()).isEqualTo("Clave2026");
        assertThat(ok.getNombre()).isEqualTo("Ana");
        assertThat(Validar.objeto(form("a!", "ana@test.cl", "Clave2026"))).hasSize(1);
        assertThat(Validar.objeto(form("ana_2026", "no-correo", "Clave2026"))).hasSize(1);
        assertThat(Validar.objeto(form("ana_2026", "ana@test.cl", "corta"))).hasSize(1);
    }

    @Test
    void laCuentaEmpresaPideElNombreDeLaEmpresa() {
        RegistroForm f = form("hyper_2026", "p@hyper.cl", "Clave2026");
        assertThat(f.getTipo()).isEqualTo("GAMER");
        assertThat(f.esEmpresa()).isFalse();
        f.setTipo("EMPRESA");
        assertThat(Validar.objeto(f)).extracting(v -> v.getMessage()).containsExactly("Ingresa el nombre de la empresa");
        f.setEmpresa("HyperByte SpA");
        assertThat(Validar.objeto(f)).isEmpty();
        assertThat(f.getEmpresa()).isEqualTo("HyperByte SpA");
        f.setTipo("ADMIN");
        assertThat(Validar.objeto(f)).extracting(v -> v.getMessage()).containsExactly("Elige un tipo de cuenta");
    }
}
