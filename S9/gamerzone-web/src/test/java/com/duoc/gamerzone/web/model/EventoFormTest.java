package com.duoc.gamerzone.web.model;

import com.duoc.gamerzone.web.Validar;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class EventoFormTest {

    static EventoForm valido() {
        EventoForm f = new EventoForm();
        f.setNombre("Copa");
        f.setDescripcion("d");
        f.setVideojuego("Valorant");
        f.setCategoria("Torneo");
        f.setModalidad("ONLINE");
        f.setPais("Chile");
        f.setCiudad("Santiago");
        f.setDireccion("Calle 1");
        f.setEnlaceAcceso("https://example.com");
        f.setFechaHora(LocalDateTime.now().plusDays(5));
        f.setOrganizador("Liga");
        f.setRequisitos("Ninguno");
        f.setInscripcion("Gratis");
        f.setCupos(10);
        f.setFotos("copa-lol-1.svg");
        f.setDestacado(true);
        return f;
    }

    @Test
    void formularioCompletoEsValido() {
        EventoForm f = valido();
        assertThat(Validar.objeto(f)).isEmpty();
        assertThat(f.getModalidad()).isEqualTo("ONLINE");
        assertThat(f.getDireccion()).isEqualTo("Calle 1");
        assertThat(f.getEnlaceAcceso()).isEqualTo("https://example.com");
        assertThat(f.getCupos()).isEqualTo(10);
        assertThat(f.getFotos()).isEqualTo("copa-lol-1.svg");
        assertThat(f.isDestacado()).isTrue();
    }

    @Test
    void exigeCamposYFechaFutura() {
        EventoForm f = valido();
        f.setNombre("");
        f.setFechaHora(LocalDateTime.now().minusDays(1));
        f.setCupos(-1);
        assertThat(Validar.objeto(f)).hasSize(3);
    }

    @Test
    void valoresPorDefecto() {
        EventoForm f = new EventoForm();
        assertThat(f.getModalidad()).isEqualTo("PRESENCIAL");
        assertThat(f.getPais()).isEqualTo("Chile");
    }
}
