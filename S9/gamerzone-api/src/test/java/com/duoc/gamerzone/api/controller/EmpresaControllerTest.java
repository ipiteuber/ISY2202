package com.duoc.gamerzone.api.controller;

import com.duoc.gamerzone.api.dto.ActivoRequest;
import com.duoc.gamerzone.api.dto.MarcaDto;
import com.duoc.gamerzone.api.dto.MarcaRequest;
import com.duoc.gamerzone.api.model.Seccion;
import com.duoc.gamerzone.api.service.MarcaService;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class EmpresaControllerTest {

    private final MarcaService servicio = mock(MarcaService.class);
    private final EmpresaController controller = new EmpresaController(servicio);
    private final Authentication empresa = new UsernamePasswordAuthenticationToken("hyperbyte", null, List.of());
    private final MarcaDto dto = new MarcaDto(1L, "HyperByte", "Periféricos", "#7c3aed", true, "HyperByte SpA",
            List.of("INICIO"), List.of());

    @Test
    void siempreUsaLaEmpresaDeLaSesion() {
        MarcaRequest r = new MarcaRequest("HyperByte", "Periféricos", "#7c3aed", Set.of(Seccion.INICIO), List.of());
        when(servicio.deEmpresa("hyperbyte")).thenReturn(List.of(dto));
        when(servicio.crear(r, "hyperbyte")).thenReturn(dto);
        when(servicio.actualizar(1L, r, "hyperbyte")).thenReturn(dto);
        when(servicio.cambiarActivo(1L, false, "hyperbyte", false)).thenReturn(dto);
        assertThat(controller.mias(empresa)).containsExactly(dto);
        assertThat(controller.crear(r, empresa)).isSameAs(dto);
        assertThat(controller.actualizar(1L, r, empresa)).isSameAs(dto);
        assertThat(controller.activo(1L, new ActivoRequest(false), empresa)).isSameAs(dto);
    }
}
