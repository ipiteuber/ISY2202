package com.duoc.gamerzone.api.controller;

import com.duoc.gamerzone.api.dto.ComentarioModeracionDto;
import com.duoc.gamerzone.api.dto.ModeracionRequest;
import com.duoc.gamerzone.api.model.EstadoComentario;
import com.duoc.gamerzone.api.service.ModeracionService;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ModeracionControllerTest {

    private final ModeracionService servicio = mock(ModeracionService.class);
    private final ModeracionController controller = new ModeracionController(servicio);

    private static Authentication auth(String user, String rol) {
        return new UsernamePasswordAuthenticationToken(user, null, List.of(new SimpleGrantedAuthority("ROLE_" + rol)));
    }

    @Test
    void listaYModeraRegistrandoAlAdmin() {
        var dto = new ComentarioModeracionDto(1L, 2L, "Copa", "gamer1", "x", "PUBLICADO", null, null, "admin");
        when(servicio.listar(EstadoComentario.PENDIENTE)).thenReturn(List.of(dto));
        when(servicio.moderar(1L, EstadoComentario.PUBLICADO, "admin")).thenReturn(dto);
        assertThat(controller.listar(EstadoComentario.PENDIENTE)).containsExactly(dto);
        assertThat(controller.moderar(1L, new ModeracionRequest(EstadoComentario.PUBLICADO), auth("admin", "ADMIN")))
                .isSameAs(dto);
    }
}
