package com.duoc.gamerzone.api.controller;

import com.duoc.gamerzone.api.dto.PerfilDto;
import com.duoc.gamerzone.api.dto.PerfilUpdate;
import com.duoc.gamerzone.api.service.PerfilService;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PerfilControllerTest {

    private final PerfilService servicio = mock(PerfilService.class);
    private final PerfilController controller = new PerfilController(servicio);

    private static Authentication auth(String user, String rol) {
        return new UsernamePasswordAuthenticationToken(user, null, List.of(new SimpleGrantedAuthority("ROLE_" + rol)));
    }

    @Test
    void elPerfilSaleDelTokenNoDeLaUrl() {
        PerfilDto p = new PerfilDto("gamer1", "Camila", "c@t.cl", "USER", "Cami", "avatar-1.svg", List.of(), true, true, false);
        PerfilUpdate datos = new PerfilUpdate("Cami", "avatar-1.svg", List.of(), true, true, false);
        when(servicio.obtener("gamer1")).thenReturn(p);
        when(servicio.actualizar("gamer1", datos)).thenReturn(p);
        assertThat(controller.miPerfil(auth("gamer1", "USER"))).isSameAs(p);
        assertThat(controller.actualizar(auth("gamer1", "USER"), datos)).isSameAs(p);
        assertThat(controller.opciones()).containsKeys("juegos", "avatares");
    }
}
