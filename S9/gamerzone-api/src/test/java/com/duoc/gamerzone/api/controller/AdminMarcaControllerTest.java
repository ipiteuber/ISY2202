package com.duoc.gamerzone.api.controller;

import com.duoc.gamerzone.api.dto.ActivoRequest;
import com.duoc.gamerzone.api.dto.MarcaDto;
import com.duoc.gamerzone.api.service.MarcaService;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AdminMarcaControllerTest {

    private final MarcaService servicio = mock(MarcaService.class);
    private final AdminMarcaController controller = new AdminMarcaController(servicio);

    @Test
    void elAdminVeTodasYPuedeDesactivarCualquiera() {
        MarcaDto dto = new MarcaDto(4L, "FibraMax", "Internet", "#f97316", false, "GamerZone", List.of("INICIO"), List.of());
        when(servicio.todas()).thenReturn(List.of(dto));
        when(servicio.cambiarActivo(4L, false, "admin", true)).thenReturn(dto);
        assertThat(controller.todas()).containsExactly(dto);
        assertThat(controller.activo(4L, new ActivoRequest(false),
                new UsernamePasswordAuthenticationToken("admin", null, List.of()))).isSameAs(dto);
    }
}
