package com.duoc.gamerzone.api.dto;

import com.duoc.gamerzone.api.Datos;
import com.duoc.gamerzone.api.model.Seccion;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.LongStream;

import static org.assertj.core.api.Assertions.assertThat;

class MarcaRequestTest {

    private static MarcaRequest con(String color, Set<Seccion> secciones, List<Long> eventos) {
        return new MarcaRequest("HyperByte", "Periféricos", color, secciones, eventos);
    }

    @Test
    void marcaValida() {
        assertThat(Datos.validar(con("#7c3aed", Set.of(Seccion.INICIO), List.of(1L)))).isEmpty();
    }

    @Test
    void elColorDebeSerHexadecimal() {
        assertThat(Datos.validar(con("red", Set.of(Seccion.INICIO), List.of()))).hasSize(1);
        assertThat(Datos.validar(con("#7c3aed;background:url(x)", Set.of(Seccion.INICIO), List.of()))).hasSize(1);
    }

    @Test
    void exigeAlMenosUnaSeccionYMaximo20Eventos() {
        assertThat(Datos.validar(con("#7c3aed", null, null)))
                .extracting(v -> v.getMessage()).containsExactly("Elige al menos una sección donde mostrar la publicidad");
        List<Long> muchos = LongStream.rangeClosed(1, 21).boxed().toList();
        assertThat(Datos.validar(con("#7c3aed", Set.of(Seccion.INICIO), muchos))).hasSize(1);
    }

    @Test
    void copiaLasListasQueRecibe() {
        List<Long> eventos = new ArrayList<>(List.of(1L));
        MarcaRequest r = con("#7c3aed", Set.of(Seccion.INICIO), eventos);
        eventos.add(2L);
        assertThat(r.eventos()).containsExactly(1L);
        assertThat(con("#7c3aed", Collections.emptySet(), null).eventos()).isEmpty();
    }
}
