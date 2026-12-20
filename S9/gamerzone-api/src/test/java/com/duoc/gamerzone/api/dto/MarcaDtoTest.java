package com.duoc.gamerzone.api.dto;

import com.duoc.gamerzone.api.Datos;
import com.duoc.gamerzone.api.model.Banner;
import com.duoc.gamerzone.api.model.Evento;
import com.duoc.gamerzone.api.model.Rol;
import com.duoc.gamerzone.api.model.Seccion;
import com.duoc.gamerzone.api.model.Usuario;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class MarcaDtoTest {

    @Test
    void ordenaSeccionesYEventos() {
        Usuario empresa = Datos.usuario("hyperbyte", Rol.EMPRESA);
        empresa.setEmpresa("HyperByte SpA");
        Evento e1 = Datos.conId(Datos.evento(empresa), 1L);
        Evento e2 = Datos.conId(Datos.evento(empresa), 2L);
        e2.setNombre("Segundo evento");
        Banner b = Datos.conId(new Banner("HyperByte", "Periféricos", "#7c3aed"), 3L);
        b.setEmpresa(empresa);
        b.setSecciones(Set.of(Seccion.EVENTO, Seccion.INICIO));
        b.setEventos(Set.of(e2, e1));

        MarcaDto dto = MarcaDto.de(b);
        assertThat(dto.id()).isEqualTo(3L);
        assertThat(dto.activo()).isTrue();
        assertThat(dto.empresa()).isEqualTo("HyperByte SpA");
        assertThat(dto.secciones()).containsExactly("INICIO", "EVENTO");
        assertThat(dto.eventos()).containsExactly(new MarcaDto.EventoRef(1L, "Copa de prueba"),
                new MarcaDto.EventoRef(2L, "Segundo evento"));
    }

    @Test
    void lasMarcasSinEmpresaSonDeGamerZone() {
        assertThat(MarcaDto.de(new Banner("PixelFuel", "Bebida", "#22c55e")).empresa()).isEqualTo("GamerZone");
    }
}
