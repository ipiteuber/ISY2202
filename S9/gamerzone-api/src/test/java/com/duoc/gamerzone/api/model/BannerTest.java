package com.duoc.gamerzone.api.model;

import com.duoc.gamerzone.api.Datos;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class BannerTest {

    @Test
    void creaBannerActivoConSusDatos() {
        Banner b = new Banner("HyperByte", "Periféricos", "#7c3aed");
        assertThat(b.getMarca()).isEqualTo("HyperByte");
        assertThat(b.getSlogan()).isEqualTo("Periféricos");
        assertThat(b.getColor()).isEqualTo("#7c3aed");
        assertThat(b.isActivo()).isTrue();
        assertThat(b.getId()).isNull();
    }

    @Test
    void laEmpresaEditaSuMarcaSeccionesYEventos() {
        Usuario empresa = Datos.usuario("hyperbyte", Rol.EMPRESA);
        Evento evento = Datos.evento(empresa);
        Banner b = new Banner("HyperByte", "Periféricos", "#7c3aed");
        b.setEmpresa(empresa);
        b.setMarca("HyperByte Pro");
        b.setSlogan("Nuevo slogan");
        b.setColor("#000000");
        b.setActivo(false);
        b.setSecciones(Set.of(Seccion.INICIO, Seccion.EVENTO));
        b.setEventos(Set.of(evento));
        assertThat(b.getEmpresa()).isSameAs(empresa);
        assertThat(b.getMarca()).isEqualTo("HyperByte Pro");
        assertThat(b.getSlogan()).isEqualTo("Nuevo slogan");
        assertThat(b.getColor()).isEqualTo("#000000");
        assertThat(b.isActivo()).isFalse();
        assertThat(b.getSecciones()).containsExactlyInAnyOrder(Seccion.INICIO, Seccion.EVENTO);
        assertThat(b.getEventos()).containsExactly(evento);
        // Las colecciones que entrega no permiten modificar la entidad por fuera
        assertThatThrownBy(() -> b.getSecciones().add(Seccion.COMUNIDAD))
                .isInstanceOf(UnsupportedOperationException.class);
        b.setSecciones(Set.of(Seccion.BUSQUEDA));
        assertThat(b.getSecciones()).containsExactly(Seccion.BUSQUEDA);
    }

    @Test
    void constructorVacioParaJpa() {
        assertThat(new Banner()).isNotNull();
    }
}
