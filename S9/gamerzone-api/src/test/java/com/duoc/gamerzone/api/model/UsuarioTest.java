package com.duoc.gamerzone.api.model;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class UsuarioTest {

    @Test
    void valoresPorDefectoDeUnaCuentaNueva() {
        Usuario u = new Usuario();
        assertThat(u.getRol()).isEqualTo(Rol.USER);
        assertThat(u.isActivo()).isTrue();
        assertThat(u.getAvatar()).isEqualTo("avatar-1.svg");
        assertThat(u.isNotificarEmail()).isTrue();
        assertThat(u.isNotificarNuevosEventos()).isTrue();
        assertThat(u.isNotificarRecordatorios()).isFalse();
        assertThat(u.getJuegos()).isEmpty();
        assertThat(u.getCreadoEn()).isNotNull();
    }

    @Test
    void guardaLosDatosDelPerfil() {
        Usuario u = new Usuario();
        u.setUsername("gamer1");
        u.setEmail("g@test.cl");
        u.setNombre("Camila");
        u.setPasswordHash("hash");
        u.setRol(Rol.ADMIN);
        u.setNombreJugador("Cami");
        u.setAvatar("avatar-2.svg");
        u.setJuegos(List.of("Valorant"));
        u.setNotificarEmail(false);
        u.setNotificarNuevosEventos(false);
        u.setNotificarRecordatorios(true);
        u.setActivo(false);
        assertThat(u.getUsername()).isEqualTo("gamer1");
        assertThat(u.getEmail()).isEqualTo("g@test.cl");
        assertThat(u.getNombre()).isEqualTo("Camila");
        assertThat(u.getPasswordHash()).isEqualTo("hash");
        assertThat(u.getRol()).isEqualTo(Rol.ADMIN);
        assertThat(u.getNombreJugador()).isEqualTo("Cami");
        assertThat(u.getAvatar()).isEqualTo("avatar-2.svg");
        assertThat(u.getJuegos()).containsExactly("Valorant");
        assertThat(u.isNotificarEmail()).isFalse();
        assertThat(u.isNotificarNuevosEventos()).isFalse();
        assertThat(u.isNotificarRecordatorios()).isTrue();
        assertThat(u.isActivo()).isFalse();
        assertThat(u.getId()).isNull();
    }

    @Test
    void cuentaEmpresaMuestraElNombreDeLaEmpresa() {
        Usuario u = new Usuario();
        u.setNombre("Paula Soto");
        assertThat(u.nombreComercial()).isEqualTo("Paula Soto");
        u.setEmpresa(" ");
        assertThat(u.nombreComercial()).isEqualTo("Paula Soto");
        u.setEmpresa("HyperByte SpA");
        assertThat(u.getEmpresa()).isEqualTo("HyperByte SpA");
        assertThat(u.nombreComercial()).isEqualTo("HyperByte SpA");
    }

    @Test
    void losJuegosNoSeModificanPorFuera() {
        Usuario u = new Usuario();
        u.setJuegos(List.of("Valorant"));
        assertThatThrownBy(() -> u.getJuegos().add("LoL")).isInstanceOf(UnsupportedOperationException.class);
        assertThat(u.getJuegos()).containsExactly("Valorant");
    }
}
