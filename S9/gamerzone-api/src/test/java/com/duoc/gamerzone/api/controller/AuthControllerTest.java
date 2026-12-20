package com.duoc.gamerzone.api.controller;

import com.duoc.gamerzone.api.dto.LoginRequest;
import com.duoc.gamerzone.api.dto.LoginResponse;
import com.duoc.gamerzone.api.dto.RegistroRequest;
import com.duoc.gamerzone.api.dto.RenovarRequest;
import com.duoc.gamerzone.api.service.AuthService;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AuthControllerTest {

    private final AuthService servicio = mock(AuthService.class);
    private final AuthController controller = new AuthController(servicio);
    private final LoginResponse resp = new LoginResponse("jwt", "Bearer", "gamer1", "USER", Instant.now(),
            "refresh", Instant.now());

    @Test
    void loginYRegistro() {
        LoginRequest req = new LoginRequest("gamer1", "Gamer2026");
        when(servicio.login(req)).thenReturn(resp);
        assertThat(controller.login(req)).isSameAs(resp);
        RegistroRequest reg = new RegistroRequest("Ana", "ana_2026", "a@t.cl", "Clave2026");
        controller.registro(reg);
        verify(servicio).registrar(reg);
    }

    @Test
    void renovarYCerrarSesionUsanElRefreshToken() {
        when(servicio.renovar("refresh")).thenReturn(resp);
        assertThat(controller.renovar(new RenovarRequest("refresh"))).isSameAs(resp);
        controller.logout(new RenovarRequest("refresh"));
        verify(servicio).cerrarSesion("refresh");
    }
}
