package com.duoc.gamerzone.api.dto;

import com.duoc.gamerzone.api.Datos;
import com.duoc.gamerzone.api.model.Rol;

import java.util.List;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class EventoResumenTest {

    @Test
    void usaLaPrimeraFotoComoPortada() {
        var e = Datos.evento(Datos.usuario("gamer1", Rol.USER));
        assertThat(EventoResumen.de(e).portada()).isEqualTo("copa-lol-1.svg");
        e.setFotos(List.of());
        assertThat(EventoResumen.de(e).portada()).isNull();
    }
}
