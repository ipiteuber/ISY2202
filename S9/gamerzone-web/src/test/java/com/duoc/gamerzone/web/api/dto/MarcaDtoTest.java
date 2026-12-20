package com.duoc.gamerzone.web.api.dto;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class MarcaDtoTest {

    @Test
    void copiaLasListasYEntregaLosIdsDeEventos() {
        List<String> secciones = new ArrayList<>(List.of("INICIO"));
        MarcaDto m = new MarcaDto(1L, "HyperByte", "s", "#7c3aed", true, "HyperByte SpA", secciones,
                List.of(new MarcaDto.EventoRef(2L, "GameFest"), new MarcaDto.EventoRef(6L, "Cosplay")));
        secciones.add("EVENTO");
        assertThat(m.secciones()).containsExactly("INICIO");
        assertThat(m.idsEventos()).containsExactly(2L, 6L);
        assertThat(new MarcaDto(2L, "x", "s", "#000000", false, null, null, null).eventos()).isEmpty();
    }
}
