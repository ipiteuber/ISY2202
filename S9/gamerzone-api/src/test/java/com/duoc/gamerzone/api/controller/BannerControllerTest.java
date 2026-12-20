package com.duoc.gamerzone.api.controller;

import com.duoc.gamerzone.api.dto.BannerDto;
import com.duoc.gamerzone.api.model.Seccion;
import com.duoc.gamerzone.api.service.MarcaService;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class BannerControllerTest {

    private final MarcaService servicio = mock(MarcaService.class);
    private final BannerController controller = new BannerController(servicio);

    @Test
    void devuelveLasMarcasDeLaSeccionPedida() {
        when(servicio.enSeccion(Seccion.BUSQUEDA)).thenReturn(List.of(new BannerDto("NovaSeat", "Sillas", "#0ea5e9", "HyperByte SpA")));
        assertThat(controller.deSeccion(Seccion.BUSQUEDA)).extracting("marca").containsExactly("NovaSeat");
    }

    @Test
    void devuelveLasMarcasPresentesEnUnEvento() {
        when(servicio.enEvento(1L)).thenReturn(List.of(new BannerDto("HyperByte", "Periféricos", "#7c3aed", "HyperByte SpA")));
        assertThat(controller.deEvento(1L)).extracting("empresa").containsExactly("HyperByte SpA");
    }
}
