package com.duoc.gamerzone.api.controller;

import com.duoc.gamerzone.api.dto.ActivoRequest;
import com.duoc.gamerzone.api.dto.RolRequest;
import com.duoc.gamerzone.api.dto.UsuarioAdminDto;
import com.duoc.gamerzone.api.model.Rol;
import com.duoc.gamerzone.api.service.UsuarioAdminService;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AdminUsuarioControllerTest {

    private final UsuarioAdminService servicio = mock(UsuarioAdminService.class);
    private final AdminUsuarioController controller = new AdminUsuarioController(servicio);
    private final UsuarioAdminDto dto = new UsuarioAdminDto(2L, "gamer1", "Camila", "c@t.cl", "ADMIN", false, null);

    private static Authentication auth(String user, String rol) {
        return new UsernamePasswordAuthenticationToken(user, null, List.of(new SimpleGrantedAuthority("ROLE_" + rol)));
    }

    @Test
    void delegaEnElServicioConElAdminDeLaSesion() {
        when(servicio.listar()).thenReturn(List.of(dto));
        when(servicio.cambiarRol(2L, Rol.ADMIN, "admin")).thenReturn(dto);
        when(servicio.cambiarActivo(2L, false, "admin")).thenReturn(dto);
        assertThat(controller.listar()).containsExactly(dto);
        assertThat(controller.cambiarRol(2L, new RolRequest(Rol.ADMIN), auth("admin", "ADMIN"))).isSameAs(dto);
        assertThat(controller.cambiarActivo(2L, new ActivoRequest(false), auth("admin", "ADMIN"))).isSameAs(dto);
    }
}
