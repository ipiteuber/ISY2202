package com.duoc.gamerzone.web.model;

import com.duoc.gamerzone.web.Validar;
import com.duoc.gamerzone.web.api.dto.MarcaDto;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.LongStream;

import static org.assertj.core.api.Assertions.assertThat;

class MarcaFormTest {

    private MarcaForm valida() {
        MarcaForm f = new MarcaForm();
        f.setMarca("HyperByte");
        f.setSlogan("Periféricos que siguen tu ritmo");
        return f;
    }

    @Test
    void porDefectoApareceEnInicio() {
        MarcaForm f = valida();
        assertThat(Validar.objeto(f)).isEmpty();
        assertThat(f.getSecciones()).containsExactly("INICIO");
        assertThat(f.getColor()).isEqualTo("#7c3aed");
        assertThat(MarcaForm.OPCIONES_SECCION).containsKeys("INICIO", "BUSQUEDA", "EVENTO", "COMUNIDAD");
    }

    @Test
    void validaColorSeccionesYCantidadDeEventos() {
        MarcaForm f = valida();
        f.setColor("red; background:url(x)");
        f.setSecciones(null);
        f.setEventos(LongStream.rangeClosed(1, 21).boxed().toList());
        assertThat(Validar.objeto(f)).extracting(v -> v.getMessage()).containsExactlyInAnyOrder(
                "El color no es válido", "Elige al menos una sección donde mostrar la publicidad",
                "Puedes elegir hasta 20 eventos");
        f.setEventos(null);
        assertThat(f.getEventos()).isEmpty();
    }

    @Test
    void seCargaDesdeLaApiYSeConvierteEnElCuerpoDeLaPeticion() {
        MarcaForm f = MarcaForm.de(new MarcaDto(1L, "NovaSeat", "Sillas", "#0ea5e9", true, "HyperByte SpA",
                List.of("INICIO", "BUSQUEDA"), List.of(new MarcaDto.EventoRef(3L, "LAN"))));
        assertThat(f.getMarca()).isEqualTo("NovaSeat");
        assertThat(f.getSlogan()).isEqualTo("Sillas");
        assertThat(f.aMapa()).containsEntry("color", "#0ea5e9")
                .containsEntry("secciones", List.of("INICIO", "BUSQUEDA"))
                .containsEntry("eventos", List.of(3L));
    }
}
