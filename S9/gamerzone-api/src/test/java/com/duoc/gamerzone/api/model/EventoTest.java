package com.duoc.gamerzone.api.model;

import com.duoc.gamerzone.api.Datos;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class EventoTest {

    @Test
    void soloElAutorOUnAdminPuedenEditar() {
        Evento e = Datos.evento(Datos.usuario("gamer1", Rol.USER));
        assertThat(e.puedeEditar("gamer1", false)).isTrue();
        assertThat(e.puedeEditar("GAMER1", false)).isTrue();
        assertThat(e.puedeEditar("gamer2", false)).isFalse();
        assertThat(e.puedeEditar("gamer2", true)).isTrue();
    }

    @Test
    void guardaTodosLosDatos() {
        Evento e = new Evento();
        e.setNombre("LAN");
        e.setDescripcion("d");
        e.setVideojuego("CS2");
        e.setCategoria("LAN Party");
        e.setModalidad(Modalidad.ONLINE);
        e.setPais("Chile");
        e.setCiudad("Concepción");
        e.setDireccion("Calle 1");
        e.setEnlaceAcceso("https://example.com");
        LocalDateTime fecha = LocalDateTime.of(2030, 5, 1, 18, 0);
        e.setFechaHora(fecha);
        e.setOrganizador("Comunidad");
        e.setRequisitos("PC propio");
        e.setInscripcion("$15.000");
        e.setCupos(80);
        e.setEstacionamiento(true);
        e.setComida(true);
        e.setAlojamiento(true);
        e.setLocomocion("Biotrén");
        e.setExpositores(List.of("Técnicos"));
        e.setFotos(List.of("lan-1.svg"));
        e.setDestacado(true);
        e.setVisitas(7);
        e.setPublicadoEn(fecha.minusDays(1));
        assertThat(e.getNombre()).isEqualTo("LAN");
        assertThat(e.getDescripcion()).isEqualTo("d");
        assertThat(e.getVideojuego()).isEqualTo("CS2");
        assertThat(e.getCategoria()).isEqualTo("LAN Party");
        assertThat(e.getModalidad()).isEqualTo(Modalidad.ONLINE);
        assertThat(e.getPais()).isEqualTo("Chile");
        assertThat(e.getCiudad()).isEqualTo("Concepción");
        assertThat(e.getDireccion()).isEqualTo("Calle 1");
        assertThat(e.getEnlaceAcceso()).isEqualTo("https://example.com");
        assertThat(e.getFechaHora()).isEqualTo(fecha);
        assertThat(e.getOrganizador()).isEqualTo("Comunidad");
        assertThat(e.getRequisitos()).isEqualTo("PC propio");
        assertThat(e.getInscripcion()).isEqualTo("$15.000");
        assertThat(e.getCupos()).isEqualTo(80);
        assertThat(e.isEstacionamiento()).isTrue();
        assertThat(e.isComida()).isTrue();
        assertThat(e.isAlojamiento()).isTrue();
        assertThat(e.getLocomocion()).isEqualTo("Biotrén");
        assertThat(e.getExpositores()).containsExactly("Técnicos");
        assertThat(e.getFotos()).containsExactly("lan-1.svg");
        assertThat(e.isDestacado()).isTrue();
        assertThat(e.getVisitas()).isEqualTo(7);
        assertThat(e.getPublicadoEn()).isEqualTo(fecha.minusDays(1));
        assertThat(e.getId()).isNull();
        assertThat(e.getAutor()).isNull();
    }
}
