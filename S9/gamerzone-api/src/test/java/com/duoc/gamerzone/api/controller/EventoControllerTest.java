package com.duoc.gamerzone.api.controller;

import com.duoc.gamerzone.api.dto.EventoDetalle;
import com.duoc.gamerzone.api.dto.EventoRequest;
import com.duoc.gamerzone.api.dto.FiltrosDto;
import com.duoc.gamerzone.api.model.Modalidad;
import com.duoc.gamerzone.api.service.EventoService;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class EventoControllerTest {

    private final EventoService servicio = mock(EventoService.class);
    private final EventoController controller = new EventoController(servicio);

    private static Authentication auth(String user, String rol) {
        return new UsernamePasswordAuthenticationToken(user, null, List.of(new SimpleGrantedAuthority("ROLE_" + rol)));
    }

    @Test
    void consultasPublicas() {
        when(servicio.recientes(4)).thenReturn(List.of());
        when(servicio.populares(4)).thenReturn(List.of());
        FiltrosDto filtros = new FiltrosDto(List.of(), List.of(), List.of(), List.of(), List.of());
        when(servicio.filtros()).thenReturn(filtros);
        assertThat(controller.recientes(4)).isEmpty();
        assertThat(controller.populares(4)).isEmpty();
        assertThat(controller.filtros()).isSameAs(filtros);
        controller.buscar("copa", null, null, "Chile", null, LocalDate.of(2030, 1, 1), Modalidad.ONLINE);
        verify(servicio).buscar("copa", null, null, "Chile", null, LocalDate.of(2030, 1, 1), Modalidad.ONLINE);
    }

    @Test
    void accionesPrivadasUsanElUsuarioYSuRol() {
        EventoDetalle detalle = mock(EventoDetalle.class);
        EventoRequest req = mock(EventoRequest.class);
        when(servicio.detalle(1L, "gamer1")).thenReturn(detalle);
        when(servicio.crear(req, "admin", true)).thenReturn(detalle);
        assertThat(controller.detalle(1L, auth("gamer1", "USER"))).isSameAs(detalle);
        assertThat(controller.crear(req, auth("admin", "ADMIN"))).isSameAs(detalle);
        controller.eliminar(1L, auth("gamer1", "USER"));
        verify(servicio).eliminar(1L, "gamer1", false);
    }
}
