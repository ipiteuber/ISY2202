package com.duoc.gamerzone.api.controller;

import com.duoc.gamerzone.api.dto.ComentarioDto;
import com.duoc.gamerzone.api.dto.ComentarioRequest;
import com.duoc.gamerzone.api.dto.CompartidoDto;
import com.duoc.gamerzone.api.dto.CompartirRequest;
import com.duoc.gamerzone.api.dto.ValoracionDto;
import com.duoc.gamerzone.api.dto.ValoracionRequest;
import com.duoc.gamerzone.api.service.InteraccionService;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class InteraccionControllerTest {

    private final InteraccionService servicio = mock(InteraccionService.class);
    private final InteraccionController controller = new InteraccionController(servicio);

    private static Authentication auth(String user, String rol) {
        return new UsernamePasswordAuthenticationToken(user, null, List.of(new SimpleGrantedAuthority("ROLE_" + rol)));
    }

    @Test
    void comentarValorarYCompartir() {
        ComentarioDto c = new ComentarioDto(1L, "gamer1", "Hola", null, "PUBLICADO", null);
        when(servicio.comentar(1L, "gamer1", "Hola")).thenReturn(c);
        assertThat(controller.comentar(1L, new ComentarioRequest("Hola"), auth("gamer1", "USER"))).isSameAs(c);

        ValoracionDto v = new ValoracionDto(4, 1, 4);
        when(servicio.valorar(1L, "gamer1", 4)).thenReturn(v);
        assertThat(controller.valorar(1L, new ValoracionRequest(4), auth("gamer1", "USER"))).isSameAs(v);

        CompartidoDto s = new CompartidoDto(1L, "Copa", "gamer1", "Vamos", null);
        when(servicio.compartir(1L, "gamer1", "Vamos")).thenReturn(s);
        assertThat(controller.compartir(1L, new CompartirRequest("Vamos"), auth("gamer1", "USER"))).isSameAs(s);
        when(servicio.recientes(6)).thenReturn(List.of(s));
        when(servicio.deUsuario("gamer1")).thenReturn(List.of(s));
        assertThat(controller.recientes(6)).containsExactly(s);
        assertThat(controller.misCompartidos(auth("gamer1", "USER"))).containsExactly(s);
    }

    @Test
    void eliminarComentarioIndicaSiEsAdmin() {
        controller.eliminarComentario(3L, auth("admin", "ADMIN"));
        verify(servicio).eliminarComentario(3L, "admin", true);
    }
}
